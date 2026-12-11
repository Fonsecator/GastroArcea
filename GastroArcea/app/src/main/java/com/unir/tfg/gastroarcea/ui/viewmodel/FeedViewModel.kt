package com.unir.tfg.gastroarcea.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.ExperienciasRepository
import com.unir.tfg.gastroarcea.domain.repository.StorageRepository
import com.unir.tfg.gastroarcea.domain.repository.StorageRepositoryInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// Estados de la FeedUi: reposo, en proceso, exito y error
sealed interface FeedUiState {
    object Idle : FeedUiState
    object Loading : FeedUiState
    data class Success(
        val experiencias: List<ExperienciaFeedDO> = emptyList(),
        val isRefreshing: Boolean = false,
        val scrollToTop: Boolean = false
    ) : FeedUiState

    object LogoutSuccess : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel(
    private val authRepository: AuthRepositoryInterface = AuthRepository(),
    private val bbddRepository: BbddRepositoryInterface = BbddRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Idle)
    val uiState: StateFlow<FeedUiState> = _uiState

    init {
        //cargarFeedExperiencias()
        //val expExistentes = ExperienciasRepository.experiencias.value
        //if (expExistentes.isNotEmpty()) {
        //    _uiState.value = FeedUiState.Success(experiencias = expExistentes)
        //}

        viewModelScope.launch {
            ExperienciasRepository.experiencias.collect { expExistentes ->
                if (expExistentes.isNotEmpty() || _uiState.value !is FeedUiState.Idle) {
                    _uiState.value = FeedUiState.Success(experiencias = expExistentes)
                }
            }
        }
    }

    fun cargarFeedExperiencias(isRefresh: Boolean = false) {
        val currentState = _uiState.value
        if (isRefresh && currentState is FeedUiState.Success && currentState.isRefreshing) return

        viewModelScope.launch {
            if (isRefresh && currentState is FeedUiState.Success) {
                _uiState.value = currentState.copy(isRefreshing = true)
            } else {
                _uiState.value = FeedUiState.Loading
            }

            try {
                val lista = withContext(Dispatchers.IO) {
                    ExperienciasRepository.recargarExperiencias()
                }
                _uiState.value = FeedUiState.Success(
                    experiencias = lista,
                    isRefreshing = false,
                    scrollToTop = true
                )
            } catch (e: Exception) {
                _uiState.value = FeedUiState.Error(e.message ?: "Error al cargar las experiencias")
            }
        }
    }

    fun onScrollToTopConsumido() {
        val currentState = _uiState.value
        if (currentState is FeedUiState.Success && currentState.scrollToTop) {
            _uiState.value = currentState.copy(scrollToTop = false)
        }
    }

    fun onLogoutClick() {
        viewModelScope.launch {
            _uiState.value = FeedUiState.Loading

            try {
                val logoutOk = withContext(Dispatchers.IO) {
                    authRepository.logout()
                }
                if (logoutOk) {
                    ExperienciasRepository.limpiarCache()
                    _uiState.value = FeedUiState.LogoutSuccess
                } else {
                    _uiState.value = FeedUiState.Error("Error al cerrar sesión")
                }
            } catch (e: Exception) {
                _uiState.value = FeedUiState.Error(e.message ?: "Error al cerrar sesión")
            }
        }
    }

    fun actualizarFavorito(experienciaId: Long) {
        viewModelScope.launch {
            val currentState = _uiState.value as? FeedUiState.Success ?: return@launch
            val uid = withContext(Dispatchers.IO) { authRepository.getCurrentUser() }
            val experienciaActual =
                currentState.experiencias.find { it.id == experienciaId } ?: return@launch

            val nuevoEstado = !experienciaActual.esFavorita

            _uiState.value = currentState.copy(
                experiencias = currentState.experiencias.map { exp ->
                    if (exp.id == experienciaId) exp.copy(esFavorita = nuevoEstado) else exp
                }
            )

            try {
                bbddRepository.actualizarFavorito(
                    usuarioId = uid?: "",
                    experienciaId = experienciaId,
                    marcarComoFavorito = nuevoEstado
                )
            } catch (e: Exception) {
                val estadoTrasFallo = _uiState.value as? FeedUiState.Success ?: return@launch
                _uiState.value = estadoTrasFallo.copy(
                    experiencias = estadoTrasFallo.experiencias.map { exp ->
                        if (exp.id == experienciaId) exp.copy(esFavorita = !nuevoEstado) else exp
                    }
                )
            }
        }

    }

    /*
    Resetea el estado de la interfaz de login
    */
    fun resetUiState() {
        _uiState.value = FeedUiState.Idle
    }
}