package com.unir.tfg.gastroarcea.data.ds

import android.R.attr.order
import android.service.autofill.Validators.or
import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.ExperienciaGrupoDO
import com.unir.tfg.gastroarcea.data.ExperienciaResultDO
import com.unir.tfg.gastroarcea.data.FavoritoDO
import com.unir.tfg.gastroarcea.data.FiltroExperienciasDO
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.ImagenExperienciaDO
import com.unir.tfg.gastroarcea.data.MiembroGrupoDO
import com.unir.tfg.gastroarcea.data.ds.ClientSupabase.supabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Data source de BBDD Supabase
 */
class BbddDS {

    /**
     * Devuelve la lista de experiencias del usuario actual.
     * Obtiene las experiencias y sus imagenes. La vista de la BBDD que se consulta ya devuelve
     * los grupos con los que se ha compartido la experiencia.
     */
    suspend fun obtenerExperiencias(): List<ExperienciaFeedDO> {
        return supabaseClient.postgrest["gastroarcea_v_experiencias_feed"]
            .select(
                columns = Columns.raw("*, imagenesExperiencia(*)")
            ) {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<ExperienciaFeedDO>()
    }

    /**
     * Devuelve la lista de experiencias del usuario actual segun el filtro aplicado.
     */
    suspend fun obtenerExperiencias(pFiltro: FiltroExperienciasDO): List<ExperienciaFeedDO> {
        return supabaseClient.postgrest["gastroarcea_v_experiencias_feed"]
            .select(
                columns = Columns.raw("*, imagenesExperiencia(*)")
            ) {
                filter {
                    if (pFiltro.nombreRestaurante.isNotBlank()) {
                        ilike("lugar", "%${pFiltro.nombreRestaurante.trim()}%")
                    }
                    if (pFiltro.usuarioCreador.isNotBlank()) {
                        val termino = "%${pFiltro.usuarioCreador.trim().removePrefix("@")}%"
                        ilike("creador_nombre", termino)
                    }
                    pFiltro.valoracion?.let { valSeleccionada ->
                        eq("valoracion", valSeleccionada.valor)
                    }
                    pFiltro.grupoId?.let { idGrupo ->
                        contains("grupos_ids", listOf(idGrupo))
                    }
                    if (pFiltro.soloFavoritas) {
                        eq("es_favorita", true)
                    }
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<ExperienciaFeedDO>()
    }

    /**
     * Guarda una experiencia en la BBDD: experiencia, imagenes y grupos.
     * Se hace rollback manual en caso de error en alguna de las inserciones.
     * @param pExperiencia Experiencia a guardar.
     * @param pUrlsImagenes Lista de urls de imagenes (se han subido anteriormente a storage)
     * @param pGruposIds Lista de grupos.
     */
    suspend fun guardarExperiencia(
        pExperiencia: ExperienciaDO,
        pUrlsImagenes: List<String> = emptyList(),
        pGruposIds: List<Long> = emptyList()
    ) {
        val newExperiencia = supabaseClient.postgrest["experiencias"]
            .insert(pExperiencia) {
                select()
            }
            .decodeSingle<ExperienciaResultDO>()
        //println("Experiencia guardada con ID: ${newExperiencia.id}")

        try {
            if (pUrlsImagenes.isNotEmpty()) {
                val imagenesDO = pUrlsImagenes.map { url ->
                    ImagenExperienciaDO(
                        url = url,
                        idExperiencia = newExperiencia.id
                    )
                }
                supabaseClient.postgrest["imagenesExperiencia"].insert(imagenesDO)
            }

            if (pGruposIds.isNotEmpty()) {
                val gruposDO = pGruposIds.distinct().map { grupoId ->
                    ExperienciaGrupoDO(
                        experienciaId = newExperiencia.id,
                        grupoId = grupoId
                    )
                }
                supabaseClient.postgrest["experienciaGrupo"].insert(gruposDO)
            }
        } catch (e: Exception) {
            // Rollback manual
            runCatching {
                supabaseClient.postgrest["experiencias"].delete {
                    filter {
                        eq("id", newExperiencia.id)
                    }
                }
            }
            throw e
        }
    }

    /**
     * Actualiza una experiencia existente en la BBDD.
     */
    suspend fun actualizarExperiencia(
        experienciaId: Long,
        pExperiencia: ExperienciaDO,
        urlsImagenesNuevas: List<String> = emptyList(),
        idsImagenesEliminadas: List<Long> = emptyList(),
        gruposIds: List<Long> = emptyList()
    ) {
        val experienciaOriginal = supabaseClient.postgrest["experiencias"]
            .select { filter { eq("id", experienciaId) } }
            .decodeSingle<ExperienciaDO>()

        val imagenesOriginales = if (idsImagenesEliminadas.isNotEmpty()) {
            supabaseClient.postgrest["imagenesExperiencia"]
                .select { filter { isIn("id", idsImagenesEliminadas) } }
                .decodeList<ImagenExperienciaDO>()
        } else emptyList()

        val gruposOriginales = supabaseClient.postgrest["experienciaGrupo"]
            .select { filter { eq("experiencia_id", experienciaId) } }
            .decodeList<ExperienciaGrupoDO>()

        var experienciaActualizada = false
        var imagenesNuevasInsertadas = false
        var imagenesAntiguasBorradas = false
        var gruposBorrados = false

        try {
            supabaseClient.postgrest["experiencias"].update(
                {
                    set("lugar", pExperiencia.lugar)
                    set("direccion", pExperiencia.direccion)
                    set("valoracion", pExperiencia.valoracion)
                    set("descripcion", pExperiencia.descripcion)
                    set("fecha", pExperiencia.fecha)
                    set("latitud", pExperiencia.latitud)
                    set("longitud", pExperiencia.longitud)
                }
            ) {
                filter { eq("id", experienciaId) }
            }
            experienciaActualizada = true

            if (urlsImagenesNuevas.isNotEmpty()) {
                val nuevasImagenesDO = urlsImagenesNuevas.map { url ->
                    ImagenExperienciaDO(
                        url = url,
                        idExperiencia = experienciaId
                    )
                }
                supabaseClient.postgrest["imagenesExperiencia"].insert(nuevasImagenesDO)
                imagenesNuevasInsertadas = true
            }

            if (idsImagenesEliminadas.isNotEmpty()) {
                supabaseClient.postgrest["imagenesExperiencia"].delete {
                    filter { isIn("id", idsImagenesEliminadas) }
                }
                imagenesAntiguasBorradas = true
            }

            supabaseClient.postgrest["experienciaGrupo"].delete {
                filter { eq("experiencia_id", experienciaId) }
            }
            gruposBorrados = true

            if (gruposIds.isNotEmpty()) {
                val gruposDO = gruposIds.distinct().map { grupoId ->
                    ExperienciaGrupoDO(
                        experienciaId = experienciaId,
                        grupoId = grupoId
                    )
                }
                supabaseClient.postgrest["experienciaGrupo"].insert(gruposDO)
            }

        } catch (e: Exception) {
            // Rollback manual
            runCatching {
                if (gruposBorrados) {
                    supabaseClient.postgrest["experienciaGrupo"].delete {
                        filter { eq("experiencia_id", experienciaId) }
                    }
                    if (gruposOriginales.isNotEmpty()) {
                        supabaseClient.postgrest["experienciaGrupo"].insert(gruposOriginales)
                    }
                }
                if (imagenesAntiguasBorradas && imagenesOriginales.isNotEmpty()) {
                    supabaseClient.postgrest["imagenesExperiencia"].insert(imagenesOriginales)
                }
                if (imagenesNuevasInsertadas && urlsImagenesNuevas.isNotEmpty()) {
                    supabaseClient.postgrest["imagenesExperiencia"].delete {
                        filter {
                            eq("id_experiencia", experienciaId)
                            isIn("url", urlsImagenesNuevas)
                        }
                    }
                }
                if (experienciaActualizada) {
                    supabaseClient.postgrest["experiencias"].update(
                        {
                            set("lugar", experienciaOriginal.lugar)
                            set("direccion", experienciaOriginal.direccion)
                            set("valoracion", experienciaOriginal.valoracion)
                            set("descripcion", experienciaOriginal.descripcion)
                            set("fecha", experienciaOriginal.fecha)
                            set("latitud", experienciaOriginal.latitud)
                            set("longitud", experienciaOriginal.longitud)
                        }
                    ) {
                        filter { eq("id", experienciaId) }
                    }
                }
            }
            throw e
        }
    }

    /**
     * Devuelve los grupos del usuario actual.
     */
    suspend fun obtenerMisGrupos(): Result<List<GrupoDO>> = runCatching {
        supabaseClient.postgrest["grupo"]
            .select()
            .decodeList<GrupoDO>()
            .sortedWith(
                compareByDescending<GrupoDO> { it.nombre.trim().equals("Personal", ignoreCase = true) }
                    .thenBy { it.nombre.lowercase() }
            )
    }

    /**
     * Elimina un grupo (solo permitido si el usuario actual es el creator y no es 'Personal').
     */
    suspend fun eliminarGrupo(pGrupoId: Long): Result<Unit> = runCatching {
        supabaseClient.postgrest["grupo"]
            .delete {
                filter {
                    eq("id", pGrupoId)
                }
            }
    }

    /**
     * Elimina la pertenencia del usuario a un grupo.
     */
    suspend fun salirDeGrupo(pGrupoId: Long, pUserId: String): Result<Unit> = runCatching {
        supabaseClient.postgrest["usuariosGrupo"]
            .delete {
                filter {
                    eq("grupo", pGrupoId)
                    eq("usuario", pUserId)
                }
            }
    }

    /**
     * Crea un grupo con su nombre y creador.
     */
    suspend fun crearGrupo(pNombre: String, pUserId: String): Result<GrupoDO> = runCatching {
        supabaseClient.postgrest["grupo"]
            .insert(
                GrupoDO(
                    nombre = pNombre.trim(),
                    creator = pUserId
                )
            ) {
                select()
            }
            .decodeSingle<GrupoDO>()
    }

    /**
     * Inserta la fila correspondiente en usuariosGrupo
     * segun el grupo al que corresponde el codigo y el usuario autenticado.
     * Devuelve: el id del grupo y el nombre del mismo.
     */
    suspend fun unirseAGrupo(pCodigo: String): Result<GrupoDO> = runCatching {
        val parametros = buildJsonObject {
            put("p_codigo", pCodigo.trim())
        }
        val grupoId = supabaseClient.postgrest
            .rpc("unirse_a_grupo", parametros)
            .decodeAs<Long>()

        supabaseClient.postgrest["grupo"]
            .select {
                filter {
                    eq("id", grupoId)
                }
            }
            .decodeSingle<GrupoDO>()
    }

    /**
     * Devuelve la lista de miembros del grupo.
     */
    suspend fun obtenerMiembrosGrupo(pGrupoId: Long): Result<List<MiembroGrupoDO>> = runCatching {
        val parametros = buildJsonObject {
            put("p_grupo_id", pGrupoId)
        }
        supabaseClient.postgrest
            .rpc("obtener_miembros_grupo", parametros)
            .decodeList<MiembroGrupoDO>()
    }

    /**
     * Actualiza el nombre del grupo.
     */
    suspend fun actualizarNombreGrupo(pGrupoId: Long, pNuevoNombre: String): Result<Unit> = runCatching {
        supabaseClient.postgrest["grupo"]
            .update({
                set("nombre", pNuevoNombre.trim())
            }) {
                filter {
                    eq("id", pGrupoId)
                }
            }
    }

    /**
     * Actualiza el flag es_favorito
     */
    suspend fun agregarFavorito(usuarioId: String, experienciaId: Long) {
        supabaseClient.postgrest["favoritos"].insert(
            FavoritoDO(usuarioId = usuarioId, experienciaId = experienciaId)
        )
    }

    /**
     * Elimina el flag es_favorito
     */
    suspend fun eliminarFavorito(usuarioId: String, experienciaId: Long) {
        supabaseClient.postgrest["favoritos"].delete {
            filter {
                eq("usuario_id", usuarioId)
                eq("experiencia_id", experienciaId)
            }
        }
    }
}