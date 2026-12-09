package com.unir.tfg.gastroarcea.domain.repository

import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.FiltroExperienciasDO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ExperienciasRepository {

    private val bbddRepository: BbddRepositoryInterface = BbddRepository()

    private val _experiencias = MutableStateFlow<List<ExperienciaFeedDO>>(emptyList())
    val experiencias: StateFlow<List<ExperienciaFeedDO>> = _experiencias.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroExperienciasDO())
    val filtro: StateFlow<FiltroExperienciasDO> = _filtro.asStateFlow()

    suspend fun recargarExperiencias(): List<ExperienciaFeedDO> {
        //val lista = bbddRepository.obtenerExperiencias()
        val lista = bbddRepository.obtenerExperiencias(_filtro.value)
        _experiencias.value = lista
        return lista
    }

    suspend fun aplicarFiltro(nuevoFiltro: FiltroExperienciasDO): List<ExperienciaFeedDO> {
        _filtro.value = nuevoFiltro
        return recargarExperiencias()
    }

    suspend fun limpiarFiltro(): List<ExperienciaFeedDO> {
        _filtro.value = FiltroExperienciasDO()
        return recargarExperiencias()
    }

    fun limpiarCache() {
        _experiencias.value = emptyList()
        _filtro.value = FiltroExperienciasDO()
    }
}