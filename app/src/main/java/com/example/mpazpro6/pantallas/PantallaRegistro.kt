
package com.example.mpazpro6.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.validaciones.ValidacionRegistro

@Composable
fun pantallaRegistro(
    onVolver: () -> Unit,
    onRegistrar: (String, String) -> Boolean,
    onRegistroExitoso: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    // Errores individuales de cada campo
    var errorUsuario by remember { mutableStateOf<String?>(null) }
    var errorClave by remember { mutableStateOf<String?>(null) }
    var errorConfirmar by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // CAMPO USUARIO
        OutlinedTextField(
            value = usuario,
            onValueChange = {
                usuario = it
                errorUsuario = null
                mensaje = ""
            },
            label = { Text("Usuario") },
            leadingIcon = {
                Icon(
                    Icons.Filled.AccountCircle,
                    contentDescription = "Usuario"
                )
            },
            isError = errorUsuario != null,
            supportingText = {
                errorUsuario?.let {
                    Text(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CAMPO CONTRASEÑA
        OutlinedTextField(
            value = contrasena,
            onValueChange = {
                contrasena = it
                errorClave = null
                errorConfirmar = null
                mensaje = ""
            },
            label = { Text("Contraseña") },
            leadingIcon = {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "Contraseña"
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            isError = errorClave != null,
            supportingText = {
                errorClave?.let {
                    Text(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CAMPO CONFIRMAR CONTRASEÑA
        OutlinedTextField(
            value = confirmar,
            onValueChange = {
                confirmar = it
                errorConfirmar = null
                mensaje = ""
            },
            label = { Text("Confirmar contraseña") },
            leadingIcon = {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "Confirmar contraseña"
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            isError = errorConfirmar != null,
            supportingText = {
                errorConfirmar?.let {
                    Text(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                mensaje = ""

                // Validaciones desde clase independiente
                errorUsuario =
                    ValidacionRegistro.validarUsuario(usuario)

                errorClave =
                    ValidacionRegistro.validarClave(contrasena)

                errorConfirmar =
                    ValidacionRegistro.validarConfirmacion(
                        contrasena,
                        confirmar
                    )

                // No registrar si existe algún error
                if (
                    errorUsuario != null ||
                    errorClave != null ||
                    errorConfirmar != null
                ) {
                    return@Button
                }

                // Registro real mediante SQLite
                val registrado = onRegistrar(
                    usuario.trim(),
                    contrasena
                )

                if (registrado) {
                    onRegistroExitoso()
                } else {
                    errorUsuario = "Este usuario ya esta registrado"
                    mensaje = "No se pudo completar el registro"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrarse")
        }

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onVolver
        ) {
            Text("Volver al login")
        }
    }
}
