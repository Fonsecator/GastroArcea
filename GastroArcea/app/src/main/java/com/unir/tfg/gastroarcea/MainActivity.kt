package com.unir.tfg.gastroarcea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unir.tfg.gastroarcea.ui.navigation.Screen
import com.unir.tfg.gastroarcea.ui.screens.AddExperienciaScreen
import com.unir.tfg.gastroarcea.ui.screens.FeedScreen
import com.unir.tfg.gastroarcea.ui.screens.LoginScreen
import com.unir.tfg.gastroarcea.ui.screens.RegistroScreen
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroArceaTheme {
                /**
                 * TODO: sacar la navegación de este tk. Crear un kt para la navegacion:
                 *  setContent {
                 *             Login2024Theme {
                 *                 navegacionGArece()<-Aqui va el navhost con el navcontroler o ¿¿se le pasa por parametro??
                 *             }
                 *         }
                 */
                val navegacion = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navegacion,
                        startDestination = Screen.Login.name,
                        modifier = Modifier.padding(innerPadding)
                    ) {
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
                        composable(route = Screen.AddExperiencia.name) {
                            AddExperienciaScreen(
                                modifier = Modifier.fillMaxSize(),
                                onAddExperienciaSuccess = {
                                    navegacion.popBackStack()
                                },
                                onCancelExperiencia= {
                                    navegacion.popBackStack()
                                }
                            )
                        }
                        //TODO: esta navegacion es distinta.
                        composable(route = Screen.Feed.name) {
                            FeedScreen(
                                modifier = Modifier.fillMaxSize(),
                                irAPantalla = { ruta ->
                                    navegacion.navigate(ruta) {
                                        popUpTo(navegacion.graph.startDestinationId) {
                                            saveState = true
                                            inclusive = false
                                        }
                                        //Eviita crear múltiples copias de la misma pantalla si se pulsa varias veces seguidas
                                        launchSingleTop = true
                                        // Restaura el estado visual de la pantalla al volver a ella
                                        restoreState = true
                                    }
                                },
                                onLogoutSuccess = {
                                    navegacion.navigate(Screen.Login.name) {
                                        popUpTo(Screen.Feed.name) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}