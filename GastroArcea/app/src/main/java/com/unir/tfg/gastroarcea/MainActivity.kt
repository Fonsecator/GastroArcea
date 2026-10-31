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
import com.unir.tfg.gastroarcea.ui.screens.FeedScreen
import com.unir.tfg.gastroarcea.ui.screens.LoginScreen
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroArceaTheme {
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
                                }
                            )
                        }
                        composable(route = Screen.Feed.name) {
                            FeedScreen(modifier = Modifier.fillMaxSize(),
                                onLogoutClick = {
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