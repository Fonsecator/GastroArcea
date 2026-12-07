package com.unir.tfg.gastroarcea.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Miembro de un grupo (procedure obtener_miembros_grupo).
 */
@Serializable
data class MiembroGrupoDO(
    @SerialName("usuario_id")
    val usuarioId: String = "",

    @SerialName("display_name")
    val displayName: String = "",

    @SerialName("es_creador")
    val esCreador: Boolean = false
)