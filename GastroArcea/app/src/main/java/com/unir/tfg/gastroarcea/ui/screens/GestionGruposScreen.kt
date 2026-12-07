package com.unir.tfg.gastroarcea.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.ui.components.BannerGrupoPersonal
import com.unir.tfg.gastroarcea.ui.components.TarjetaGrupo
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import com.unir.tfg.gastroarcea.ui.theme.NavyPrimaryLight
import com.unir.tfg.gastroarcea.ui.viewmodel.GestionGruposUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.GestionGruposViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.GestionGruposViewModelFactory
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.unir.tfg.gastroarcea.ui.components.CabGenericoOpciones

@Composable
fun GestionGruposScreen(
    onVolver: () -> Unit,
    onVerDetalleGrupo: (Long) -> Unit,
    onUnirseGrupoClick: () -> Unit,
    onCrearGrupoClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GestionGruposViewModel = viewModel(
        factory = GestionGruposViewModelFactory(
            LocalContext.current.applicationContext
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.cargarGrupos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.mensajeError, uiState.mensajeExito) {
        uiState.mensajeError?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.limpiarMensajes()
        }
        uiState.mensajeExito?.let { exito ->
            Toast.makeText(context, exito, Toast.LENGTH_SHORT).show()
            viewModel.limpiarMensajes()
        }
    }

    GestionGruposContent(
        uiState = uiState,
        onVolver = onVolver,
        onExpandirGrupo = { grupoId -> viewModel.cargarMiembrosDeGrupo(grupoId) },
        onVerDetalleGrupo = onVerDetalleGrupo,
        onEliminarGrupo = { viewModel.eliminarGrupo(it) },
        onSalirGrupo = { viewModel.salirDeGrupo(it) },
        onUnirseGrupoClick = onUnirseGrupoClick,
        onCrearGrupoClick = onCrearGrupoClick,
        onActualizarNombreGrupo = { grupoId, nuevoNombre ->
            viewModel.actualizarNombreGrupo(
                grupoId,
                nuevoNombre
            )
        },
        modifier = modifier
    )
}

@Composable
fun GestionGruposContent(
    uiState: GestionGruposUiState,
    onVolver: () -> Unit,
    onExpandirGrupo: (Long) -> Unit,
    onVerDetalleGrupo: (Long) -> Unit,
    onEliminarGrupo: (GrupoDO) -> Unit,
    onSalirGrupo: (GrupoDO) -> Unit,
    onUnirseGrupoClick: () -> Unit,
    onCrearGrupoClick: () -> Unit,
    onActualizarNombreGrupo: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var grupoExpandidoId by remember { mutableStateOf<Long?>(null) }
    var grupoEliminar by remember { mutableStateOf<GrupoDO?>(null) }
    var grupoAbandonar by remember { mutableStateOf<GrupoDO?>(null) }

    val grupoPersonal = remember(uiState.grupos) {
        uiState.grupos.firstOrNull { it.nombre.trim().equals("Personal", ignoreCase = true) }
    }
    val gruposCompartidos = remember(uiState.grupos) {
        uiState.grupos.filterNot { it.nombre.trim().equals("Personal", ignoreCase = true) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CabGenericoOpciones(
                titulo = "Gestión de Grupos",
                onNavegacionClick = onVolver,
                containerColor = NavyPrimaryLight
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Acción secundaria: Crear grupo
                    OutlinedButton(
                        onClick = onCrearGrupoClick,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Crear",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Acción principal: Unirse a grupo
                    Button(
                        onClick = onUnirseGrupoClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GroupAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Unirse a grupo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.cargando && uiState.grupos.isEmpty()) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.grupos.isEmpty()) {
                Text(
                    text = "No tienes grupos disponibles",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
                ) {
                    grupoPersonal?.let { personal ->
                        item(key = personal.id) {
                            BannerGrupoPersonal(nombre = personal.nombre)
                        }
                    }

                    if (gruposCompartidos.isNotEmpty()) {
                        item(key = "header_compartidos") {
                            Text(
                                text = "Grupos compartidos (${gruposCompartidos.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    items(gruposCompartidos, key = { it.id }) { grupo ->
                        val esCreador = grupo.creator == uiState.usuarioActualId
                        val estaExpandido = grupoExpandidoId == grupo.id

                        TarjetaGrupo(
                            grupo = grupo,
                            miembros = uiState.miembrosPorGrupo[grupo.id].orEmpty(),
                            usuarioActualId = uiState.usuarioActualId,
                            esCreador = esCreador,
                            estaExpandido = estaExpandido,
                            cargandoMiembros = uiState.cargandoMiembrosGrupoId == grupo.id,
                            onToggleExpandir = {
                                grupoExpandidoId = if (estaExpandido) null else grupo.id
                                if (!estaExpandido) {
                                    onExpandirGrupo(grupo.id)
                                }
                            },
                            onGuardarNombre = { nuevoNombre ->
                                onActualizarNombreGrupo(grupo.id, nuevoNombre)
                            },
                            onEliminar = { grupoEliminar = grupo },
                            onSalir = { grupoAbandonar = grupo }
                        )
                    }
                }
            }

            if (uiState.cargando && uiState.grupos.isNotEmpty()) {
                LinearProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
            }
        }
    }

    // Confirmación para eliminar grupo
    grupoEliminar?.let { grupo ->
        AlertDialog(
            onDismissRequest = { grupoEliminar = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Eliminar grupo",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${grupo.nombre}\"? Se desvincularán todos sus miembros y experiencias asociadas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarGrupo(grupo)
                        grupoEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { grupoEliminar = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    // Confirmación para abandonar un grupo
    grupoAbandonar?.let { grupo ->
        AlertDialog(
            onDismissRequest = { grupoAbandonar = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Salir del grupo",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Quieres abandonar el grupo \"${grupo.nombre}\"? Dejarás de ver sus experiencias compartidas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSalirGrupo(grupo)
                        grupoAbandonar = null
                    }
                ) {
                    Text(
                        text = "Salir",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { grupoAbandonar = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GestionGruposScreenPreview() {
    val usuarioDemoId = "user-123"
    val gruposDemo = listOf(
        GrupoDO(
            id = 1L,
            nombre = "Personal",
            creator = usuarioDemoId,
            codigoInvitacion = "GA-000001"
        ),
        GrupoDO(
            id = 2L,
            nombre = "Familia",
            creator = usuarioDemoId,
            codigoInvitacion = "GA-84920A"
        ),
        GrupoDO(
            id = 3L,
            nombre = "Vinos",
            creator = "otro-usuario-456",
            codigoInvitacion = "GA-39104B"
        )
    )

    GastroArceaTheme {
        GestionGruposContent(
            uiState = GestionGruposUiState(
                grupos = gruposDemo,
                usuarioActualId = usuarioDemoId,
                cargando = false
            ),
            onVolver = {},
            onExpandirGrupo = {},
            onVerDetalleGrupo = {},
            onEliminarGrupo = {},
            onSalirGrupo = {},
            onUnirseGrupoClick = {},
            onCrearGrupoClick = {},
            onActualizarNombreGrupo = { _, _ -> }
        )
    }
}