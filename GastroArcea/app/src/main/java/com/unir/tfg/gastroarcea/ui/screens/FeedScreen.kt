package com.unir.tfg.gastroarcea.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.ui.components.BarraInferior
import com.unir.tfg.gastroarcea.ui.components.CabFeedGastroArcea
import com.unir.tfg.gastroarcea.ui.components.ExperienciaCard
import com.unir.tfg.gastroarcea.ui.navigation.BotonesBarraInferior
import com.unir.tfg.gastroarcea.ui.navigation.Screen
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModelFactory
import kotlinx.coroutines.launch

@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    irAPantalla: (String) -> Unit,
    onLogoutSuccess: () -> Unit,
    viewModel: FeedViewModel = viewModel(factory = FeedViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsState()

    //Modifica la visibilidad del menu
    var menuExpandido by remember { mutableStateOf(false) }

    //Funcionalidad para volver al primer elemento del feed al pulsar en la cabecera
    val listExperienciasState = rememberLazyListState()
    val listExpeCoroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (uiState is FeedUiState.Idle) {
            viewModel.cargarFeedExperiencias()
        }
    }

    LaunchedEffect(uiState) {
        val currentState = uiState
        if (currentState is FeedUiState.Success &&
            currentState.scrollToTop &&
            currentState.experiencias.isNotEmpty()
        ) {
            listExperienciasState.animateScrollToItem(0)
            viewModel.onScrollToTopConsumido()
        }
    }

    // Logout OK: notificamos para pasar al login
    LaunchedEffect(uiState) {
        if (uiState is FeedUiState.LogoutSuccess) {
            viewModel.resetUiState()
            onLogoutSuccess()
        }
    }

    // Barra superior + barra de navegacion inferior  + feed de experiencias
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                CabFeedGastroArcea(
                    menuExpandido = menuExpandido,
                    onMenuExpandidoChange = { menuExpandido = it },
                    onLogoutClick = { viewModel.onLogoutClick() },
                    irAPantalla = irAPantalla,
                    //Funcionalidad para volver al primer elemento del feed al pulsar en la cabecera
                    onCabFeedClick = {
                        listExpeCoroutineScope.launch {
                            listExperienciasState.animateScrollToItem(0)
                        }
                    }
                )
            }
        },

        bottomBar = {
            BarraInferior(
                rutaActual = BotonesBarraInferior.Home.ruta,
                irAPantalla = irAPantalla
            )
        }
    ) { innerPadding ->
        //LazyColumn que se refresca al deslizar hacia arriba desde el primer elemento
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is FeedUiState.Idle -> {}
                is FeedUiState.Loading -> CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )

                is FeedUiState.LogoutSuccess -> {
                    Text(
                        text = "¡Logout OK!",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                is FeedUiState.Success -> {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.cargarFeedExperiencias(isRefresh = true) },
                        modifier = modifier.fillMaxSize()
                    ) {
                        if (state.experiencias.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Aún no hay experiencias publicadas",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listExperienciasState,
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = state.experiencias,
                                    key = { experiencia -> experiencia.id }
                                ) { experiencia ->
                                    ExperienciaCard(
                                        experiencia,
                                        onFavoritoClick = { viewModel.actualizarFavorito(experiencia.id) },
                                        onClick = {
                                            irAPantalla("${Screen.DetalleExperiencia.name}/${experiencia.id}")
                                        })
                                }
                            }
                        }
                    }
                }

                is FeedUiState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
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
        },
        viewModel = viewModel(factory = FeedViewModelFactory())
    )
}