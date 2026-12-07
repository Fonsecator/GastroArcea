package com.unir.tfg.gastroarcea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.unir.tfg.gastroarcea.ui.navigation.GArceaNav
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroArceaTheme {
                GArceaNav()
            }
        }
    }
}