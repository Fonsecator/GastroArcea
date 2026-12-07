package com.unir.tfg.gastroarcea.data.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.File
import java.util.UUID

/**
 * Comprime una imagen para evitar problemas de memoria: se reduce su tamaño en pixels por
 * debajo de unos niveles maximos.
 */
fun comprimirImagen(
    pContext: Context,
    pUri: Uri,
    pMaxDimension: Int = 1600,
    pCalidadJpeg: Int = 80
): ByteArray {

    //o file// o content//
    val rawBytes: ByteArray = if (pUri.scheme == "file") {
        val path = pUri.path ?: throw FileNotFoundException("Ruta inválida: $pUri")
        File(path).readBytes()
    } else {
        pContext.contentResolver.openInputStream(pUri)?.use { it.readBytes() }
            ?: throw FileNotFoundException("No se encuentra la imagen: $pUri")
    }

    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, options)

    options.inSampleSize = calcularReduccion(options, pMaxDimension, pMaxDimension)
    options.inJustDecodeBounds = false

    val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, options)
        ?: throw IllegalArgumentException("El archivo no es una imagen válida")

    return try {
        ByteArrayOutputStream().use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, pCalidadJpeg, outputStream)
            outputStream.toByteArray()
        }
    } finally {
        bitmap.recycle()
    }
}

/**
 * Calcula el factor de reducción para cargar una imagen en memoria.
 * La imagen se va dividiendo a la mitad hasta que sus dimensiones sean menores o iguales que las
 * máximas que se pasan por parametro.
 */
private fun calcularReduccion(
    pOptionsBM: BitmapFactory.Options,
    pAnchoMax: Int,
    pAltoMax: Int
): Int {
    val (altoImg: Int, anchoImg: Int) = pOptionsBM.outHeight to pOptionsBM.outWidth
    var reduccion = 1
    if (altoImg > pAltoMax || anchoImg > pAnchoMax) {
        val mitadAlto = altoImg / 2
        val mitadAncho = anchoImg / 2
        while (mitadAlto / reduccion >= pAltoMax && mitadAncho / reduccion >= pAnchoMax) {
            reduccion *= 2
        }
    }
    return reduccion
}

/**
 * Las imagenes a subir al almacenamiento se copian a la cache local para evitar problemas de
 * permisos a la hora de subirlas
 */
suspend fun copiarACacheLocal(pContext: Context, pUri: Uri): Uri = withContext(Dispatchers.IO) {
    val archivoTemporal = File(pContext.cacheDir, "temp_exp_${UUID.randomUUID()}.jpg")
    pContext.contentResolver.openInputStream(pUri)?.use { input ->
        archivoTemporal.outputStream().use { output ->
            input.copyTo(output)
        }
    } ?: throw FileNotFoundException("No se pudo leer la imagen seleccionada")

    Uri.fromFile(archivoTemporal)
}