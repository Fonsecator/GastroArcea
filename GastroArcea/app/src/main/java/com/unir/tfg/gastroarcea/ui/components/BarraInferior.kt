package com.unir.tfg.gastroarcea.ui.components

import android.R.attr.label
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unir.tfg.gastroarcea.domain.repository.ExperienciasRepository
import com.unir.tfg.gastroarcea.ui.navigation.BotonesBarraInferior

/**
 * Dibuja la barra inferior y dirige la navegación a la pantalla adecuada
 */
@Composable
fun BarraInferior(
    rutaActual: String?,
    irAPantalla: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val filtro by ExperienciasRepository.filtro.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface
    ) {
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            windowInsets = WindowInsets(0)
        ) {
            // Home
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.Home.ruta,
                onClick = {
                    if (rutaActual != BotonesBarraInferior.Home.ruta) irAPantalla(
                        BotonesBarraInferior.Home.ruta
                    )
                },
                icon = {
                    Icon(
                        BotonesBarraInferior.Home.icono,
                        contentDescription = BotonesBarraInferior.Home.titulo
                    )
                },
                label = { Text(BotonesBarraInferior.Home.titulo) },
                colors = itemColors
            )

            // Busqueda
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.Busqueda.ruta,
                onClick = {
                    if (rutaActual != BotonesBarraInferior.Busqueda.ruta) {
                        irAPantalla(BotonesBarraInferior.Busqueda.ruta)
                    }
                },
                icon = {
                    if (filtro.filtroActivado) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(text = filtro.numFiltrosActivos.toString())
                                }
                            }
                        ) {
                            Icon(
                                BotonesBarraInferior.Busqueda.icono,
                                contentDescription = BotonesBarraInferior.Busqueda.titulo
                            )
                        }
                    } else {
                        Icon(
                            BotonesBarraInferior.Busqueda.icono,
                            contentDescription = BotonesBarraInferior.Busqueda.titulo
                        )
                    }
                },
                label = { Text(BotonesBarraInferior.Busqueda.titulo) },
                colors = itemColors
            )

            //Mapa
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.Mapa.ruta,
                onClick = {
                    if (rutaActual != BotonesBarraInferior.Mapa.ruta) {
                        irAPantalla(BotonesBarraInferior.Mapa.ruta)
                    }
                },
                icon = {
                    Icon(
                        BotonesBarraInferior.Mapa.icono,
                        contentDescription = BotonesBarraInferior.Mapa.titulo
                    )
                },
                label = { Text(BotonesBarraInferior.Mapa.titulo) },
                colors = itemColors
            )

            // Añadir experiencia
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.AddExperiencia.ruta,
                onClick = {
                    if (rutaActual != BotonesBarraInferior.AddExperiencia.ruta) {
                        irAPantalla(BotonesBarraInferior.AddExperiencia.ruta)
                    }
                },
                icon = {
                    Surface(
                        shape = CircleShape, // o RoundedCornerShape(12.dp)
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = BotonesBarraInferior.AddExperiencia.icono,
                                contentDescription = BotonesBarraInferior.AddExperiencia.titulo,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                label = { Text(BotonesBarraInferior.AddExperiencia.titulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.surface,
                    unselectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.primary
                )
            )
        }

    }
}