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
    context: Context,
    uri: Uri,
    maxDimension: Int = 1600,
    calidadJpeg: Int = 80
): ByteArray {

    //o file// o content//
    val rawBytes: ByteArray = if (uri.scheme == "file") {
        val path = uri.path ?: throw FileNotFoundException("Ruta inválida: $uri")
        File(path).readBytes()
    } else {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw FileNotFoundException("No se encuentra la imagen: $uri")
    }

    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, options)

    options.inSampleSize = calcularReduccion(options, maxDimension, maxDimension)
    options.inJustDecodeBounds = false

    val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, options)
        ?: throw IllegalArgumentException("El archivo no es una imagen válida")

    return try {
        ByteArrayOutputStream().use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, calidadJpeg, outputStream)
            outputStream.toByteArray()
        }
    } finally {
        bitmap.recycle()
    }
}

/**
 * Calcula el factor de reducción para cargar una imagen en memoria.
 * La imagen va dividiendo a la mitad hasta que sus dimensiones sean menores o iguales que las
 * máximas que se pasan por parametro.
 */
private fun calcularReduccion(
    optionsBM: BitmapFactory.Options,
    anchoMax: Int,
    altoMax: Int
): Int {
    val (altoImg: Int, anchoImg: Int) = optionsBM.outHeight to optionsBM.outWidth
    var reduccion = 1
    if (altoImg > altoMax || anchoImg > anchoMax) {
        val mitadAlto = altoImg / 2
        val mitadAncho = anchoImg / 2
        while (mitadAlto / reduccion >= altoMax && mitadAncho / reduccion >= anchoMax) {
            reduccion *= 2
        }
    }
    return reduccion
}

suspend fun copiarACacheLocal(context: Context, uri: Uri): Uri = withContext(Dispatchers.IO) {
    val archivoTemporal = File(context.cacheDir, "temp_exp_${UUID.randomUUID()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        archivoTemporal.outputStream().use { output ->
            input.copyTo(output)
        }
    } ?: throw FileNotFoundException("No se pudo leer la imagen seleccionada")

    Uri.fromFile(archivoTemporal)
}