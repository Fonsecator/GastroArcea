package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaDO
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
    val fotografiasExperiencia: List<Uri> = emptyList(),

    // Grupos para compartir la experiencia
    val gruposDisponibles: List<GrupoDO> = emptyList(),
    val gruposSeleccionados: List<GrupoDO> = emptyList(),
    val cargandoGrupos: Boolean = false,

    val isSaving: Boolean = false // Booleano simple para deshabilitar campos
)

// Eventos de guardado: exito o error
sealed interface AddExperienciaUiEvent {
    data object Success : AddExperienciaUiEvent
    data class Error(val message: String) : AddExperienciaUiEvent
}

/**
 * View Model para la gestión de experiencias: Almacena la expericia en BBDD,
 * la actualiza, elimina y gestiona el estado de la pantalla.
 */
class AddExperienciaViewModel(
    private val appContext: Context,
    private val BbddRepository: BbddRepositoryInterface = BbddRepository(),
    private val StorageRepository: StorageRepositoryInterface = StorageRepository(),
    private val AuthRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    // Control del estado de pantalla
    private val _uiState = MutableStateFlow(AddExperienciaUiState())
    val uiState: StateFlow<AddExperienciaUiState> = _uiState.asStateFlow()

    // Control del evento de pantalla
    private val _uiEvent = Channel<AddExperienciaUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var busquedaUbicacionJob: Job? = null

    init {
        cargarGruposUsuario()
    }

    private fun cargarGruposUsuario() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoGrupos = true) }
            BbddRepository.obtenerMisGrupos()
                .onSuccess { grupos ->
                    _uiState.update {
                        it.copy(
                            gruposDisponibles = grupos,
                            gruposSeleccionados = grupos, // Todos seleccionados por defecto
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
     */
    fun onGuardarExperiencia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            var imagenesSubidas: List<ImagenSubida> = emptyList()

            try {
                withContext(Dispatchers.IO) {
                    // Subir las imagenes a Supabase Storage y obtener las URLs
                    imagenesSubidas = StorageRepository.uploadImagenesExperiencia(
                        appContext,
                        _uiState.value.fotografiasExperiencia
                    )

                    val idsGruposSeleccionados = _uiState.value.gruposSeleccionados
                        .map { it.id }
                        .filter { it != 0L }

                    // Grabar la experiencia y sus vínculos con grupos
                    BbddRepository.guardarExperiencia(
                        pExperiencia = toDO(AuthRepository.getCurrentUser()),
                        urlsImagenes = imagenesSubidas.map { it.urlPublica },
                        gruposIds = idsGruposSeleccionados
                    )
                }

                _uiEvent.send(AddExperienciaUiEvent.Success)
            } catch (e1: Exception) {
                // Si se han subido imagenes, se borran del storage
                if (imagenesSubidas.isNotEmpty()) {
                    StorageRepository.eliminarImagenes(imagenesSubidas.map { it.fileName })
                }

                _uiEvent.send(
                    AddExperienciaUiEvent.Error(
                        e1.message ?: "Error al subir la experiencia"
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
            val urisLocales = uris.mapNotNull { uri ->
                runCatching { copiarACacheLocal(appContext, uri) }.getOrNull()
            }
            _uiState.update { estadoExp ->
                val fotosActualizadas = (estadoExp.fotografiasExperiencia + urisLocales).distinct()
                estadoExp.copy(fotografiasExperiencia = fotosActualizadas)
            }
        }
    }

    /**
     * Elimina una fotografia de la selección.
     */
    fun onEliminarFoto(uri: Uri) {
        _uiState.update { estadoExp ->
            val fotosActualizadas =
                estadoExp.fotografiasExperiencia.filterNot { fotoUri -> fotoUri == uri }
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
            delay(400L)
            _uiState.update { it.copy(buscandoUbicacion = true) }
            val coordsUsuario = UbicacionUsuario.obtenerUbicacion(appContext)
            val resultados = if (coordsUsuario != null) {
                ClientPhoton.buscarDirecciones(
                    pQuery = ubicacion,
                    pLatBase = coordsUsuario.first,
                    pLonBase = coordsUsuario.second
                )
            } else {
                ClientPhoton.buscarDirecciones(pQuery = ubicacion)
            }
            _uiState.update {
                it.copy(
                    sugerenciasUbicacion = resultados,
                    buscandoUbicacion = false
                )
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