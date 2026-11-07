package com.unir.tfg.gastroarcea.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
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
    object Busqueda : BotonesBarraInferior("search_screen", "Buscar", Icons.Default.Search)
    object AddExperiencia : BotonesBarraInferior("Screen.AddExperience","Añadir", Icons.Default.Add)
    object Perfil : BotonesBarraInferior("profile_screen", "Perfil", Icons.Default.Person)
}