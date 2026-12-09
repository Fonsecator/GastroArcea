package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuDefaults.textFieldColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.unir.tfg.gastroarcea.data.FiltroExperienciasDO
import com.unir.tfg.gastroarcea.data.GrupoDO
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltroExperienciasMenu(
    filtroActual: FiltroExperienciasDO,
    gruposDisponibles: List<GrupoDO>,
    onAplicarFiltro: (FiltroExperienciasDO) -> Unit,
    onBorrarFiltros: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var filtroLocal by remember(filtroActual) { mutableStateOf(filtroActual) }
    var menuGruposExpandido by remember { mutableStateOf(false) }

    val grupoSeleccionadoNombre = gruposDisponibles
        .find { it.id == filtroLocal.grupoId }
        ?.nombre ?: "Selecciona un grupo"

    val ocultarMenu: () -> Unit = {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                onDismiss()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtrar experiencias",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = ocultarMenu) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar filtros",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Buscar por nombre",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                OutlinedTextField(
                    value = filtroLocal.nombreRestaurante,
                    onValueChange = { filtroLocal = filtroLocal.copy(nombreRestaurante = it) },
                    placeholder = { Text("Ej: Burger King") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = if (filtroLocal.nombreRestaurante.isNotEmpty()) {
                        {
                            IconButton(onClick = {
                                filtroLocal = filtroLocal.copy(nombreRestaurante = "")
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Usuario",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                OutlinedTextField(
                    value = filtroLocal.usuarioCreador,
                    onValueChange = { filtroLocal = filtroLocal.copy(usuarioCreador = it) },
                    placeholder = { Text("Ej: Pepe") },
                    trailingIcon = if (filtroLocal.usuarioCreador.isNotEmpty()) {
                        {
                            IconButton(onClick = {
                                filtroLocal = filtroLocal.copy(usuarioCreador = "")
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Valoración",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SelectorCaritas(
                    valorSeleccionado = filtroLocal.valoracion,
                    onValoracionSelected = { pulsada ->
                        val nuevaValoracion = if (filtroLocal.valoracion == pulsada) null else pulsada
                        filtroLocal = filtroLocal.copy(valoracion = nuevaValoracion)
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Grupo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                ExposedDropdownMenuBox(
                    expanded = menuGruposExpandido,
                    onExpandedChange = { menuGruposExpandido = !menuGruposExpandido }
                ) {
                    OutlinedTextField(
                        value = grupoSeleccionadoNombre,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuGruposExpandido)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = menuGruposExpandido,
                        onDismissRequest = { menuGruposExpandido = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos los grupos") },
                            onClick = {
                                filtroLocal = filtroLocal.copy(grupoId = null)
                                menuGruposExpandido = false
                            }
                        )
                        gruposDisponibles.forEach { grupo ->
                            DropdownMenuItem(
                                text = { Text(grupo.nombre) },
                                onClick = {
                                    filtroLocal = filtroLocal.copy(grupoId = grupo.id)
                                    menuGruposExpandido = false
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Favoritos",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Switch(
                    checked = filtroLocal.soloFavoritas,
                    onCheckedChange = { filtroLocal = filtroLocal.copy(soloFavoritas = it) },
                )
                Text(
                    text = "Mostrar solo experiencias favoritas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        filtroLocal = FiltroExperienciasDO()
                        onBorrarFiltros()
                        ocultarMenu()
                    },
                    enabled = filtroLocal.filtroActivado || filtroActual.filtroActivado,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (filtroLocal.numFiltrosActivos > 0) {
                            "Borrar filtros (${filtroLocal.numFiltrosActivos})"
                        } else {
                            "Borrar filtros"
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        onAplicarFiltro(filtroLocal)
                        ocultarMenu()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Aplicar filtros",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}