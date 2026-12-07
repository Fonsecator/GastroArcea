package com.unir.tfg.gastroarcea.data.ds

import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.ExperienciaGrupoDO
import com.unir.tfg.gastroarcea.data.ExperienciaResultDO
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.ImagenExperienciaDO
import com.unir.tfg.gastroarcea.data.MiembroGrupoDO
import com.unir.tfg.gastroarcea.data.ds.ClientSupabase.supabaseClient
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
}