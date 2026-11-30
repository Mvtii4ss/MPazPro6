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
import androidx.compose.material.icons.filled.PersonAdd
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
import com.example.mpazpro6.validaciones.ValidacionRegistro
import com.example.mpazpro6.viewmodel.mensajeDeError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun pantallaRegistro(
    onVolver: () -> Unit,
    onRegistrar: suspend (String, String) -> Unit,
    onRegistroExitoso: () -> Unit
) {

    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }

    var mostrarClave by remember { mutableStateOf(false) }
    var mostrarConfirmar by remember { mutableStateOf(false) }

    var errorUsuario by remember { mutableStateOf<String?>(null) }
    var errorClave by remember { mutableStateOf<String?>(null) }
    var errorConfirmar by remember { mutableStateOf<String?>(null) }

    var mensaje by remember { mutableStateOf("") }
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

        Spacer(Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Comienza tu aventura de aprendizaje",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    Icons.Filled.School,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )

                Column {

                    Text(
                        "Cuenta de estudiante",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "Accede a contenidos, actividades y pruebas.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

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

        CampoClaveRegistro(
            valor = contrasena,
            etiqueta = "Contraseña",
            visible = mostrarClave,
            cambiarVisibilidad = {
                mostrarClave = !mostrarClave
            },
            error = errorClave,
            habilitado = !cargando,
            cambiar = {
                contrasena = it
                errorClave = null
                errorConfirmar = null
                mensaje = ""
            }
        )

        Spacer(Modifier.height(12.dp))

        CampoClaveRegistro(
            valor = confirmar,
            etiqueta = "Confirmar contraseña",
            visible = mostrarConfirmar,
            cambiarVisibilidad = {
                mostrarConfirmar = !mostrarConfirmar
            },
            error = errorConfirmar,
            habilitado = !cargando,
            cambiar = {
                confirmar = it
                errorConfirmar = null
                mensaje = ""
            }
        )

        if (mensaje.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    mensaje,
                    modifier = Modifier.padding(14.dp),
                    color =
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {

                mensaje = ""

                errorUsuario =
                    ValidacionRegistro.validarUsuario(usuario)

                errorClave =
                    ValidacionRegistro.validarClave(contrasena)

                errorConfirmar =
                    ValidacionRegistro.validarConfirmacion(
                        contrasena,
                        confirmar
                    )

                if (
                    errorUsuario != null ||
                    errorClave != null ||
                    errorConfirmar != null
                ) {
                    return@Button
                }

                cargando = true

                scope.launch {

                    try {

                        onRegistrar(
                            usuario.trim(),
                            contrasena
                        )

                        onRegistroExitoso()

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        mensaje = mensajeDeError(e)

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
                    "Creando cuenta..."
                else
                    "Crear mi cuenta",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(Modifier.height(22.dp))

        HorizontalDivider()

        Spacer(Modifier.height(16.dp))

        Text(
            "¿Ya tienes una cuenta?",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(
            onClick = onVolver,
            enabled = !cargando
        ) {
            Text("Iniciar sesión")
        }
    }
}

@Composable
private fun CampoClaveRegistro(
    valor: String,
    etiqueta: String,
    visible: Boolean,
    cambiarVisibilidad: () -> Unit,
    error: String?,
    habilitado: Boolean,
    cambiar: (String) -> Unit
) {

    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        label = { Text(etiqueta) },
        leadingIcon = {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null
            )
        },
        trailingIcon = {

            IconButton(
                onClick = cambiarVisibilidad
            ) {
                Icon(
                    if (visible)
                        Icons.Filled.VisibilityOff
                    else
                        Icons.Filled.Visibility,
                    contentDescription =
                        if (visible)
                            "Ocultar contraseña"
                        else
                            "Mostrar contraseña"
                )
            }
        },
        visualTransformation =
            if (visible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = error?.let { mensaje ->
            { Text(mensaje) }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )
}