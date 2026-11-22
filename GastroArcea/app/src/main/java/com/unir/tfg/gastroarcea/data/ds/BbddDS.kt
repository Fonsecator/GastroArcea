package com.unir.tfg.gastroarcea.data.ds

import android.R.attr.order
import com.unir.tfg.gastroarcea.data.ExperienciaDO
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.ExperienciaResultDO
import com.unir.tfg.gastroarcea.data.ImagenExperienciaDO
import com.unir.tfg.gastroarcea.data.ds.ClientSupabase.supabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class BbddDS {

    suspend fun obtenerExperiencias(): List<ExperienciaFeedDO> {
        return supabaseClient.postgrest["gastroarcea_v_experiencias_feed"]
            .select(
                columns = Columns.raw("*, imagenesExperiencia(*)")
            ) {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<ExperienciaFeedDO>()
    }

    suspend fun guardarExperiencia(
        pExperiencia: ExperienciaDO,
        urlsImagenes: List<String> = emptyList()
    ) {
        val newExperiencia = supabaseClient.postgrest["experiencias"]
            .insert(pExperiencia) {
                select()
            }
            .decodeSingle<ExperienciaResultDO>()
        println("Experiencia guardada con ID: ${newExperiencia.id}")

        if (urlsImagenes.isNotEmpty()) {
            try {
                val imagenesDO = urlsImagenes.map { url ->
                    ImagenExperienciaDO(
                        url = url,
                        idExperiencia = newExperiencia.id
                    )
                }

                supabaseClient.postgrest["imagenesExperiencia"].insert(imagenesDO)
            } catch (e: Exception) {
                //TODO: meter en POSTGRESQL una funcion para hacer la
                // inseercion de la experiencia y URLS en una transaccion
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
    }
}