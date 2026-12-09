package com.unir.tfg.gastroarcea.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

/*
* SealedClass: no necesita else en los when. Mejor que un enum.
* Los objetos no tienen por que tener los mismos parametros.
* Con object: instancia unica en memoria
* */
sealed class BotonesBarraInferior (
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
) {
    object Home : BotonesBarraInferior(Screen.Feed.name, "Inicio", Icons.Default.Home)
    object Busqueda : BotonesBarraInferior(Screen.Filtrar.name, "Buscar",  Icons.Default.Search)
    object Mapa : BotonesBarraInferior(Screen.Mapa.name, "Mapa", Icons.Default.Map)
    object AddExperiencia : BotonesBarraInferior(Screen.AddExperiencia.name,"Añadir", Icons.Default.Add)

}