package com.unir.tfg.gastroarcea.domain.repository

import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ExperienciasRepository {

    private val bbddRepository: BbddRepositoryInterface = BbddRepository()

    private val _experiencias = MutableStateFlow<List<ExperienciaFeedDO>>(emptyList())
    val experiencias: StateFlow<List<ExperienciaFeedDO>> = _experiencias.asStateFlow()

    suspend fun recargarExperiencias(): List<ExperienciaFeedDO> {
        val lista = bbddRepository.obtenerExperiencias()
        _experiencias.value = lista
        return lista
    }

    fun limpiarCache() {
        _experiencias.value = emptyList()
    }
}