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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.mpazpro6.validaciones.ValidacionLogin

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
    var errorUsuario by remember { mutableStateOf<String?>(null) }
    var errorClave by remember { mutableStateOf<String?>(null) }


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
            onValueChange = {
                usuario = it
                errorUsuario = null
            },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errorUsuario != null,
            supportingText = {
                errorUsuario?.let { mensaje ->
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Usuario"
                )
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = {
                contrasena = it
                errorClave = null
            },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (mostrarContrasena){
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            isError = errorClave != null,
            supportingText = {
                errorClave?.let { mensaje ->
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Contraseña"
                )
            },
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
                mensajeError = ""
                errorUsuario = ValidacionLogin.validarUsuario(usuario)
                errorClave = ValidacionLogin.validarClave(contrasena)

                if (errorUsuario != null || errorClave != null) {
                    return@Button
                }

                val rol = onIniciarSesion(usuario, contrasena)

                if (rol != null) {
                    mensajeError = ""
                    onAccesoCorrecto(usuario.trim(), rol, recordarSesion)
                } else {
                    mensajeError = "Usuario o contraseña incorrectos"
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