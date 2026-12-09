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
import kotlinx.coroutines.NonCancellable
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

            suspend fun limpiarSubidasParciales() {
                if (imgsSubidas.isNotEmpty()) {
                    withContext(NonCancellable) {
                        runCatching {
                            eliminarImagenes(imgsSubidas.map { it.fileName })
                        }
                    }
                }
            }

            try {
                for (uri in pUris) {
                    val imgSubida = uploadImagenExperiencia(pAppContext, uri)
                    imgsSubidas.add(imgSubida)
                }
                imgsSubidas
            } catch (e: CancellationException) {
                limpiarSubidasParciales()
                throw e
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
                limpiarSubidasParciales()
                throw IOException(
                    "Alguna de las imágenes seleccionadas no se encuentra en el dispositivo",
                    e
                )
            } catch (e: SecurityException) {
                limpiarSubidasParciales()
                throw IOException("No se puede acceder a alguna de las imágenes seleccionadas.", e)
            } catch (e: RestException) {
                limpiarSubidasParciales()
                throw IOException(
                    "Error del servidor al subir una de las imágenes seleccionadas (${e.statusCode}): ${e.error}.",
                    e
                )
            } catch (e: HttpRequestException) {
                limpiarSubidasParciales()
                throw IOException(
                    "Error de conexión al subir alguna de las imágenes seleccionadas.",
                    e
                )
            } catch (e: OutOfMemoryError) {
                limpiarSubidasParciales()
                throw IOException("Alguna de las imágenes seleccionadas es demasiado grande.", e)
            } catch (e: Exception) {
                limpiarSubidasParciales()
                throw IOException("Error inesperado al subir las imágenes seleccionadas.", e)
            }
        }
}