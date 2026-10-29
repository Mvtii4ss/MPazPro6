package com.example.mpazpro6.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun PantallaLogin(
    onVolver: () -> Unit,
    onIrARegistro: () -> Unit,
    onIniciarSesion: (String, String) -> String?,
    onAccesoCorrecto: (String, String, Boolean) -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var recordarSesion by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Text(text = "Inicio de sesión")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = {usuario = it},
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = {contrasena = it},
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (mostrarContrasena){
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            }
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment =  Alignment.CenterVertically) {
            Checkbox(
                checked = mostrarContrasena,
                onCheckedChange = {mostrarContrasena = it}
            )

            Text("Mostrar Contraseña")
        }

        Spacer(modifier = Modifier.height(24.dp))


        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = recordarSesion,
                onCheckedChange = { recordarSesion = it }
            )

            Text("Mantener sesión iniciada")
        }

        Spacer(modifier = Modifier.height(16.dp))



        Button(
            onClick = {
                if (usuario.isBlank() || contrasena.isBlank()) {
                    mensajeError = "Completa todos los campos"
                } else {

                    val rol = onIniciarSesion(usuario, contrasena)

                    if (rol != null) {
                        mensajeError = ""
                        onAccesoCorrecto(usuario.trim(), rol, recordarSesion)
                    } else {
                        mensajeError = "Usuario o contraseña incorrectos"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Iniciar sesión")
        }

        if (mensajeError.isNotEmpty()) {
            Text(text = mensajeError)
        }


        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onIrARegistro,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear Cuenta")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onVolver) {
            Text("Volver")
        }

    }

}