package com.unir.tfg.gastroarcea.ui.viewmodel

import com.unir.tfg.gastroarcea.data.DsSupabase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.domain.validation.ValidarContraseña
import com.unir.tfg.gastroarcea.domain.validation.ValidarEmail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// Estados de la RegistroUi: reposo, en proceso, exito y error
sealed interface RegistroUiState {
    object Idle : RegistroUiState
    object Loading : RegistroUiState
    object Success : RegistroUiState
    data class Error(val message: String) : RegistroUiState
}

class RegistroViewModel : ViewModel() {

    //Propiedad de respaldo: desde fuera solo se lee uiState,
    //pero el ViewModel puede modificar _uiState
    private val _uiState = MutableStateFlow<RegistroUiState>(RegistroUiState.Idle)
    val uiState: StateFlow<RegistroUiState> = _uiState

    //Se realiza el alta contra la BBDD Auth
    fun onRegistrarClick(pEmail: String, pPass: String, pPass2: String, pNombre: String) {

        if (pNombre.isBlank()) {
            _uiState.value = RegistroUiState.Error("El nombre no puede quedar vacio")
            return
        }
        if (pEmail.isBlank()) {
            _uiState.value = RegistroUiState.Error("El email no puede quedar vacio")
            return
        }
        if (pPass.isBlank()) {
            _uiState.value = RegistroUiState.Error("La contraseña no puede quedar vacia")
            return
        }
        if (pPass2.isBlank()) {
            _uiState.value = RegistroUiState.Error("La contraseña2 no puede quedar vacia")
            return
        }

        val validacionEmail = ValidarEmail()(pEmail)
        val validacionPass = ValidarContraseña()(pPass)

        if (!validacionEmail.valido) {
            _uiState.value =
                RegistroUiState.Error(validacionEmail.msgError ?: "El email es incorrecto")
            return
        }
        if (!validacionPass.valido) {
            _uiState.value =
                RegistroUiState.Error(validacionPass.msgError ?: "La contraseña es incorrecta")
            return
        }
        if (pPass != pPass2) {
            _uiState.value = RegistroUiState.Error("Las contraseñas no coinciden")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegistroUiState.Loading
            try {
                //Para separar el procesamiento de IO del de renderizado del MainActivity
                withContext(Dispatchers.IO) {
                    if (DsSupabase.registrar(pEmail, pPass, pNombre))
                        _uiState.value = RegistroUiState.Success
                    else _uiState.value =
                        RegistroUiState.Error("Se ha producido un error en el proceso de registro")
                }
            } catch (e: Exception) {
                _uiState.value = RegistroUiState.Error(e.message ?: "Error al registrar al usuario")
            }
        }
    }

    /*
    Resetea el estado de la interfaz de registro
    */
    fun resetUiState() {
        _uiState.value = RegistroUiState.Idle
    }
}