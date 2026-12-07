package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import com.unir.tfg.gastroarcea.domain.validation.ValidarGrupo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnirseGrupoUiState(
    val codigo: String = "",
    val errorCodigo: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val grupoUnido: GrupoDO? = null
)

class UnirseGrupoViewModel(
    private val appContext: Context,
    private val bbddRepository: BbddRepositoryInterface = BbddRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnirseGrupoUiState())
    val uiState: StateFlow<UnirseGrupoUiState> = _uiState.asStateFlow()

    fun onCodigoChange(nuevoCodigo: String) {
        _uiState.update { estadoActual ->
            estadoActual.copy(
                codigo = nuevoCodigo.uppercase(),
                errorCodigo = null
            )
        }
    }

    fun unirseAGrupo() {
        val codigoActual = _uiState.value.codigo
        val errorValidacion = ValidarGrupo.validarCodigoInvitacion(codigoActual)

        if (errorValidacion != null) {
            _uiState.update { it.copy(errorCodigo = errorValidacion) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            bbddRepository.unirseAGrupo(codigoActual)
                .onSuccess { grupo ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            grupoUnido = grupo
                        )
                    }
                }
                .onFailure { error ->
                    val msg = when {
                        error.message?.contains("ya pertenece", ignoreCase = true) == true ->
                            "Ya formas parte de este grupo"
                        error.message?.contains("no existe", ignoreCase = true) == true ||
                                error.message?.contains("inválido", ignoreCase = true) == true ->
                            "El código de invitación no es válido"
                        else -> "No se pudo unir al grupo: ${error.localizedMessage}"
                    }
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = msg
                        )
                    }
                }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(mensajeError = null) }
    }
}