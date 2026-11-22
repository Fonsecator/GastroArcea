package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.unir.tfg.gastroarcea.data.ValoracionExperiencias
import com.unir.tfg.gastroarcea.ui.theme.GastroCreamSurface
import com.unir.tfg.gastroarcea.ui.theme.GastroNavyBrand

@Composable
fun SelectorCaritas(
    valorSeleccionado: ValoracionExperiencias,
    onValoracionSelected: (ValoracionExperiencias) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CaritaItem(
            icon = ValoracionExperiencias.EXCELENTE.icono,
            label = ValoracionExperiencias.EXCELENTE.label,
            isSelected = valorSeleccionado == ValoracionExperiencias.EXCELENTE,
            enabled = enabled,
            onClick = { onValoracionSelected(ValoracionExperiencias.EXCELENTE) }
        )

        CaritaItem(
            icon = ValoracionExperiencias.BUENO.icono,
            label = ValoracionExperiencias.BUENO.label,
            isSelected = valorSeleccionado == ValoracionExperiencias.BUENO,
            enabled = enabled,
            onClick = { onValoracionSelected(ValoracionExperiencias.BUENO) }
        )

        CaritaItem(
            icon = ValoracionExperiencias.NORMAL.icono,
            label = ValoracionExperiencias.NORMAL.label,
            isSelected = valorSeleccionado == ValoracionExperiencias.NORMAL,
            enabled = enabled,
            onClick = { onValoracionSelected(ValoracionExperiencias.NORMAL) }
        )

        CaritaItem(
            icon = ValoracionExperiencias.MALO.icono,
            label = ValoracionExperiencias.MALO.label,
            isSelected = valorSeleccionado == ValoracionExperiencias.MALO,
            enabled = enabled,
            onClick = { onValoracionSelected(ValoracionExperiencias.MALO) }
        )

        CaritaItem(
            icon = ValoracionExperiencias.MUYMALO.icono,
            label = ValoracionExperiencias.MUYMALO.label,
            isSelected = valorSeleccionado == ValoracionExperiencias.MUYMALO,
            enabled = enabled,
            onClick = { onValoracionSelected(ValoracionExperiencias.MUYMALO) }
        )
    }
}

@Composable
private fun CaritaItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(targetValue = if (isSelected) 1.25f else 1.0f, label = "scale")
    val colorCarita by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            isSelected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        },
        label = "color"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colorCarita,
            modifier = Modifier
                .size(40.dp)
                .scale(scale)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CaritaValoracionFeed(
    valor: Int,
    modifier: Modifier = Modifier
) {
    val valoracion = remember(valor) { ValoracionExperiencias.fromValoracionInt(valor) }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = GastroNavyBrand,
        shadowElevation = 2.dp
    ) {
        val colorCarita = if (isSystemInDarkTheme()) {
            GastroCreamSurface
        } else {
            MaterialTheme.colorScheme.surface
        }
        Icon(
            imageVector = valoracion.icono,
            contentDescription = valoracion.label,
            tint = colorCarita,
            modifier = Modifier
                .padding(6.dp)
                .size(26.dp)
        )
    }
}