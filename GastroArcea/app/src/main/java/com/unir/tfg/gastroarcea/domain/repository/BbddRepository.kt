package com.unir.tfg.gastroarcea.domain.repository;

import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.ds.BbddDS

interface BbddRepositoryInterface {
    suspend fun guardarExperiencia(pExperiencia: ExperienciaDO, urlsImagenes: List<String> = emptyList())
    suspend fun obtenerExperiencias(): List<ExperienciaFeedDO>
}
public class BbddRepository (private val bbddDS: BbddDS = BbddDS()) : BbddRepositoryInterface{
    override suspend fun guardarExperiencia(pExperiencia: ExperienciaDO, urlsImagenes: List<String>) {
        bbddDS.guardarExperiencia(pExperiencia, urlsImagenes)
    }

    override suspend fun obtenerExperiencias(): List<ExperienciaFeedDO> {
        return bbddDS.obtenerExperiencias()
    }
}
