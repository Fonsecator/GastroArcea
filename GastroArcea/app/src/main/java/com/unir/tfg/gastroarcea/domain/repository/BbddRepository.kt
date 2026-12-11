package com.unir.tfg.gastroarcea.domain.repository;

import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.FiltroExperienciasDO
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.MiembroGrupoDO
import com.unir.tfg.gastroarcea.data.ds.BbddDS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface BbddRepositoryInterface {
    //Experiencias
    suspend fun guardarExperiencia(
        pExperiencia: ExperienciaDO,
        urlsImagenes: List<String> = emptyList(),
        gruposIds: List<Long> = emptyList()
    )

    suspend fun obtenerExperiencias(): List<ExperienciaFeedDO>

    suspend fun obtenerExperiencias(filtro: FiltroExperienciasDO = FiltroExperienciasDO()): List<ExperienciaFeedDO>

    suspend fun actualizarExperiencia(
        experienciaId: Long,
        pExperiencia: ExperienciaDO,
        urlsImagenesNuevas: List<String>,
        idsImagenesEliminadas: List<Long>,
        gruposIds: List<Long>
    )

    // Grupos
    suspend fun obtenerMisGrupos(): Result<List<GrupoDO>>
    suspend fun eliminarGrupo(grupoId: Long): Result<Unit>
    suspend fun salirDeGrupo(grupoId: Long, userId: String): Result<Unit>
    suspend fun crearGrupo(nombre: String, userId: String): Result<GrupoDO>
    suspend fun unirseAGrupo(codigo: String): Result<GrupoDO>
    suspend fun obtenerMiembrosGrupo(grupoId: Long): Result<List<MiembroGrupoDO>>
    suspend fun actualizarNombreGrupo(grupoId: Long, nuevoNombre: String): Result<Unit>
    suspend fun actualizarFavorito(usuarioId: String, experienciaId: Long, marcarComoFavorito: Boolean)
}

public class BbddRepository(private val bbddDS: BbddDS = BbddDS()) : BbddRepositoryInterface {
    override suspend fun guardarExperiencia(
        pExperiencia: ExperienciaDO,
        urlsImagenes: List<String>,
        gruposIds: List<Long>
    ) {
        bbddDS.guardarExperiencia(pExperiencia, urlsImagenes, gruposIds)
    }

    override suspend fun actualizarExperiencia(
        experienciaId: Long,
        pExperiencia: ExperienciaDO,
        urlsImagenesNuevas: List<String>,
        idsImagenesEliminadas: List<Long>,
        gruposIds: List<Long>
    ) {
        bbddDS.actualizarExperiencia(
            experienciaId = experienciaId,
            pExperiencia = pExperiencia,
            urlsImagenesNuevas = urlsImagenesNuevas,
            idsImagenesEliminadas = idsImagenesEliminadas,
            gruposIds = gruposIds
        )
    }

    override suspend fun obtenerExperiencias(): List<ExperienciaFeedDO> {
        return bbddDS.obtenerExperiencias()
    }

    override suspend fun obtenerExperiencias(filtro: FiltroExperienciasDO): List<ExperienciaFeedDO> {
        return bbddDS.obtenerExperiencias(filtro)
    }

    override suspend fun obtenerMisGrupos(): Result<List<GrupoDO>> {
        return bbddDS.obtenerMisGrupos()
    }

    override suspend fun eliminarGrupo(grupoId: Long): Result<Unit> {
        return bbddDS.eliminarGrupo(grupoId)
    }

    override suspend fun salirDeGrupo(grupoId: Long, userId: String): Result<Unit> {
        return bbddDS.salirDeGrupo(grupoId, userId)
    }

    override suspend fun crearGrupo(nombre: String, userId: String): Result<GrupoDO> {
        return bbddDS.crearGrupo(nombre, userId)
    }

    override suspend fun unirseAGrupo(codigo: String): Result<GrupoDO> {
        return bbddDS.unirseAGrupo(codigo)
    }

    override suspend fun obtenerMiembrosGrupo(grupoId: Long): Result<List<MiembroGrupoDO>> {
        return bbddDS.obtenerMiembrosGrupo(grupoId)
    }

    override suspend fun actualizarNombreGrupo(grupoId: Long, nuevoNombre: String): Result<Unit> {
        return bbddDS.actualizarNombreGrupo(grupoId, nuevoNombre)
    }

    override suspend fun actualizarFavorito(
        usuarioId: String,
        experienciaId: Long,
        marcarComoFavorito: Boolean
    ) {
        if (marcarComoFavorito) {
            bbddDS.agregarFavorito(usuarioId, experienciaId)
        } else {
            bbddDS.eliminarFavorito(usuarioId, experienciaId)
        }
    }
}


