package com.unir.tfg.gastroarcea.ui.screens

//ojo: por el ToolAppBar
//
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.domain.ExperienciaConfig
import com.unir.tfg.gastroarcea.ui.components.CampoFecha
import com.unir.tfg.gastroarcea.ui.components.SelectorCaritas
import com.unir.tfg.gastroarcea.ui.components.SelectorFotografias
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import com.unir.tfg.gastroarcea.ui.theme.GastroBlueContainer
import com.unir.tfg.gastroarcea.ui.theme.GastroCreamSurface
import com.unir.tfg.gastroarcea.ui.theme.GastroNavyBrand
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaUiEvent
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.AddExperienciaViewModelFactory


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExperienciaScreen(
    modifier: Modifier = Modifier,
    onAddExperienciaSuccess: () -> Unit,
    onCancelExperiencia: () -> Unit,
    viewModel: AddExperienciaViewModel = viewModel(
        factory = AddExperienciaViewModelFactory(
            LocalContext.current.applicationContext
        )
    )
) {
    //TODO: Por que Withlifecycle y no sin el??
    //Estados para los campos del formulario
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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

    /**Selector de fotografias.
    Para prevenir errores de usuario, solo se va a permitir seleccionar
    el numero de fotos restantes hasta  ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA.
    El componente necesita al menos 2. Por tanto, hay que usar un PickVisualMedia para una imagen
    y deshabilitar el boton si ya estan todas seleccionadas.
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

    Scaffold(
        modifier = modifier.fillMaxSize(),

        topBar = {
            Surface(
                color = GastroNavyBrand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp) // Altura reducida
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCancelExperiencia,
                        enabled = !uiState.isSaving
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Volver",
                            tint = GastroCreamSurface
                        )
                    }
                    Text(
                        "Nueva Experiencia",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontFamily = SansSerif,
                            fontSize = 18.sp // Tamaño de fuente más compacto
                        ),
                        color = GastroCreamSurface,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        },

        bottomBar = {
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
                    enabled = uiState.nombreExperiencia.isNotBlank() &&
                            uiState.fotografiasExperiencia.isNotEmpty() &&
                            !uiState.isSaving,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Publicar experiencia")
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
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.nombreExperiencia.isEmpty()) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            "Lugar de la experiencia",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = GastroNavyBrand,
                    fontSize = 15.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GastroBlueContainer,
                    unfocusedContainerColor = GastroBlueContainer,
                    focusedBorderColor = GastroNavyBrand,
                    unfocusedBorderColor = GastroNavyBrand.copy(alpha = 0.5f),
                    focusedLabelColor = GastroNavyBrand,
                    unfocusedLabelColor = GastroNavyBrand.copy(alpha = 0.75f),
                    cursorColor = GastroNavyBrand
                ),
                enabled = !uiState.isSaving
            )

            SelectorFotografias(
                uiState.fotografiasExperiencia,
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
                onEliminarFoto = { uri -> viewModel.onEliminarFoto(uri) },
                ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA,
                enabled = !uiState.isSaving && ((ExperienciaConfig.MAX_FOTOS_POR_EXPERIENCIA - uiState.fotografiasExperiencia.size) > 0),
                modifier = Modifier
            )

            CampoFecha(
                fechaSeleccionada = uiState.fechaExperiencia,
                onFechaChange = { nuevaFecha -> viewModel.onFechaChanged(nuevaFecha) },
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.ubicacionExperiencia,
                onValueChange = viewModel::onUbicacionChanged,
                label = { Text("Ubicación") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isSaving
            )

            Column {
                Text(
                    text = "Valoración de la experiencia",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                SelectorCaritas(
                    valorSeleccionado = uiState.valoracionExperiencia,
                    onValoracionSelected = { nuevaValoracion ->
                        viewModel.onValoracionChanged(nuevaValoracion)
                    },
                    enabled = !uiState.isSaving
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
                enabled = !uiState.isSaving
            )

        }

    }

    //Cargando...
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
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Guardando experiencia...",
                        style = MaterialTheme.typography.bodyMedium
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

