package com.unir.tfg.gastroarcea.data

data class FiltroExperienciasDO(
    val nombreRestaurante: String = "",
    val usuarioCreador: String = "",
    val valoracion: ValoracionExperiencias? = null,
    val grupoId: Long? = null,
    val soloFavoritas: Boolean = false
) {
    val filtroActivado: Boolean
        get() = numFiltrosActivos > 0

    val numFiltrosActivos: Int
        get() = listOf(
            nombreRestaurante.isNotBlank(),
            usuarioCreador.isNotBlank(),
            valoracion != null,
            grupoId != null,
            soloFavoritas
        ).count { it }
}