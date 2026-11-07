package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    NavigationBar(
        modifier = modifier
    ) {
        // Home
        NavigationBarItem(
            selected = rutaActual == BotonesBarraInferior.Home.ruta,
            onClick = { irAPantalla(BotonesBarraInferior.Home.ruta) },
            icon = { Icon(BotonesBarraInferior.Home.icono, contentDescription = BotonesBarraInferior.Home.titulo) },
            label = { Text(BotonesBarraInferior.Home.titulo) }
        )

        // Busqueda
        NavigationBarItem(
            selected = rutaActual == BotonesBarraInferior.Busqueda.ruta,
            onClick = { irAPantalla(BotonesBarraInferior.Busqueda.ruta) },
            icon = { Icon(BotonesBarraInferior.Busqueda.icono, contentDescription = BotonesBarraInferior.Busqueda.titulo) },
            label = { Text(BotonesBarraInferior.Busqueda.titulo) }
        )

        // Añadir experiencia
        NavigationBarItem(
            selected = rutaActual == BotonesBarraInferior.AddExperiencia.ruta,
            onClick = {irAPantalla((BotonesBarraInferior.AddExperiencia.ruta))},
            icon = {
                Icon(
                    imageVector = BotonesBarraInferior.AddExperiencia.icono,
                    contentDescription = BotonesBarraInferior.AddExperiencia.titulo
                )
            },
            label = { Text(BotonesBarraInferior.AddExperiencia.titulo) },
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedTextColor = MaterialTheme.colorScheme.primary
            )
        )

        //Perfil de usuario
        NavigationBarItem(
            selected = rutaActual == BotonesBarraInferior.Perfil.ruta,
            onClick = { irAPantalla(BotonesBarraInferior.Perfil.ruta) },
            icon = { Icon(BotonesBarraInferior.Perfil.icono, contentDescription = BotonesBarraInferior.Perfil.titulo) },
            label = { Text(BotonesBarraInferior.Perfil.titulo) }
        )
    }
}