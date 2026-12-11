package com.unir.tfg.gastroarcea.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExperienciaDO(
    @SerialName("lugar") val lugar: String,
    @SerialName("direccion") val direccion: String,
    @SerialName("valoracion") val valoracion: Int,
    @SerialName("descripcion") val descripcion: String,
    @SerialName("fecha") val fecha: String,
    @SerialName("creador") val creador: String,
    @SerialName("latitud") val latitud: Double? = null,
    @SerialName("longitud") val longitud: Double? = null,
)

@Serializable
data class ExperienciaResultDO(
    @SerialName("id") val id: Long
)

@Serializable
data class ExperienciaGrupoDO(
    @SerialName("experiencia_id") val experienciaId: Long,
    @SerialName("grupo_id") val grupoId: Long
)

@Serializable
data class ImagenExperienciaDO(
    @SerialName("id") val id: Long? = null,
    @SerialName("url") val url: String,
    @SerialName("id_experiencia") val idExperiencia: Long
)

@Serializable
data class FavoritoDO(
    @SerialName("usuario_id") val usuarioId: String,
    @SerialName("experiencia_id") val experienciaId: Long
)

@Serializable
data class ExperienciaFeedDO(
    @SerialName("id") val id: Long,
    @SerialName("lugar") val lugar: String,
    @SerialName("direccion") val direccion: String,
    @SerialName("valoracion") val valoracion: Int,
    @SerialName("descripcion") val descripcion: String,
    @SerialName("fecha") val fecha: String,
    @SerialName("creador") val creador: String,
    @SerialName("creador_nombre") val creador_nombre: String,
    @SerialName("latitud") val latitud: Double? = null,
    @SerialName("longitud") val longitud: Double? = null,
    @SerialName("grupos_ids") val gruposIds: List<Long> = emptyList(),
    @SerialName("grupos_nombres") val gruposNombres: List<String> = emptyList(),

    @SerialName("imagenesExperiencia")
    val imagenes: List<ImagenExperienciaDO> = emptyList(),

    @SerialName("es_favorita") val esFavorita: Boolean = false
)