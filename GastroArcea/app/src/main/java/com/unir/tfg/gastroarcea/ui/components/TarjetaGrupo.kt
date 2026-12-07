package com.unir.tfg.gastroarcea.ui.components

import android.content.ClipData
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.MiembroGrupoDO
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
import kotlinx.coroutines.launch



/**
- Componente para el listado de grupos.
-   -Desplegable para ver/copiar el codigo de invitacion.
-   -Ver los miembros del grupo.
-  Ademas al creador:
-   -Editar el nombre del grupo.
-   -Eliminar el grupo.
-  A miembros:
-   -Abandonar el grupo.
 */
@Composable
fun TarjetaGrupo(
    grupo: GrupoDO,
    miembros: List<MiembroGrupoDO>,
    usuarioActualId: String,
    esCreador: Boolean,
    estaExpandido: Boolean,
    cargandoMiembros: Boolean,
    onToggleExpandir: () -> Unit,
    onGuardarNombre: (String) -> Unit,
    onEliminar: () -> Unit,
    onSalir: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editandoNombre by remember(grupo.id) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !editandoNombre, onClick = onToggleExpandir),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (estaExpandido) 1.5.dp else 1.dp,
            color = if (estaExpandido) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            CabeceraTarjetaGrupo(
                nombreActual = grupo.nombre,
                grupoId = grupo.id,
                esCreador = esCreador,
                estaExpandido = estaExpandido,
                editandoNombre = editandoNombre,
                onCambioModoEdicion = { editandoNombre = it },
                onGuardarNombre = onGuardarNombre
            )

            AnimatedVisibility(visible = estaExpandido) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    CajaCodigoInvitacionGrupo(
                        codigoInvitacion = grupo.codigoInvitacion
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SeccionMiembrosGrupo(
                        miembros = miembros,
                        usuarioActualId = usuarioActualId,
                        cargandoMiembros = cargandoMiembros
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    //Boton eliminar/abandonar
                    OutlinedButton(
                        onClick = if (esCreador) onEliminar else onSalir,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = if (esCreador) Icons.Default.DeleteOutline else Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (esCreador) "Eliminar grupo" else "Abandonar grupo",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/**
- Grupo Personal (no desplegable).
 */
@Composable
fun BannerGrupoPersonal(
    nombre: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Espacio personal en el que siembre encontraras tus experiencias",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "Privado",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
- Muestra la cabecera; nombre mas iconos de expandir o editar. Gestiona la edición inline.
 */
@Composable
private fun CabeceraTarjetaGrupo(
    nombreActual: String,
    grupoId: Long,
    esCreador: Boolean,
    estaExpandido: Boolean,
    editandoNombre: Boolean,
    onCambioModoEdicion: (Boolean) -> Unit,
    onGuardarNombre: (String) -> Unit
) {
    var stateNombre by remember(grupoId, nombreActual) { mutableStateOf(nombreActual) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (editandoNombre && esCreador) {
            //Edicion del nombre
            OutlinedTextField(
                value = stateNombre,
                onValueChange = { stateNombre = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = {
                    if (stateNombre.trim().isNotBlank() && stateNombre.trim() != nombreActual) {
                        onGuardarNombre(stateNombre.trim())
                    }
                    onCambioModoEdicion(false)
                },
                enabled = stateNombre.trim().isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Guardar nombre",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = {
                    stateNombre = nombreActual
                    onCambioModoEdicion(false)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancelar edición",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            //Muestra el nombre y el boton de edicion
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = nombreActual,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (esCreador) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            stateNombre = nombreActual
                            onCambioModoEdicion(true)
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar nombre del grupo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Icon(
                imageVector = if (estaExpandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (estaExpandido) "Contraer" else "Expandir",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
- Codigo de invitacion mas el boton para copiarlo.
 */
@Composable
private fun CajaCodigoInvitacionGrupo(
    codigoInvitacion: String
) {
    val portapapeles = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Código de invitación",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = codigoInvitacion,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        letterSpacing = 0.8.sp
                    ),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        coroutineScope.launch {
                            val datoCopy = ClipData.newPlainText(
                                "Código de grupo",
                                codigoInvitacion
                            )
                            portapapeles.setClipEntry(datoCopy.toClipEntry())
                            Toast.makeText(
                                context,
                                "Código copiado",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copiar código",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Copiar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
- Lista de miembros del grupo
 */
@Composable
private fun SeccionMiembrosGrupo(
    miembros: List<MiembroGrupoDO>,
    usuarioActualId: String,
    cargandoMiembros: Boolean
) {
    Text(
        text = if (cargandoMiembros) "Miembros" else "Miembros (${miembros.size})",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(8.dp))

    when {
        cargandoMiembros -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        miembros.isEmpty() -> {
            Text(
                text = "No se encontraron miembros",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        else -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                miembros.forEach { miembro ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        val nombreVisible = miembro.displayName
                        Text(
                            text = if (miembro.usuarioId == usuarioActualId) "$nombreVisible (Tú)" else nombreVisible,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        if (miembro.esCreador) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Creador",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBF8F1)
@Composable
private fun TarjetaGrupoPreview() {
    val usuarioActualId = "user-1"

    val grupoPropio = GrupoDO(
        id = 2L,
        nombre = "Ruta de Tapas Madrid",
        creator = usuarioActualId,
        codigoInvitacion = "GA-6FE1100D8"
    )

    val grupoAjeno = GrupoDO(
        id = 3L,
        nombre = "Familia",
        creator = "user-2",
        codigoInvitacion = "GA-84920A1B2"
    )

    val miembrosDemo = listOf(
        MiembroGrupoDO(
            usuarioId = usuarioActualId,
            displayName = "Carlos Arcea",
            esCreador = true
        ),
        MiembroGrupoDO(
            usuarioId = "user-2",
            displayName = "Pepito",
            esCreador = false
        ),
        MiembroGrupoDO(
            usuarioId = "user-3",
            displayName = "fonseca2@hotmail.com",
            esCreador = false
        )
    )

    GastroArceaTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Banner Grupo Personal
            BannerGrupoPersonal(nombre = "Personal")

            // 2. Grupo donde soy creador (desplegado)
            TarjetaGrupo(
                grupo = grupoPropio,
                miembros = miembrosDemo,
                usuarioActualId = usuarioActualId,
                esCreador = true,
                estaExpandido = true,
                cargandoMiembros = false,
                onToggleExpandir = {},
                onGuardarNombre = {},
                onEliminar = {},
                onSalir = {}
            )

            // 3. Grupo al que me uní (desplegado)
            TarjetaGrupo(
                grupo = grupoAjeno,
                miembros = miembrosDemo.map { it.copy(esCreador = it.usuarioId == "user-2") },
                usuarioActualId = usuarioActualId,
                esCreador = false,
                estaExpandido = true,
                cargandoMiembros = false,
                onToggleExpandir = {},
                onGuardarNombre = {},
                onEliminar = {},
                onSalir = {}
            )
        }
    }
}