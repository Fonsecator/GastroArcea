package com.unir.tfg.gastroarcea.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily.Companion.SansSerif
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unir.tfg.gastroarcea.ui.components.CabLoginGastroArcea
import com.unir.tfg.gastroarcea.ui.theme.GastroArceaTheme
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

    //Estados para los campos del formulario.
    //TODO: se puede meter en dataclass??
    //remember: se pierde en cambios del estado de la app.
    //rememberSaveable: se guardan en el bundle de android y se conserva.
    var email by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var contrasena2 by remember { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var grupo by rememberSaveable { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var contrasenaVisible2 by remember { mutableStateOf(false) }

    // Registro OK: notificamos para pasar a la siguiente pantalla.
    // Registro ERROR: reseteamos los valores de la contraseña.
    LaunchedEffect(uiState) {
        if (uiState is RegistroUiState.Success) {
            onRegistroSuccess()
        }
        if (uiState is RegistroUiState.Error) {
            contrasena = ""
            contrasena2 = ""
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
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
    )

    //Formulario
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

                CabLoginGastroArcea()

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Registrar Usuario",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Normal,
                        fontFamily = SansSerif,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de usuario") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Correo electrónico",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Icono de contraseña",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingIcon = {
                        val image =
                            if (contrasenaVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff
                        val description =
                            if (contrasenaVisible) "Ocultar contraseña" else "Mostrar contraseña"

                        IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                            Icon(
                                imageVector = image,
                                contentDescription = description,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = textFieldColors,
                    visualTransformation = if (contrasenaVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = contrasena2,
                    onValueChange = { contrasena2 = it },
                    label = { Text("Repita la contraseña") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Icono de contraseña",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingIcon = {
                        val image =
                            if (contrasenaVisible2) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff
                        val description =
                            if (contrasenaVisible2) "Ocultar contraseña" else "Mostrar contraseña"

                        IconButton(onClick = { contrasenaVisible2 = !contrasenaVisible2 }) {
                            Icon(
                                imageVector = image,
                                contentDescription = description,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = textFieldColors,
                    visualTransformation = if (contrasenaVisible2) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                //TODO: Se puede validar contra supabase?

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        //Esto ya se comprueba en el viewModel
                        if (email.isNotBlank() && contrasena.isNotBlank() &&
                            nombre.isNotBlank() && contrasena2.isNotBlank()
                        ) {
                            viewModel.onRegistrarClick(email, contrasena, contrasena2, nombre)
                        }
                    },
                    enabled = uiState !is RegistroUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar")
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onRegistroSuccess
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Normal
                                )
                            ) {
                                append("¿Ya tienes cuenta? ")
                            }
                            withStyle(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append("Inicia sesión aquí")
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                when (val state = uiState) {
                    is RegistroUiState.Idle -> {}
                    is RegistroUiState.Loading -> CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                    is RegistroUiState.Success -> Text(
                        text = "¡Conexión y Registro OK!",
                        color = MaterialTheme.colorScheme.primary
                    )
                    is RegistroUiState.Error -> {
                        Text(
                            text = "Error: ${state.message}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    GastroArceaTheme {
        RegistroScreen(onRegistroSuccess = {
            println("Login conseguido")
        })
    }
}