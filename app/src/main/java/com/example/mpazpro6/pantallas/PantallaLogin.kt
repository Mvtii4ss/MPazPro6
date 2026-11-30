package com.example.mpazpro6.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.validaciones.ValidacionLogin
import com.example.mpazpro6.viewmodel.mensajeDeError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PantallaLogin(
    onVolver: () -> Unit,
    onIrARegistro: () -> Unit,
    onIniciarSesion: suspend (String, String, Boolean) -> Unit
) {

    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var recordar by remember { mutableStateOf(false) }
    var mostrarContrasena by remember { mutableStateOf(false) }

    var mensajeError by remember { mutableStateOf("") }
    var errorUsuario by remember { mutableStateOf<String?>(null) }
    var errorClave by remember { mutableStateOf<String?>(null) }

    var cargando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onVolver,
                enabled = !cargando
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver"
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.School,
                    contentDescription = null,
                    modifier = Modifier.size(46.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "MPAZ PRO 6.º",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "¡Bienvenido de vuelta!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(30.dp))

        Text(
            "Iniciar sesión",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = {
                usuario = it
                errorUsuario = null
                mensajeError = ""
            },
            label = { Text("Usuario") },
            leadingIcon = {
                Icon(
                    Icons.Filled.AccountCircle,
                    contentDescription = null
                )
            },
            singleLine = true,
            enabled = !cargando,
            isError = errorUsuario != null,
            supportingText = errorUsuario?.let { error ->
                { Text(error) }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = {
                contrasena = it
                errorClave = null
                mensajeError = ""
            },
            label = { Text("Contraseña") },
            leadingIcon = {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        mostrarContrasena = !mostrarContrasena
                    }
                ) {
                    Icon(
                        if (mostrarContrasena)
                            Icons.Filled.VisibilityOff
                        else
                            Icons.Filled.Visibility,
                        contentDescription =
                            if (mostrarContrasena)
                                "Ocultar contraseña"
                            else
                                "Mostrar contraseña"
                    )
                }
            },
            visualTransformation =
                if (mostrarContrasena)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            enabled = !cargando,
            isError = errorClave != null,
            supportingText = errorClave?.let { error ->
                { Text(error) }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = recordar,
                onCheckedChange = { recordar = it },
                enabled = !cargando
            )

            Text(
                "Mantener sesión iniciada",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (mensajeError.isNotBlank()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    mensajeError,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {

                mensajeError = ""

                errorUsuario =
                    ValidacionLogin.validarUsuario(usuario)

                errorClave =
                    ValidacionLogin.validarClave(contrasena)

                if (errorUsuario != null || errorClave != null) {
                    return@Button
                }

                cargando = true

                scope.launch {
                    try {

                        onIniciarSesion(
                            usuario.trim(),
                            contrasena,
                            recordar
                        )

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        mensajeError = mensajeDeError(e)

                    } finally {

                        cargando = false
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {

            if (cargando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

                Spacer(Modifier.width(10.dp))
            }

            Text(
                if (cargando)
                    "Iniciando sesión..."
                else
                    "Iniciar sesión",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(Modifier.height(20.dp))

        Text(
            "¿Todavía no tienes cuenta?",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onIrARegistro,
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Crear cuenta")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Tu espacio de aprendizaje",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}