package com.unir.tfg.gastroarcea.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.ui.graphics.vector.ImageVector

//Valores de las valoraciones de las experiencias
enum class ValoracionExperiencias (val valor: Int, val label: String, val icono: ImageVector){
    MUYMALO(1, "Muy mala", Icons.Default.SentimentVeryDissatisfied),
    MALO(2, "Mala", Icons.Default.SentimentDissatisfied),
    NORMAL(3, "Normal",Icons.Default.SentimentNeutral),
    BUENO(4, "Bueno", Icons.Default.SentimentSatisfied),
    EXCELENTE (5, "Excelente", Icons.Default.SentimentVerySatisfied);

    companion object {
        fun fromValoracionInt(valor: Int): ValoracionExperiencias {
            return entries.find { it.valor == valor } ?: NORMAL
        }
    }
}
