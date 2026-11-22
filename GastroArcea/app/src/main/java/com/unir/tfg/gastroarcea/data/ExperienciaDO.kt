package com.unir.tfg.gastroarcea.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExperienciaDO(
    @SerialName("lugar") val lugar: String,
    @SerialName("direccion") val direccion: String,
    @SerialName("valoracion") val valoracion: Int,
    @SerialName("descripcion") val descripcion: String,
    @SerialName("grupo") val grupo: Long? = null,
    @SerialName("fecha") val fecha: String,
    @SerialName("creador") val creador: String,
)

@Serializable

data class ExperienciaResultDO(
    @SerialName("id") val id: Long
)

@Serializable
data class ImagenExperienciaDO(
    @SerialName("id") val id: Long? = null,
    @SerialName("url") val url: String,
    @SerialName("id_experiencia") val idExperiencia: Long
)

@Serializable
data class ExperienciaFeedDO(
    @SerialName("id") val id: Long,
    @SerialName("lugar") val lugar: String,
    @SerialName("direccion") val direccion: String,
    @SerialName("valoracion") val valoracion: Int,
    @SerialName("descripcion") val descripcion: String,
    @SerialName("grupo") val grupo: Long? = null,
    @SerialName("fecha") val fecha: String,
    @SerialName("creador") val creador: String,
    @SerialName("creador_nombre") val creador_nombre: String,


    @SerialName("imagenesExperiencia")
    val imagenes: List<ImagenExperienciaDO> = emptyList()
)
