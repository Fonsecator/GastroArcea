package com.unir.tfg.gastroarcea.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.RegistroUiState
import com.unir.tfg.gastroarcea.ui.viewmodel.RegistroViewModel
import com.unir.tfg.gastroarcea.ui.viewmodel.RegistroViewModelFactory


@Composable
fun RegistroScreen(
    modifier: Modifier = Modifier,
    onRegistroSuccess: () -> Unit,
    viewModel: RegistroViewModel = viewModel(factory = RegistroViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsState()

    // Registro OK: notificamos para pasar a la siguiente pantalla
    LaunchedEffect(uiState) {
        if (uiState is RegistroUiState.Success) {
            onRegistroSuccess()
        }
    }

    //Estados para el email, contraseña y nombre. Tambien grupo.
    //TODO: se puede meter en dataclass??
    var email by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var contrasena2 by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var grupo by remember { mutableStateOf("") }


    //UI
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Registrar Usuario",
                    style = typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de usuario") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    //email= it: equivale a nuevoTexto (parametro) -> cuerpo de la lambda email = nuevoTexto
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contrasena2,
                    onValueChange = { contrasena2 = it },
                    label = { Text("Repita la contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                //TODO: Se puede validar contra supabase?

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (email.isNotBlank() && contrasena.isNotBlank() &&
                            nombre.isNotBlank() && contrasena2.isNotBlank()
                        ) {
                            viewModel.onRegistrarClick(email, contrasena, contrasena2, nombre)
                        }
                    },
                    enabled = uiState !is RegistroUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar")
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (val state = uiState) {
                    is RegistroUiState.Idle -> { /* Estado inicial */
                    }

                    is RegistroUiState.Loading -> CircularProgressIndicator()
                    is RegistroUiState.Success -> Text("¡Conexión y Registro OK!")
                    is RegistroUiState.Error -> {
                        Text("Error: ${state.message}")
                        contrasena = ""
                        contrasena2 = ""
                        viewModel.resetUiState()
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    RegistroScreen(onRegistroSuccess = {
        println("Login conseguido")
    })
}
