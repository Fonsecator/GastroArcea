package com.unir.tfg.gastroarcea.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unir.tfg.gastroarcea.R
import com.unir.tfg.gastroarcea.ui.theme.GastroCreamSurface
import com.unir.tfg.gastroarcea.ui.theme.GastroNavyBrand

@Composable
fun CabLoginGastroArcea(modifier: Modifier = Modifier) {

    val logoTextColor = if (isSystemInDarkTheme()) {
        GastroCreamSurface
    } else {
        GastroNavyBrand
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo GastroArcea",
            modifier = Modifier.size(160.dp)
        )

        Text(
            text = "GastroArcea",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = SansSerif ,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = 0.5.sp
            ),
            color = logoTextColor
        )

        Text(
            text = "Comparte tus experiencias gastronómicas",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant // Gris secundario
        )
    }
}