package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.ContenidoApi
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaConfigurarIntentos(onVolver: () -> Unit) {

    val repositorio = remember { MpazRepository() }
    val scope = rememberCoroutineScope()

    var contenidos by remember {
        mutableStateOf<List<ContenidoApi>>(emptyList())
    }

    var seleccionado by remember {
        mutableStateOf<ContenidoApi?>(null)
    }

    var intentos by remember { mutableStateOf("3") }
    var mensaje by remember { mutableStateOf("") }

    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var exito by remember { mutableStateOf(false) }

    suspend fun cargarContenidos() {

        cargando = true

        try {

            contenidos = repositorio.obtenerContenidos()

            seleccionado = contenidos.firstOrNull {
                it.id == seleccionado?.id
            }

            seleccionado?.let {
                intentos = it.maxIntentos.toString()
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            exito = false
            mensaje = "No se pudieron cargar los contenidos."

        } finally {

            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarContenidos()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Configurar intentos",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    "Configuración de actividades",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Establece la cantidad máxima de intentos permitidos para cada contenido."
                )
            }
        }

        if (cargando) {

            CircularProgressIndicator()

        } else if (contenidos.isEmpty()) {

            Text("No hay contenidos disponibles.")
        }

        contenidos.forEach { contenido ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (seleccionado?.id == contenido.id)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                )
            ) {

                Row(
                    modifier = Modifier.padding(12.dp)
                ) {

                    RadioButton(
                        selected =
                            seleccionado?.id == contenido.id,
                        enabled = !guardando && !cargando,
                        onClick = {

                            seleccionado = contenido

                            intentos =
                                contenido.maxIntentos.toString()

                            mensaje = ""
                        }
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            contenido.titulo,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(contenido.asignatura)

                        Text(
                            "Intentos actuales: ${contenido.maxIntentos}"
                        )

                        Text("Estado: ${contenido.estado}")
                    }
                }
            }
        }

        seleccionado?.let { contenido ->

            HorizontalDivider()

            Text(
                "Contenido seleccionado: ${contenido.titulo}"
            )

            OutlinedTextField(
                value = intentos,
                onValueChange = { valor ->

                    if (valor.all { it in '0'..'9' } &&
                        valor.length <= 2
                    ) {
                        intentos = valor
                    }
                },
                label = { Text("Máximo de intentos") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                enabled = !guardando
            )

            Text("Ingresa un número entre 1 y 20.")

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !guardando && !cargando,
                onClick = {

                    val cantidad = intentos.toIntOrNull()

                    exito = false

                    if (cantidad == null ||
                        cantidad !in 1..20
                    ) {

                        mensaje =
                            "Debes ingresar entre 1 y 20 intentos."

                    } else {

                        guardando = true
                        mensaje = ""

                        scope.launch {

                            try {

                                val actualizado =
                                    repositorio.configurarIntentos(
                                        contenido.id,
                                        cantidad
                                    )

                                contenidos = contenidos.map {

                                    if (it.id == actualizado.id)
                                        actualizado
                                    else
                                        it
                                }

                                seleccionado = actualizado

                                intentos =
                                    actualizado.maxIntentos.toString()

                                exito = true

                                mensaje =
                                    "Intentos configurados correctamente."

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                mensaje =
                                    "No se pudo guardar la configuración."

                            } finally {

                                guardando = false
                            }
                        }
                    }
                }
            ) {

                Text(
                    if (guardando)
                        "Guardando..."
                    else
                        "Guardar configuración"
                )
            }
        }

        if (mensaje.isNotBlank()) {

            Text(
                mensaje,
                color = if (exito)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando && !guardando,
            onClick = {

                scope.launch {
                    mensaje = ""
                    cargarContenidos()
                }
            }
        ) {
            Text("Actualizar contenidos")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !guardando,
            onClick = onVolver
        ) {
            Text("Volver al panel")
        }
    }
}