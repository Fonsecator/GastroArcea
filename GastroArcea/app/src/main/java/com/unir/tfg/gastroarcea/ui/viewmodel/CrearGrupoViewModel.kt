package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import com.unir.tfg.gastroarcea.domain.validation.ValidarGrupo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CrearGrupoUiState(
    val nombre: String = "",
    val errorNombre: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val grupoCreado: GrupoDO? = null
)

class CrearGrupoViewModel(
    private val appContext: Context,
    private val bbddRepository: BbddRepositoryInterface = BbddRepository(),
    private val authRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CrearGrupoUiState())
    val uiState: StateFlow<CrearGrupoUiState> = _uiState.asStateFlow()

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(
                nombre = nuevoNombre,
                errorNombre = null,
                mensajeError = null
            )
        }
    }

    fun crearGrupo() {
        val nombreActual = _uiState.value.nombre
        val errorValidacion = ValidarGrupo.validarNombreGrupo(nombreActual)

        if (errorValidacion != null) {
            _uiState.update { it.copy(errorNombre = errorValidacion) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }

            val user = authRepository.getCurrentUser() ?: ""

            if (user.isEmpty()) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeError = "No se pudo verificar la sesión del usuario"
                    )
                }
                return@launch
            }

            bbddRepository.crearGrupo(nombre = nombreActual.trim(), userId = user)
                .onSuccess { nuevoGrupo ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            grupoCreado = nuevoGrupo
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo crear el grupo: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(mensajeError = null) }
    }
}