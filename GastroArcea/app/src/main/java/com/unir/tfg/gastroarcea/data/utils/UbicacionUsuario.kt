package com.unir.tfg.gastroarcea.data.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat

/**
 * Ubicación conocida del dispositivo, si el usuario ha dado permiso.
 */
object UbicacionUsuario {

    @SuppressLint("MissingPermission")
    fun obtenerUbicacion(pContext: Context): Pair<Double, Double>? {
        val permiso = ContextCompat.checkSelfPermission(
            pContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    pContext,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

        if (!permiso) return null

        val locationManager = pContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val proveedores = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        val ubicacion = proveedores
            .mapNotNull { proveedor ->
                try {
                    locationManager.getLastKnownLocation(proveedor)
                } catch (_: Exception) {
                    null
                }
            }
            .maxByOrNull { it.time }

        return ubicacion?.let { Pair(it.latitude, it.longitude) }
    }
}