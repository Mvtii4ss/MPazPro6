package com.example.mpazpro6.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun pantallaRegistro(
    onVolver: () -> Unit,
    onRegistrar: (String, String) -> Boolean,
    onRegistroExitoso: () -> Unit
){
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmar,
            onValueChange = { confirmar = it },
            label = { Text("Confirmar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    usuario.isBlank() || contrasena.isBlank() -> {
                        mensaje = "Completa todos los campos"
                    }

                    contrasena.length < 8 -> {
                        mensaje = "Mínimo 8 caracteres"
                    }

                    contrasena != confirmar -> {
                        mensaje = "Las contraseñas no coinciden"
                    }

                    else -> {
                        val registrado = onRegistrar(
                            usuario.trim(),
                            contrasena
                        )

                        if (registrado) {
                            onRegistroExitoso()
                        } else {
                            mensaje = "No se pudo registrar. Revisa si el usuario ya existe"
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrarse")
        }

        if (mensaje.isNotEmpty()) {
            Text(text = mensaje)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = onVolver) {
            Text("Volver al login")
        }

    }

}