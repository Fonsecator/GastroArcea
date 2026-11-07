package com.unir.tfg.gastroarcea.ui.viewmodel

import com.unir.tfg.gastroarcea.data.DsSupabase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// Estados de la FeedUi: reposo, en proceso, exito y error
sealed interface FeedUiState {
    object Idle : FeedUiState
    object Loading : FeedUiState
    object Success : FeedUiState
    data class Error(val message: String) : FeedUiState
}

class FeedViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Idle)
    val uiState: StateFlow<FeedUiState> = _uiState

    //Se realiza el login contra la BBDD Auth
    fun onLogoutClick() {
        viewModelScope.launch {
            _uiState.value = FeedUiState.Loading
            try {
                //Para separar el procesamiento de IO del de renderizado del MainActivity
                withContext(Dispatchers.IO) {
                    if (DsSupabase.logout())
                        _uiState.value = FeedUiState.Success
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