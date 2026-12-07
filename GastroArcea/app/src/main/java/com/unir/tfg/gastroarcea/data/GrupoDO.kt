package com.unir.tfg.gastroarcea.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GrupoDO(
    val id: Long = 0L,

    @SerialName("created_at")
    val createdAt: String? = null,

    val nombre: String = "",

    val creator: String? = null,

    @SerialName("codigo_invitacion")
    val codigoInvitacion: String = ""
)