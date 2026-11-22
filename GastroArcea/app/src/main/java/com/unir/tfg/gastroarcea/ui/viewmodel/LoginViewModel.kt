package com.unir.tfg.gastroarcea.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.validation.ValidarContrasena
import com.unir.tfg.gastroarcea.domain.validation.ValidarEmail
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

class LoginViewModel (
    private val authRepository: AuthRepositoryInterface = AuthRepository() // Instancia tu repositorio
) : ViewModel() {

    //Propiedad de respaldo: desde fuera solo se lee uiState,
    //pero el ViewModel puede modificar _uiState
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    //Se realiza el login contra la BBDD Auth
    fun onLoginClick(pEmail: String, pPass: String) {

        if (pEmail.isBlank()) {
            _uiState.value = LoginUiState.Error("El email no puede quedar vacio")
            return
        }
        if (pPass.isBlank()) {
            _uiState.value = LoginUiState.Error("La contraseña no puede quedar vacia")
            return
        }

        val validacionEmail = ValidarEmail()(pEmail)
        val validacionPass = ValidarContrasena()(pPass)
        if (!validacionEmail.valido) {
            _uiState.value =
                LoginUiState.Error(validacionEmail.msgError ?: "El email es incorrecto")
            return
        }
        if (!validacionPass.valido) {
            _uiState.value =
                LoginUiState.Error(validacionPass.msgError ?: "La contraseña es incorrecta")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                //Para separar el procesamiento de IO del de renderizado del MainActivity
                withContext(Dispatchers.IO) {
                    if (authRepository.login(pEmail, pPass))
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