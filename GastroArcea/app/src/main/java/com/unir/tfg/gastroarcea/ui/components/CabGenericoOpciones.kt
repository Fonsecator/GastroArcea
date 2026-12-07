package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unir.tfg.gastroarcea.ui.theme.NavyPrimaryLight

@Composable
fun CabGenericoOpciones(
    titulo: String,
    onNavegacionClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconoNavegacion: ImageVector = Icons.Filled.Close,
    contentDescriptionIcono: String = "Volver",
    containerColor: Color = NavyPrimaryLight,
    contentColor: Color = Color.White,
    habilitado: Boolean = true,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = containerColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onNavegacionClick,
                        enabled = habilitado
                    ) {
                        Icon(
                            imageVector = iconoNavegacion,
                            contentDescription = contentDescriptionIcono,
                            tint = contentColor
                        )
                    }
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontFamily = SansSerif,
                            fontSize = 18.sp
                        ),
                        color = contentColor,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    content = acciones
                )
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}