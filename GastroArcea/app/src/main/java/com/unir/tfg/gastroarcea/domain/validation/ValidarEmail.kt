package com.unir.tfg.gastroarcea.domain.validation

import android.util.Patterns

/*
* Valida un campo de tipo email
* */
class ValidarEmail {
    private val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()

    operator fun invoke(email: String): ResultadoValidacion {
        if (email.isBlank()) {
            return ResultadoValidacion(
                valido = false,
                msgError = "El correo electrónico no puede estar vacío"
            )
        }
        if (!email.matches(emailRegex)) {
            return ResultadoValidacion(
                valido = false,
                msgError = "El formato del correo electrónico no es válido"
            )
        }
        return ResultadoValidacion(valido = true)
    }
}