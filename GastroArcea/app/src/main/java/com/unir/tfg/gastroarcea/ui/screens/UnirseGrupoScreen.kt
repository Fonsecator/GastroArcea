package com.unir.tfg.gastroarcea.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.ui.components.CabGenericoOpciones
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import com.unir.tfg.gastroarcea.ui.theme.NavyPrimaryLight
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.FeedViewModelFactory
import com.unir.tfg.gastroarcea.ui.viewmodel.UnirseGrupoUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.UnirseGrupoViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.UnirseGrupoViewModelFactory

@Composable
fun UnirseGrupoScreen(
    onVolver: () -> Unit,
    onUnirseSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnirseGrupoViewModel = viewModel(factory = UnirseGrupoViewModelFactory(LocalContext.current.applicationContext))
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.grupoUnido) {
        uiState.grupoUnido?.let { grupo ->
            Toast.makeText(
                context,
                "Te has unido al grupo \"${grupo.nombre}\"",
                Toast.LENGTH_LONG
            ).show()
            onUnirseSuccess()
        }
    }

    LaunchedEffect(uiState.mensajeError) {
        uiState.mensajeError?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.limpiarError()
        }
    }

    UnirseGrupoContent(
        uiState = uiState,
        onCodigoChange = viewModel::onCodigoChange,
        onConfirmar = viewModel::unirseAGrupo,
        onVolver = onVolver,
        modifier = modifier
    )
}

@Composable
fun UnirseGrupoContent(
    uiState: UnirseGrupoUiState,
    onCodigoChange: (String) -> Unit,
    onConfirmar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CabGenericoOpciones(
                titulo = "Unirse a un grupo",
                onNavegacionClick = onVolver,
                containerColor = NavyPrimaryLight
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Código de invitación",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Pide el código al creador del grupo para acceder a sus experiencias compartidas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = uiState.codigo,
                        onValueChange = onCodigoChange,
                        label = { Text("Código del grupo") },
                        placeholder = { Text("Ej. GA-84920A") },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        isError = uiState.errorCodigo != null,
                        supportingText = {
                            uiState.errorCodigo?.let { error ->
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onConfirmar()
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onConfirmar()
                },
                enabled = !uiState.cargando && uiState.codigo.isNotBlank(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.cargando) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.GroupAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unirse al grupo",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UnirseGrupoScreenPreview() {
    GastroArceaTheme {
        UnirseGrupoContent(
            uiState = UnirseGrupoUiState(codigo = "GA-84920A"),
            onCodigoChange = {},
            onConfirmar = {},
            onVolver = {}
        )
    }
}