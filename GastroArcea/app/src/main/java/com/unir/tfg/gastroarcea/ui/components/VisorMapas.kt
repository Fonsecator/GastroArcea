package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.data.ds.ClientOpenStreetMap
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.infowindow.InfoWindow
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.views.overlay.Marker
import com.unir.tfg.gastroarcea.R
import androidx.compose.foundation.isSystemInDarkTheme
import org.osmdroid.views.overlay.TilesOverlay

@Composable
fun VisorMapas(
    modifier: Modifier = Modifier,
    centroInicial: GeoPoint = GeoPoint(40.4168, -3.7038),
    zoomInicial: Double = 12.0,
    tienePermisoUbicacion: Boolean = false,
    onMapReady: (MapView, MyLocationNewOverlay) -> Unit = { _, _ -> },
    experiencias: List<ExperienciaFeedDO> = emptyList()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permisoActual by rememberUpdatedState(tienePermisoUbicacion)

    val mapView = remember {
        ClientOpenStreetMap.init(context)
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 4.0
            maxZoomLevel = 19.0
            controller.setZoom(zoomInicial)
            controller.setCenter(centroInicial)
        }
    }

    val locationOverlay = remember(mapView) {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).also { overlay ->
            mapView.overlays.add(overlay)
        }
    }

    LaunchedEffect(tienePermisoUbicacion) {
        if (tienePermisoUbicacion) {
            val provider = locationOverlay.myLocationProvider ?: GpsMyLocationProvider(context)
            locationOverlay.enableMyLocation(provider)
        } else {
            locationOverlay.disableMyLocation()
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    mapView.onResume()
                    if (permisoActual) {
                        val provider =
                            locationOverlay.myLocationProvider ?: GpsMyLocationProvider(context)
                        locationOverlay.enableMyLocation(provider)
                    }
                }

                Lifecycle.Event.ON_PAUSE -> {
                    locationOverlay.disableMyLocation()
                    mapView.onPause()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            locationOverlay.disableMyLocation()
            mapView.overlays.clear()
            mapView.onDetach()
        }
    }

    LaunchedEffect(mapView) {
        onMapReady(mapView, locationOverlay)
    }

    LaunchedEffect(mapView, experiencias) {
        marcadoresExperiencias(
            mapView = mapView,
            experiencias = experiencias
        )
    }

    val esModoOscuro = isSystemInDarkTheme()
    LaunchedEffect(mapView, esModoOscuro) {
        if (esModoOscuro) {
            mapView.overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
        } else {
            mapView.overlayManager.tilesOverlay.setColorFilter(null)
        }
        mapView.invalidate()
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}


fun marcadoresExperiencias(
    mapView: MapView,
    experiencias: List<ExperienciaFeedDO>,
    onMarkerClick: ((ExperienciaFeedDO) -> Unit)? = null
) {
    InfoWindow.closeAllInfoWindowsOn(mapView)
    mapView.overlays.removeAll { it is Marker }

    val pin = ContextCompat.getDrawable(mapView.context, R.drawable.baseline_location_pin_48)

    experiencias.forEach { exp ->
        val lat = exp.latitud
        val lon = exp.longitud

        if (lat != null && lon != null) {
            val marker = Marker(mapView).apply {
                position = GeoPoint(lat, lon)
                title = exp.lugar
                snippet = "${exp.valoracion} ★ · ${exp.creador_nombre}"
                subDescription = exp.direccion
                icon = pin
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                setOnMarkerClickListener { clickedMarker, _ ->
                    clickedMarker.showInfoWindow()
                    onMarkerClick?.invoke(exp)
                    true
                }

            }
            mapView.overlays.add(marker)
        }
    }

    mapView.invalidate()
}