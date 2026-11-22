package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface
    ) {
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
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
                label = { Text(BotonesBarraInferior.Home.titulo) }
            )

            // Busqueda
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.Busqueda.ruta,
                onClick = { irAPantalla(BotonesBarraInferior.Busqueda.ruta) },
                icon = {
                    Icon(
                        BotonesBarraInferior.Busqueda.icono,
                        contentDescription = BotonesBarraInferior.Busqueda.titulo
                    )
                },
                label = { Text(BotonesBarraInferior.Busqueda.titulo) }
            )

            //Mapa
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.Mapa.ruta,
                onClick = { irAPantalla(BotonesBarraInferior.Mapa.ruta) },
                icon = {
                    Icon(
                        BotonesBarraInferior.Mapa.icono,
                        contentDescription = BotonesBarraInferior.Mapa.titulo
                    )
                },
                label = { Text(BotonesBarraInferior.Mapa.titulo) }
            )

            // Añadir experiencia
            NavigationBarItem(
                selected = rutaActual == BotonesBarraInferior.AddExperiencia.ruta,
                onClick = { irAPantalla((BotonesBarraInferior.AddExperiencia.ruta)) },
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
                    unselectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.primary
                )
            )
        }

    }
}