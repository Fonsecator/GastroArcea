package com.unir.tfg.gastroarcea.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.domain.ExperienciaConfig
import com.unir.tfg.gastroarcea.ui.components.CabGenericoOpciones
import com.unir.tfg.gastroarcea.ui.components.CampoFecha
import com.unir.tfg.gastroarcea.ui.components.SelectorCaritas
import com.unir.tfg.gastroarcea.ui.components.SelectorFotografias
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import com.unir.tfg.gastroarcea.ui.theme.NavyPrimaryLight
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaUiEvent
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaViewModelFactory
import com.unir.tfg.gastroarcea.ui.viewmodel.ExperienciaFormMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun AddExperienciaScreen(
    modifier: Modifier = Modifier,
    experienciaId: Long? = null,
    onAddExperienciaSuccess: () -> Unit,
    onCancelExperiencia: () -> Unit,
    viewModel: AddExperienciaViewModel = viewModel(
        key = "experiencia_form_${experienciaId ?: "nueva"}",
        factory = AddExperienciaViewModelFactory(
            appContext = LocalContext.current.applicationContext,
            experienciaId = experienciaId
        )
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val ubicacionBringIntoView = remember { BringIntoViewRequester() }

    val modo = uiState.mode
    val esModoDetalle = modo is ExperienciaFormMode.Detalle
    val camposHabilitados = !esModoDetalle && !uiState.isSaving

    //Ojo volver hacia atras
    val gestionarRetroceso: () -> Unit = {
        if (!uiState.isSaving) {
            if (modo is ExperienciaFormMode.Editar) {
                focusManager.clearFocus()
                viewModel.onCancelarEdicion()
            } else {
                onCancelExperiencia()
            }
        }
    }

    BackHandler(enabled = modo is ExperienciaFormMode.Editar && !uiState.isSaving) {
        gestionarRetroceso()
    }
    //

    LaunchedEffect(uiState.sugerenciasUbicacion) {
        if (uiState.sugerenciasUbicacion.isNotEmpty()) {
            ubicacionBringIntoView.bringIntoView()
        }
    }

    // Registro de la experiencia: eventos de ok o error.
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is AddExperienciaUiEvent.Success -> {
                    onAddExperienciaSuccess() // Volver al feed tras publicar
                }

                is AddExperienciaUiEvent.Error -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    /**
     * Selector de fotografías.
     * Para prevenir errores de usuario, solo se va a permitir seleccionar
     * el número de fotos restantes hasta ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA.
     * El componente necesita al menos 2. Por tanto, hay que usar un PickVisualMedia para una imagen
     * y deshabilitar el botón si ya están todas seleccionadas.
     */
    val selectorMultipleFotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(
            maxItems = (ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA - uiState.fotografiasExperiencia.size).coerceAtLeast(
                2
            )
        )
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.onFotografiasSeleccionadas(uris)
        }
    }

    val selectorSimpleFotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onFotografiasSeleccionadas(listOf(uri))
        }
    }

    val ScreenHorizontalPadding = 16.dp

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurface,
        disabledLeadingIconColor = MaterialTheme.colorScheme.secondary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    val tituloTopBar = when (modo) {
        is ExperienciaFormMode.Crear -> "Nueva Experiencia"
        is ExperienciaFormMode.Detalle -> "Detalle de Experiencia"
        is ExperienciaFormMode.Editar -> "Editar Experiencia"
    }

    val formularioValido = uiState.nombreExperiencia.isNotBlank() &&
            uiState.fotografiasExperiencia.isNotEmpty() &&
            !uiState.isSaving

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },

        topBar = {
            CabGenericoOpciones(
                titulo = tituloTopBar,
                onNavegacionClick = onCancelExperiencia,
                containerColor = NavyPrimaryLight,
                habilitado = !uiState.isSaving
            )
        },
        bottomBar = {
            when (modo) {
                is ExperienciaFormMode.Crear -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Button(
                            onClick = viewModel::onGuardarExperiencia,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ScreenHorizontalPadding, vertical = 12.dp),
                            enabled = formularioValido,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Publicar experiencia")
                        }
                    }
                }

                is ExperienciaFormMode.Detalle -> {
                    if (modo.esPropietario) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Button(
                                onClick = viewModel::onActivarEdicion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = ScreenHorizontalPadding, vertical = 12.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Editar experiencia")
                            }
                        }
                    }
                }

                is ExperienciaFormMode.Editar -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ScreenHorizontalPadding, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = gestionarRetroceso,
                                enabled = !uiState.isSaving,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar")
                            }

                            Button(
                                onClick = viewModel::onGuardarExperiencia,
                                enabled = formularioValido,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text("Guardar cambios")
                            }
                        }
                    }
                }
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = ScreenHorizontalPadding,
                    end = ScreenHorizontalPadding,
                    top = 16.dp,
                    bottom = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {

            OutlinedTextField(
                value = uiState.nombreExperiencia,
                onValueChange = viewModel::onNombreChanged,
                placeholder = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.nombreExperiencia.isEmpty() && camposHabilitados) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            "Lugar de la experiencia",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 15.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.secondary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.secondary,
                    disabledContainerColor = MaterialTheme.colorScheme.secondary,
                    focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    disabledTextColor = MaterialTheme.colorScheme.onSecondary,
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                    disabledBorderColor = MaterialTheme.colorScheme.secondary,
                    cursorColor = MaterialTheme.colorScheme.onSecondary
                ),
                enabled = camposHabilitados
            )

            SelectorFotografias(
                fotografiasSeleccionadas = uiState.fotografiasExperiencia,
                onAnadirClick = {
                    if ((ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA - uiState.fotografiasExperiencia.size) == 1) {
                        selectorSimpleFotosLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    } else {
                        selectorMultipleFotosLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                onEliminarFoto = viewModel::onEliminarFoto,
                maxFotos = ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA,
                enabled = camposHabilitados,
                modifier = Modifier
            )

            CampoFecha(
                fechaSeleccionada = uiState.fechaExperiencia,
                onFechaChange = { nuevaFecha -> viewModel.onFechaChanged(nuevaFecha) },
                enabled = camposHabilitados,
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(ubicacionBringIntoView)
            ) {
                OutlinedTextField(
                    value = uiState.ubicacionExperiencia,
                    onValueChange = viewModel::onUbicacionChanged,
                    label = { Text("Ubicación") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingIcon = {
                        if (camposHabilitados) {
                            when {
                                uiState.buscandoUbicacion -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                uiState.latitudExperiencia != null && uiState.longitudExperiencia != null -> {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Ubicación geolocalizada",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                uiState.ubicacionExperiencia.isNotEmpty() -> {
                                    IconButton(onClick = { viewModel.onUbicacionChanged("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Limpiar ubicación",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors,
                    enabled = camposHabilitados
                )

                if (camposHabilitados && uiState.sugerenciasUbicacion.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .heightIn(max = 200.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            uiState.sugerenciasUbicacion.forEachIndexed { index, sugerencia ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.onSugerenciaUbicacionSeleccionada(sugerencia)
                                            focusManager.clearFocus()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sugerencia.titulo,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (sugerencia.subtitulo.isNotBlank()) {
                                            Text(
                                                text = sugerencia.subtitulo,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (index < uiState.sugerenciasUbicacion.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column {
                Text(
                    text = "Valoración de la experiencia",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                SelectorCaritas(
                    valorSeleccionado = uiState.valoracionExperiencia,
                    onValoracionSelected = { nuevaValoracion ->
                        viewModel.onValoracionChanged(nuevaValoracion)
                    },
                    enabled = camposHabilitados
                )
            }

            OutlinedTextField(
                value = uiState.descripcionExperiencia,
                onValueChange = viewModel::onDescripcionChanged,
                label = { Text("¿Qué tal fue la experiencia?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                colors = textFieldColors,
                enabled = camposHabilitados
            )

            // Selector de grupos para compartir
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (esModoDetalle) "Compartido en los grupos" else "Compartir con los grupos",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (camposHabilitados && uiState.gruposSeleccionados.size < uiState.gruposDisponibles.size) {
                        TextButton(
                            onClick = viewModel::onRestaurarGrupos
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Restaurar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                when {
                    uiState.cargandoGrupos -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Cargando tus grupos...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    uiState.gruposSeleccionados.isEmpty() -> {
                        Text(
                            text = if (esModoDetalle) {
                                "Experiencia privada (solo visible para su creador)."
                            } else {
                                "No se compartirá con ningún grupo (solo visible para ti)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.gruposSeleccionados.forEach { grupo ->
                                val esPersonal = grupo.nombre.trim().equals("Personal", ignoreCase = true)
                                val puedeQuitar = camposHabilitados && !esPersonal

                                InputChip(
                                    selected = true,
                                    onClick = {
                                        if (puedeQuitar) {
                                            viewModel.onQuitarGrupo(grupo.id)
                                        }
                                    },
                                    enabled = true,
                                    label = {
                                        Text(
                                            text = grupo.nombre,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingIcon = if (puedeQuitar) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Quitar grupo ${grupo.nombre}",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = if (esPersonal) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        },
                                        selectedLabelColor = if (esPersonal) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        selectedTrailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.isSaving) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Guardando experiencia...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddExperienciaScreenPreview() {
    GastroArceaTheme {
        AddExperienciaScreen(
            onAddExperienciaSuccess = {
                println("Registro añadido")
            },
            onCancelExperiencia = {
                println("Registro cancelado")
            }
        )
    }
}