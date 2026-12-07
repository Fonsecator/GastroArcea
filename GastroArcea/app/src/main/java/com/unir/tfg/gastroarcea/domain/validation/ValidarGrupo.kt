package com.unir.tfg.gastroarcea.domain.validation

object ValidarGrupo {
    private const val LONGITUD_MINIMA_NOMBRE = 3
    private const val LONGITUD_MAXIMA_NOMBRE = 40
    private const val LONGITUD_MINIMA_CODIGO = 12
    private const val PREFIJO_CODIGO = "GA-"

    fun validarCodigoInvitacion(codigo: String): String? {
        val auxCodigo = codigo.trim().uppercase()
        return when {
            auxCodigo.isEmpty() -> "Introduce el código de invitación"
            !auxCodigo.startsWith(PREFIJO_CODIGO) -> "El código debe empezar por $PREFIJO_CODIGO"
            auxCodigo.length < LONGITUD_MINIMA_CODIGO -> "El código es demasiado corto"
            else -> null
        }
    }

    fun validarNombreGrupo(nombre: String): String? {
        val auxNombre = nombre.trim()
        return when {
            auxNombre.isEmpty() -> "El nombre del grupo no puede estar vacío"
            auxNombre.length < LONGITUD_MINIMA_NOMBRE -> "Debe tener al menos $LONGITUD_MINIMA_NOMBRE caracteres"
            auxNombre.length > LONGITUD_MAXIMA_NOMBRE -> "No puede superar los $LONGITUD_MAXIMA_NOMBRE caracteres"
            auxNombre.equals("Personal", ignoreCase = true) -> "El nombre \"Personal\" no es válido como nombre de grupo"
            else -> null
        }
    }
}