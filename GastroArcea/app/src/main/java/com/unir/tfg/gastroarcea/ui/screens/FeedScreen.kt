package com.unir.tfg.gastroarcea.ui.screens

import android.R.attr.enabled
import android.R.attr.onClick
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.ui.components.BarraInferior
import com.unir.tfg.gastroarcea.ui.navigation.BotonesBarraInferior
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModelFactory
import com.unir.tfg.gastroarcea.ui.viewmodel.LoginUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.LoginViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.LoginViewModelFactory

@Composable
        /**
         * Dos lambdas:  una par el logout y otra para el navigator del mainActivity
         */
fun FeedScreen(
    modifier: Modifier = Modifier,
    irAPantalla: (String) -> Unit,
    onLogoutSuccess: () -> Unit,
    viewModel: FeedViewModel = viewModel(factory = FeedViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsState()

    // Logout OK: notificamos para pasar al login
    LaunchedEffect(uiState) {
        if (uiState is FeedUiState.Success) {
            onLogoutSuccess()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            BarraInferior(
                rutaActual = BotonesBarraInferior.Home.ruta,
                irAPantalla = irAPantalla
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("¡Bienvenido a Gastro Arcea!")

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.onLogoutClick() },
                    enabled = uiState !is FeedUiState.Loading,
                    //modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar Sesión")
                }

                when (val state = uiState) {
                    is FeedUiState.Idle -> { /* Estado inicial */
                    }

                    is FeedUiState.Loading -> CircularProgressIndicator()
                    is FeedUiState.Success -> {/*se notifica con onLogoutSuccess*/
                    }

                    is FeedUiState.Error -> {
                        Text("Error: ${state.message}")
                    }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun FeedScreenPreview() {
    FeedScreen(
        irAPantalla = { println("Ir a pantalla") },
        onLogoutSuccess = {
            println("Logout")
        })
}
