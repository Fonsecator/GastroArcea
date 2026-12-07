package com.unir.tfg.gastroarcea.data

data class SugerenciaUbicacionDO(
    val titulo: String,
    val subtitulo: String,
    val direccionCompleta: String,
    val latitud: Double,
    val longitud: Double
)