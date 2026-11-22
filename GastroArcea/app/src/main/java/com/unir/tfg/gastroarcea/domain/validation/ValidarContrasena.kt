package com.unir.tfg.gastroarcea.domain.validation

/*
* Valida un campo de tipo contraseña
* Longitud de 8 caracteres.
* Numeros
* */
class ValidarContrasena {
    operator fun invoke(password: String): ResultadoValidacion {
        if (password.length < 8) {
            return ResultadoValidacion(
                valido = false,
                msgError = "La contraseña debe tener al menos 8 caracteres"
            )
        }
        val tieneNumeros = password.any { it.isDigit() }
        if (!tieneNumeros) {
            return ResultadoValidacion(
                valido = false,
                msgError = "La contraseña debe contener al menos un número"
            )
        }
        val tieneCarEspeciales = password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
        if (!tieneCarEspeciales) {
            return ResultadoValidacion(
                valido = false,
                msgError = "La contraseña debe contener al menos caracter especial"
            )
        }
        val tieneEspacios = password.any { it.isWhitespace() }
        if (tieneEspacios) {
            return ResultadoValidacion(
                valido = false,
                msgError = "La contraseña no puede contener espacios en blanco"
            )
        }
        return ResultadoValidacion(valido = true)
    }
}