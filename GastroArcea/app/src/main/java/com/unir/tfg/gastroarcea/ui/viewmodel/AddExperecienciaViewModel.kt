package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.ImagenSubida
import com.unir.tfg.gastroarcea.data.SugerenciaUbicacionDO
import com.unir.tfg.gastroarcea.data.ValoracionExperiencias
import com.unir.tfg.gastroarcea.data.ds.ClientPhoton
import com.unir.tfg.gastroarcea.data.utils.UbicacionUsuario
import com.unir.tfg.gastroarcea.data.utils.copiarACacheLocal
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.ExperienciasRepository
import com.unir.tfg.gastroarcea.domain.repository.StorageRepository
import com.unir.tfg.gastroarcea.domain.repository.StorageRepositoryInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.CancellationException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

// Estado del formulario
data class AddExperienciaUiState(
    val nombreExperiencia: String = "",
    val fechaExperiencia: String = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date()),
    val ubicacionExperiencia: String = "",
    val latitudExperiencia: Double? = null,
    val longitudExperiencia: Double? = null,
    val sugerenciasUbicacion: List<SugerenciaUbicacionDO> = emptyList(),
    val buscandoUbicacion: Boolean = false,
    val descripcionExperiencia: String = "",
    val valoracionExperiencia: ValoracionExperiencias = ValoracionExperiencias.BUENO,

    //Cambios por la edición y el detalle
    //val fotografiasExperiencia: List<Uri> = emptyList(),
    val fotografiasExperiencia: List<FotoItem> = emptyList(),
    val mode: ExperienciaFormMode = ExperienciaFormMode.Crear,

    // Grupos para compartir la experiencia
    val gruposDisponibles: List<GrupoDO> = emptyList(),
    val gruposSeleccionados: List<GrupoDO> = emptyList(),
    val cargandoGrupos: Boolean = false,

    val isSaving: Boolean = false // Booleano simple para deshabilitar campos
)

/**
 * Reutilizamos la pantalla de añadir experiencia para el detalle y la edición.
 */
sealed interface ExperienciaFormMode {
    data object Crear : ExperienciaFormMode
    data class Detalle(val experienciaId: Long, val esPropietario: Boolean) : ExperienciaFormMode
    data class Editar(val experienciaId: Long) : ExperienciaFormMode
}

/**
 * Al reutilizar ha que distinguir las fotos guardadas ya en storage de las locales.
 */
sealed interface FotoItem {
    data class Remota(val id: Long, val url: String) : FotoItem
    data class Local(val uri: Uri) : FotoItem
}

// Eventos de guardado: exito o error
sealed interface AddExperienciaUiEvent {
    data object Success : AddExperienciaUiEvent
    data class Error(val message: String) : AddExperienciaUiEvent
}

/**
 * View Model para la gestión de experiencias: Almacena la expericia en BBDD,
 * la actualiza, elimina y gestiona el estado de la pantalla.
 * pAppContext
 * experienciaId: se se ha seleccionado una experiencia en el feed para detalle o editar.
 * BbddRepository
 * StorageRepository
 * AuthRepository
 */
