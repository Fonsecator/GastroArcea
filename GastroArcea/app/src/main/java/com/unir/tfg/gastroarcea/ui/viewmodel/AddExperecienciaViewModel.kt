package com.unir.tfg.gastroarcea.ui.viewmodel

import android.net.Uri
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ImagenSubida
import com.unir.tfg.gastroarcea.data.ValoracionExperiencias
import com.unir.tfg.gastroarcea.data.utils.copiarACacheLocal
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.StorageRepository
import com.unir.tfg.gastroarcea.domain.repository.StorageRepositoryInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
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
    val descripcionExperiencia: String = "",
    val valoracionExperiencia: ValoracionExperiencias = ValoracionExperiencias.BUENO,
    val fotografiasExperiencia: List<Uri> = emptyList(),

    val isSaving: Boolean = false // Booleano simple para deshabilitar campos
)

//Eventos de guardado: exito o error
sealed interface AddExperienciaUiEvent {
    data object Success : AddExperienciaUiEvent
    data class Error(val message: String) : AddExperienciaUiEvent
}

/**
 * View Model para la gestión de experiencias: Almacena la expericia en BBDD,
 * la actualiza, elimina y gestiona el estado de la pantalla.
 */
class AddExperienciaViewModel(private val appContext: Context,
                              private val BbddRepository: BbddRepositoryInterface = BbddRepository(),
                              private val StorageRepository: StorageRepositoryInterface = StorageRepository(),
                              private val AuthRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    //Control del estado de pantalla
    private val _uiState = MutableStateFlow(AddExperienciaUiState())
    val uiState: StateFlow<AddExperienciaUiState> = _uiState.asStateFlow()

    //Control del evento de pantalla
    private val _uiEvent = Channel<AddExperienciaUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    /**
     * Almacena una nueva experiencia en la BBDD
     * 1-TODO: Validar campos
     * 2-Transacción: imagenes y experiencia. Como es en BBDD y Storage, el rollback
     * debe ser manual.
     * 3-
     */
    fun onGuardarExperiencia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            var imagenesSubidas: List<ImagenSubida> = emptyList()

            try {
                withContext(Dispatchers.IO) {
                    //Subir las imagenes a Supabase Storage y obtener las URLs
                    imagenesSubidas = StorageRepository.uploadImagenesExperiencia(
                        appContext,
                        _uiState.value.fotografiasExperiencia
                    )

                    //Grabar la experiencia
                    BbddRepository.guardarExperiencia(
                        toDO(AuthRepository.getCurrentUser()),
                        imagenesSubidas.map { it.urlPublica })
                }

                _uiEvent.send(AddExperienciaUiEvent.Success)
            } catch (e1: Exception) {
                //Si se han subido imagenes, se borran del storage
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
     *  Actualiza las fotografias seleccionadas: controla que no se repitan.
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

    /**
     * Actualiza el estado de la pantalla.
     */
    fun onNombreChanged(nombre: String) {
        _uiState.update { it.copy(nombreExperiencia = nombre) }
    }

    /**
     * Actualiza el estado de la pantalla.
     */
    fun onFechaChanged(fecha: String) {
        _uiState.update { it.copy(fechaExperiencia = fecha) }
    }

    /**
     * Actualiza el estado de la pantalla.
     */
    fun onUbicacionChanged(ubicacion: String) {
        _uiState.update { it.copy(ubicacionExperiencia = ubicacion) }
    }

    /**
     * Actualiza el estado de la pantalla.
     */
    fun onValoracionChanged(valoracion: ValoracionExperiencias) {
        _uiState.update { it.copy(valoracionExperiencia = valoracion) }
    }

    /**
     * Actualiza el estado de la pantalla.
     */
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
     * Transformar el UiState a DO
     */
    fun toDO(usuarioId: String?) = ExperienciaDO(
        this._uiState.value.nombreExperiencia,
        this._uiState.value.ubicacionExperiencia,
        this._uiState.value.valoracionExperiencia.valor,
        this._uiState.value.descripcionExperiencia,
        null,
        this.parsearFechaSupabase(this._uiState.value.fechaExperiencia),
        creador = usuarioId ?: ""
    )


}