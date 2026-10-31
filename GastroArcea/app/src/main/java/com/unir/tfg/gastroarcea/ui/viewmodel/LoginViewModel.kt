package com.unir.tfg.gastroarcea.ui.viewmodel

import com.unir.tfg.gastroarcea.data.DsSupabase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// Estados de la LoginUi: reposo, en proceso, exito y error
sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel : ViewModel() {

    //Propiedad de respaldo: desde fuera solo se lee uiState,
    //pero el ViewModel puede modificar _uiState
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    //Se realiza el login contra la BBDD Auth
    fun onLoginClick(pEmail: String, pPass: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                //Para separar el procesamiento de IO del de renderizado del MainActivity
                withContext(Dispatchers.IO) {
                    if (DsSupabase.login(pEmail, pPass))
                        _uiState.value = LoginUiState.Success
                    else _uiState.value =
                        LoginUiState.Error("El usuario o contraseña es incorrecto")
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Error al iniciar sesión")
            }
        }
    }

/*
Resetea el estado de la interfaz de login
*/
    fun resetUiState() {
        _uiState.value = LoginUiState.Idle
    }
}