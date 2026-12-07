package com.unir.tfg.gastroarcea.data.ds

import android.content.Context
import android.net.Uri
import com.unir.tfg.gastroarcea.data.ImagenSubida
import com.unir.tfg.gastroarcea.data.ds.ClientSupabase.supabaseClient
import com.unir.tfg.gastroarcea.data.utils.comprimirImagen
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.io.IOException
import java.util.UUID

/**
 * Data source de almacenamiento: Supabase Storage.
 */
class StorageDS {

    /**
     * Sube al storage una imagen de experiencia y devuelve la URL
     * TODO: soportar multiples formatos no solo jpg
     */
    private suspend fun uploadImagenExperiencia(pAppContext: Context, pUri: Uri): ImagenSubida =
        withContext(Dispatchers.IO) {

            val bytes = comprimirImagen(pContext = pAppContext, pUri)
            val nombreFich = "experiencia_${UUID.randomUUID()}.jpg"
            val bucket = supabaseClient.storage.from("ExperienciasImgs")
            bucket.upload(nombreFich, bytes) {
                upsert = false
            }
            bucket.publicUrl(nombreFich)

            //Datos de la imagen que se ha subido
            ImagenSubida(
                fileName = nombreFich,
                urlPublica = bucket.publicUrl(nombreFich)
            )
        }

    /**
     * Elimina las imagenes de storage.
     */
    suspend fun eliminarImagenes(pNombreFicheros: List<String>) =
        withContext(Dispatchers.IO) {
            if (pNombreFicheros.isEmpty()) return@withContext
            runCatching {
                supabaseClient.storage.from("ExperienciasImgs").delete(pNombreFicheros)
            }
        }

    suspend fun uploadImagenesExperiencia(
        pAppContext: Context,
        pUris: List<Uri>
    ): List<ImagenSubida> =
        withContext(Dispatchers.IO) {
            val imgsSubidas = mutableListOf<ImagenSubida>()

            try {
                for (uri in pUris) {
                    val imgSubida = uploadImagenExperiencia(pAppContext, uri)
                    imgsSubidas.add(imgSubida)
                }
                imgsSubidas
            } catch (e: CancellationException) {
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw e
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw IOException(
                    "Alguna de las imágenes seleccionadas no encuentra en el dispositivo",
                    e
                )
            } catch (e: SecurityException) {
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw IOException("No se puede acceder a alguna de las imágenes seleccionadas.", e)
            } catch (e: RestException) {
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw IOException(
                    "Error del servidor al subir una de las imagenes seleccionadas (${e.statusCode}): ${e.error}.",
                    e
                )
            } catch (e: HttpRequestException) {
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw IOException(
                    "Error de conexión al subir alguna de las imagenes seleccionadas.",
                    e
                )
            } catch (e: OutOfMemoryError) {
                eliminarImagenes(imgsSubidas.map { it.fileName })
                throw IOException("Alguna de las imagenes seleccionadas es demasiado grande.", e)
            }
        }
}