class AddExperienciaViewModel(
    private val appContext: Context,
    private val experienciaId: Long? = null,
    private val bbddRepository: BbddRepositoryInterface = BbddRepository(),
    private val storageRepository: StorageRepositoryInterface = StorageRepository(),
    private val authRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    private var usuarioActualId: String? = null

    // Control del estado de pantalla
    private val _uiState = MutableStateFlow(AddExperienciaUiState())
    val uiState: StateFlow<AddExperienciaUiState> = _uiState.asStateFlow()

    // Control del evento de pantalla
    private val _uiEvent = Channel<AddExperienciaUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    //Autocompletado
    private var busquedaUbicacionJob: Job? = null

    //Fotos almacenadas en storage
    private var fotosRemotasOriginales: List<FotoItem.Remota> = emptyList()

    //Grupos con los que compartir la experiencia + datos de la experiencia si existe
    init {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoGrupos = true) }

            usuarioActualId = withContext(Dispatchers.IO) {
                authRepository.getCurrentUser()
            }

            val expExistente = experienciaId?.let { id ->
                ExperienciasRepository.experiencias.value.find { it.id == id }
            }

            if (expExistente != null) {
                precargarExperiencia(expExistente)
            }

            bbddRepository.obtenerMisGrupos()
                .onSuccess { grupos ->
                    val seleccionados = if (expExistente != null) {
                        grupos.filter { it.id in expExistente.gruposIds }
                    } else {
                        grupos
                    }
                    _uiState.update {
                        it.copy(
                            gruposDisponibles = grupos,
                            gruposSeleccionados = seleccionados,
                            cargandoGrupos = false
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(cargandoGrupos = false) }
                }
        }
    }

    /**
     * Se cargan los datos de la experiencia selecionada en el feed.
     */
    private fun precargarExperiencia(exp: ExperienciaFeedDO) {
        val usuarioActualId = usuarioActualId
        val esPropietario = !usuarioActualId.isNullOrBlank() && exp.creador == usuarioActualId

        val fotosRemotas = exp.imagenes.mapNotNull { img ->
            img.id?.let { idValido ->
                FotoItem.Remota(id = idValido, url = img.url)
            }
        }
        fotosRemotasOriginales = fotosRemotas

        val valoracionEnum = ValoracionExperiencias.entries.find { it.valor == exp.valoracion }
            ?: ValoracionExperiencias.BUENO

        _uiState.update {
            it.copy(
                mode = ExperienciaFormMode.Detalle(
                    experienciaId = exp.id,
                    esPropietario = esPropietario
                ),
                nombreExperiencia = exp.lugar,
                fechaExperiencia = formatearFechaParaUi(exp.fecha),
                ubicacionExperiencia = exp.direccion,
                latitudExperiencia = exp.latitud?: 0.0,
                longitudExperiencia = exp.longitud?: 0.0,
                descripcionExperiencia = exp.descripcion,
                valoracionExperiencia = valoracionEnum,
                fotografiasExperiencia = fotosRemotas
            )
        }
    }

    fun onActivarEdicion() {
        val modoActual = _uiState.value.mode
        if (modoActual is ExperienciaFormMode.Detalle && modoActual.esPropietario) {
            _uiState.update {
                it.copy(mode = ExperienciaFormMode.Editar(modoActual.experienciaId))
            }
        }
    }

    fun onCancelarEdicion() {
        val modoActual = _uiState.value.mode
        if (modoActual is ExperienciaFormMode.Editar) {
            val expOriginal = ExperienciasRepository.experiencias.value
                .find { it.id == modoActual.experienciaId }
            if (expOriginal != null) {
                viewModelScope.launch {
                    precargarExperiencia(expOriginal)
                    _uiState.update { estado ->
                        estado.copy(
                            gruposSeleccionados = estado.gruposDisponibles.filter { it.id in expOriginal.gruposIds }
                        )
                    }
                }
            }
        }
    }

    /**
     * Quita un grupo de la lista de seleccionados al pulsar la X en su chip.
     */
    fun onQuitarGrupo(grupoId: Long) {
        _uiState.update { estado ->
            val grupoAQuitar = estado.gruposSeleccionados.find { it.id == grupoId }

            // Si es el grupo "Personal", no permitimos quitarlo
            if (grupoAQuitar?.nombre?.trim().equals("Personal", ignoreCase = true)) {
                return@update estado
            }

            estado.copy(
                gruposSeleccionados = estado.gruposSeleccionados.filterNot { it.id == grupoId }
            )
        }
    }

    /**
     * Restaura todos los grupos disponibles del usuario por si quitó alguno por error.
     */
    fun onRestaurarGrupos() {
        _uiState.update { estado ->
            estado.copy(gruposSeleccionados = estado.gruposDisponibles)
        }
    }

    /**
     * Almacena una nueva experiencia en la BBDD junto con sus imágenes y grupos asociados.
     * Para añadir o editar
     */
    fun onGuardarExperiencia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            var nuevasImagenesSubidas: List<ImagenSubida> = emptyList()

            try {
                withContext(Dispatchers.IO) {
                    val estado = _uiState.value

                    val urisNuevas = estado.fotografiasExperiencia
                        .filterIsInstance<FotoItem.Local>()
                        .map { it.uri }

                    if (urisNuevas.isNotEmpty()) {
                        nuevasImagenesSubidas = storageRepository.uploadImagenesExperiencia(
                            appContext,
                            urisNuevas
                        )
                    }

                    val idsGruposSeleccionados = estado.gruposSeleccionados
                        .map { it.id }
                        .filter { it != 0L }

                    when (val modo = estado.mode) {
                        is ExperienciaFormMode.Crear -> {
                            bbddRepository.guardarExperiencia(
                                pExperiencia = toDO(usuarioActualId),
                                urlsImagenes = nuevasImagenesSubidas.map { it.urlPublica },
                                gruposIds = idsGruposSeleccionados
                            )
                        }

                        is ExperienciaFormMode.Editar -> {
                            val fotosRemotasConservadas = estado.fotografiasExperiencia
                                .filterIsInstance<FotoItem.Remota>()

                            val fotosRemotasEliminadas = fotosRemotasOriginales
                                .filterNot { orig -> fotosRemotasConservadas.any { it.id == orig.id } }

                            bbddRepository.actualizarExperiencia(
                                experienciaId = modo.experienciaId,
                                pExperiencia = toDO(usuarioActualId),
                                urlsImagenesNuevas = nuevasImagenesSubidas.map { it.urlPublica },
                                idsImagenesEliminadas = fotosRemotasEliminadas.map { it.id },
                                gruposIds = idsGruposSeleccionados
                            )

                            if (fotosRemotasEliminadas.isNotEmpty()) {
                                val nombresFichero = fotosRemotasEliminadas.map {
                                    it.url.substringAfterLast("/")
                                }
                                runCatching { storageRepository.eliminarImagenes(nombresFichero) }
                            }
                        }

                        is ExperienciaFormMode.Detalle -> Unit
                    }

                    ExperienciasRepository.recargarExperiencias()
                }

                _uiEvent.send(AddExperienciaUiEvent.Success)
            } catch (e1: Exception) {
                if (nuevasImagenesSubidas.isNotEmpty()) {
                    storageRepository.eliminarImagenes(nuevasImagenesSubidas.map { it.fileName })
                }
                _uiEvent.send(
                    AddExperienciaUiEvent.Error(
                        e1.message ?: "Error al guardar la experiencia"
                    )
                )
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    /**
     * Actualiza las fotografias seleccionadas: controla que no se repitan.
     */
    fun onFotografiasSeleccionadas(uris: List<Uri>) {
        viewModelScope.launch {
            val fotosLocales = uris.mapNotNull { uri ->
                runCatching { copiarACacheLocal(appContext, uri) }.getOrNull()
            }.map { FotoItem.Local(it) }

            _uiState.update { estadoExp ->
                val fotosActualizadas = (estadoExp.fotografiasExperiencia + fotosLocales).distinct()
                estadoExp.copy(fotografiasExperiencia = fotosActualizadas)
            }
        }
    }

    /**
     * Elimina una fotografia de la selección.
     */
    fun onEliminarFoto(foto: FotoItem) {
        _uiState.update { estadoExp ->
            val fotosActualizadas = estadoExp.fotografiasExperiencia.filterNot { it == foto }
            estadoExp.copy(fotografiasExperiencia = fotosActualizadas)
        }
    }

    fun onNombreChanged(nombre: String) {
        _uiState.update { it.copy(nombreExperiencia = nombre) }
    }

    fun onFechaChanged(fecha: String) {
        _uiState.update { it.copy(fechaExperiencia = fecha) }
    }

    fun onUbicacionChanged(ubicacion: String) {
        _uiState.update {
            it.copy(
                ubicacionExperiencia = ubicacion,
                latitudExperiencia = null,
                longitudExperiencia = null
            )
        }

        busquedaUbicacionJob?.cancel()
        if (ubicacion.trim().length < 3) {
            _uiState.update {
                it.copy(
                    sugerenciasUbicacion = emptyList(),
                    buscandoUbicacion = false
                )
            }
            return
        }

        busquedaUbicacionJob = viewModelScope.launch {
            delay(400.milliseconds)
            _uiState.update { it.copy(buscandoUbicacion = true) }

            try {
                val coordsUsuario = withTimeoutOrNull(2.seconds) {
                    UbicacionUsuario.obtenerUbicacion(appContext)
                }

                val resultados = withContext(Dispatchers.IO) {
                    if (coordsUsuario != null) {
                        ClientPhoton.buscarDirecciones(
                            pQuery = ubicacion,
                            pLatBase = coordsUsuario.first,
                            pLonBase = coordsUsuario.second
                        )
                    } else {
                        ClientPhoton.buscarDirecciones(pQuery = ubicacion)
                    }
                }

                _uiState.update {
                    it.copy(sugerenciasUbicacion = resultados)
                }
            } catch (e: CancellationException) {
                throw e // Si el usuario siguió escribiendo, dejamos que el nuevo Job tome el relevo
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update {
                    it.copy(sugerenciasUbicacion = emptyList())
                }
            } finally {
                _uiState.update {
                    it.copy(buscandoUbicacion = false)
                }
            }
        }
    }

    fun onSugerenciaUbicacionSeleccionada(sugerencia: SugerenciaUbicacionDO) {
        busquedaUbicacionJob?.cancel()
        _uiState.update {
            it.copy(
                ubicacionExperiencia = sugerencia.direccionCompleta,
                latitudExperiencia = sugerencia.latitud,
                longitudExperiencia = sugerencia.longitud,
                sugerenciasUbicacion = emptyList(),
                buscandoUbicacion = false
            )
        }
    }

    fun onCerrarSugerenciasUbicacion() {
        _uiState.update { it.copy(sugerenciasUbicacion = emptyList()) }
    }

    fun onValoracionChanged(valoracion: ValoracionExperiencias) {
        _uiState.update { it.copy(valoracionExperiencia = valoracion) }
    }

    fun onDescripcionChanged(descripcion: String) {
        _uiState.update { it.copy(descripcionExperiencia = descripcion) }
    }

    /**
     * Formatea la fecha para Supabase-PostgresSQL
     */
    fun parsearFechaSupabase(fechaUi: String): String {
        val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(fechaUi) ?: Date()
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
    }

    private fun formatearFechaParaUi(fechaSupabase: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .parse(fechaSupabase.take(10)) ?: Date()
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
        } catch (_: Exception) {
            fechaSupabase
        }
    }

    /**
     * Transformar el UiState a DO (sin el campo antiguo grupo)
     */
    fun toDO(usuarioId: String?) = ExperienciaDO(
        lugar = this._uiState.value.nombreExperiencia,
        direccion = this._uiState.value.ubicacionExperiencia,
        valoracion = this._uiState.value.valoracionExperiencia.valor,
        descripcion = this._uiState.value.descripcionExperiencia,
        fecha = this.parsearFechaSupabase(this._uiState.value.fechaExperiencia),
        creador = usuarioId ?: "",
        latitud = this._uiState.value.latitudExperiencia,
        longitud = this._uiState.value.longitudExperiencia
    )


}