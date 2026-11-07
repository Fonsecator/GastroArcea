package com.unir.tfg.gastroarcea.domain.validation

data class ResultadoValidacion(
    val valido: Boolean,
    val msgError: String? = null
)