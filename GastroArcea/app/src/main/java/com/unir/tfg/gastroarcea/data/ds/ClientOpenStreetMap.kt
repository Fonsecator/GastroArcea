package com.unir.tfg.gastroarcea.data.ds

import android.content.Context
import org.osmdroid.config.Configuration
import java.io.File

/**
 * Inicializa la libreria OSMDroid para OpenStreetMap
 */
object ClientOpenStreetMap {
    private var flagInicializado = false

    fun init(pContext: Context) {
        if (flagInicializado) return

        val appContext = pContext.applicationContext
        Configuration.getInstance().apply {
            userAgentValue = appContext.packageName
            osmdroidBasePath = File(appContext.cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
            flagInicializado = true
        }
    }
}