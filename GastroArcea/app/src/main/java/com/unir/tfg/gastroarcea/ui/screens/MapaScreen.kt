package com.unir.tfg.gastroarcea.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.domain.repository.ExperienciasRepository.experiencias
import com.unir.tfg.gastroarcea.ui.components.BarraInferior
import com.unir.tfg.gastroarcea.ui.components.CabGenericoOpciones
import com.unir.tfg.gastroarcea.ui.components.VisorMapas
import com.unir.tfg.gastroarcea.ui.navigation.BotonesBarraInferior
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import com.unir.tfg.gastroarcea.ui.theme.NavyPrimaryLight
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModelFactory
import com.unir.tfg.gastroarcea.ui.viewmodel.MapaViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.MapaViewModelFactory
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun MapaScreen(
    irAPantalla: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel(factory = MapaViewModelFactory())
) {
    val experiencias by viewModel.experiencias.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var locationOverlayRef by remember { mutableStateOf<MyLocationNewOverlay?>(null) }

    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val centrarEnUsuario: () -> Unit = {
        val ubicacion = locationOverlayRef?.myLocation
        val map = mapViewRef
        if (ubicacion != null && map != null) {
            map.controller.animateTo(ubicacion, 15.5, 800L)
        } else {
            locationOverlayRef?.runOnFirstFix {
                val primeraUbicacion = locationOverlayRef?.myLocation
                if (primeraUbicacion != null) {
                    map?.post {
                        map.controller.animateTo(primeraUbicacion, 15.5, 800L)
                    }
                }
            }
            Toast.makeText(context, "Obteniendo ubicación GPS...", Toast.LENGTH_SHORT).show()
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        tienePermisoUbicacion = concedido
        if (concedido) {
            centrarEnUsuario()
        } else {
            Toast.makeText(
                context,
                "Permiso de ubicación necesario para centrar el mapa",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!tienePermisoUbicacion) {
            permisoLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CabGenericoOpciones(
                titulo = "Mapa de Experiencias",
                onNavegacionClick = onVolver,
                containerColor = NavyPrimaryLight,
                contentDescriptionIcono = "Volver atrás"
            )
        },
        bottomBar = {
            BarraInferior(
                rutaActual = BotonesBarraInferior.Mapa.ruta,
                irAPantalla = irAPantalla
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            VisorMapas(
                modifier = Modifier.fillMaxSize(),
                tienePermisoUbicacion = tienePermisoUbicacion,
                onMapReady = { mapView, locationOverlay ->
                    mapViewRef = mapView
                    locationOverlayRef = locationOverlay
                },
                experiencias = experiencias
            )

            SmallFloatingActionButton(
                onClick = {
                    if (tienePermisoUbicacion) {
                        centrarEnUsuario()
                    } else {
                        permisoLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Centrar en mi ubicación"
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MapaScreenPreview() {
    GastroArceaTheme {
        MapaScreen(
            irAPantalla = {},
            onVolver = {}
        )
    }
}