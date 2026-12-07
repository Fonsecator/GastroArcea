package com.unir.tfg.gastroarcea.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unir.tfg.gastroarcea.ui.screens.AddExperienciaScreen
import com.unir.tfg.gastroarcea.ui.screens.CrearGrupoScreen
import com.unir.tfg.gastroarcea.ui.screens.FeedScreen
import com.unir.tfg.gastroarcea.ui.screens.GestionGruposScreen
import com.unir.tfg.gastroarcea.ui.screens.LoginScreen
import com.unir.tfg.gastroarcea.ui.screens.MapaScreen
import com.unir.tfg.gastroarcea.ui.screens.RegistroScreen
import com.unir.tfg.gastroarcea.ui.screens.UnirseGrupoScreen
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModelFactory

@Composable
fun GArceaNav(
    modifier: Modifier = Modifier,
    navegacion: NavHostController = rememberNavController()
) {

    /**
     * Si vamos a añadir una experiencia, la pantalla se aplica sobre la que estamos. Si se
     * cancela se puede volver al mapa o al feed.
     * Si no vamos a añadir una experiencia vamos al mapa o al feed manejando la pila de pantallas
     */
    val navegarDesdeBarraInferior: (String) -> Unit = { rutaDestino ->
        if (rutaDestino == Screen.AddExperiencia.name) {
            navegacion.navigate(rutaDestino) {
                launchSingleTop = true
            }
        } else {
            navegacion.navigate(rutaDestino) {
                popUpTo(Screen.Feed.name) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        //Pinta el composable correspondiente a la ruta
        NavHost(
            navController = navegacion,
            //Inicia en el login
            startDestination = Screen.Login.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            //Desde el login vamos al registro con su enlace o al feed por login exitoso.
            composable(route = Screen.Login.name) {
                LoginScreen(
                    modifier = Modifier.fillMaxSize(),
                    onLoginSuccess = {
                        navegacion.navigate(Screen.Feed.name) {
                            popUpTo(Screen.Login.name) { inclusive = true }
                        }
                    },
                    onGoToRegistro = {
                        navegacion.navigate(Screen.Registro.name) {
                            popUpTo(Screen.Login.name) { inclusive = false }
                        }
                    }
                )
            }

            //Desde el registro vamos al login
            composable(route = Screen.Registro.name) {
                RegistroScreen(
                    modifier = Modifier.fillMaxSize(),
                    onRegistroSuccess = {
                        navegacion.navigate(Screen.Login.name) {
                            popUpTo(Screen.Registro.name) { inclusive = true }
                        }
                    }
                )
            }

            //Al añadir experiencia navegamos al feed o a la pantalla anterior (feed o mapa)
            //si cancelamos
            composable(route = Screen.AddExperiencia.name) {
                AddExperienciaScreen(
                    modifier = Modifier.fillMaxSize(),
                    onAddExperienciaSuccess = {
                        navegacion.navigate(Screen.Feed.name) {
                            popUpTo(Screen.Feed.name) { inclusive = true }
                            launchSingleTop = true
                        }
                        navegacion.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("recargar_feed", true)
                    },
                    onCancelExperiencia = {
                        navegacion.popBackStack()
                    }
                )
            }

            /**
             * Recargar el feed al añadir una experiencia
             * Con logout salimos al login y destruimos la pantalla del feed
             * Con ir a pantalla se manejan los destinos de la barra inferior.
             */
            composable(route = Screen.Feed.name) {
                val feedViewModel: FeedViewModel = viewModel(factory = FeedViewModelFactory())

                val savedStateHandle = navegacion.currentBackStackEntry?.savedStateHandle
                val recargarFeed by savedStateHandle
                    ?.getStateFlow("recargar_feed", false)
                    ?.collectAsStateWithLifecycle()
                    ?: remember { mutableStateOf(false) }

                LaunchedEffect(recargarFeed) {
                    if (recargarFeed) {
                        feedViewModel.cargarFeedExperiencias(isRefresh = true)
                        savedStateHandle?.set("recargar_feed", false)
                    }
                }

                FeedScreen(
                    modifier = Modifier.fillMaxSize(),
                    irAPantalla = navegarDesdeBarraInferior,
                    onLogoutSuccess = {
                        navegacion.navigate(Screen.Login.name) {
                            popUpTo(Screen.Feed.name) { inclusive = true }
                        }
                    },
                    viewModel = feedViewModel
                )
            }

            /**
             * Gestion de grupos (en el menu superior). Carga la gestion de grupos (se ve el detalle,
             * muestra el codigo de invitacion y permite eliminar o abandonar grupo desde al propia ventana).
             * Se navega a:
             * -Vuelve a la pantalla anterior
             * -Va a añadir grupo
             * -Va a abandonar grupo
             */
            composable(route = Screen.GestionGrupos.name) {
                GestionGruposScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVolver = {
                        navegacion.popBackStack()
                    },
                    onVerDetalleGrupo = { grupoId ->
                        // Pendiente: navegar a DetalleGrupo con grupoId
                    },
                    onUnirseGrupoClick = {
                        navegacion.navigate(Screen.UnirseGrupo.name)
                    },
                    onCrearGrupoClick = {
                        navegacion.navigate(Screen.CrearGrupo.name)
                    }
                )
            }

            //Desde unirse a grupo se vuelve a la gestion de grupos
            composable(route = Screen.UnirseGrupo.name) {
                UnirseGrupoScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVolver = {
                        navegacion.popBackStack()
                    },
                    onUnirseSuccess = {
                        navegacion.popBackStack()
                    }
                )
            }

            //Desde crear grupo se vuelve a la gestion de grupos
            composable(route = Screen.CrearGrupo.name) {
                CrearGrupoScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVolver = {
                        navegacion.popBackStack()
                    },
                    onCrearSuccess = {
                        navegacion.popBackStack()
                    }
                )
            }

            //Ventana del mapa. Se vuelve a la anterior (feed)
            composable(route = Screen.Mapa.name) {
                MapaScreen(
                    modifier = Modifier.fillMaxSize(),
                    irAPantalla = navegarDesdeBarraInferior,
                    onVolver = {
                        navegacion.popBackStack()
                    }
                )
            }
        }
    }
}