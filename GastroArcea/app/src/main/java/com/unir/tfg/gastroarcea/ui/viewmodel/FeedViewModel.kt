package com.unir.tfg.gastroarcea.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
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
        val isRefreshing: Boolean = false
    ) : FeedUiState

    object LogoutSuccess : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel(
    private val BbddRepository: BbddRepositoryInterface = BbddRepository(),
    private val StorageRepository: StorageRepositoryInterface = StorageRepository(),
    private val AuthRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Idle)
    val uiState: StateFlow<FeedUiState> = _uiState

    init {
        cargarFeedExperiencias()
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
                withContext(Dispatchers.IO) {
                    val lista = BbddRepository.obtenerExperiencias()
                    _uiState.value = FeedUiState.Success(lista, false)
                }
            } catch (e: Exception) {
                _uiState.value = FeedUiState.Error(e.message ?: "Error al cargar las experiencias")
            }
        }
    }

    fun onLogoutClick() {
        viewModelScope.launch {
            _uiState.value = FeedUiState.Loading
            try {
                //Para separar el procesamiento de IO del de renderizado del MainActivity
                withContext(Dispatchers.IO) {
                    if (AuthRepository.logout())
                        _uiState.value = FeedUiState.LogoutSuccess
                    else _uiState.value =
                        FeedUiState.Error("Error al cerrar sesión")
                }
            } catch (e: Exception) {
                _uiState.value = FeedUiState.Error(e.message ?: "Error al cerrar sesión")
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