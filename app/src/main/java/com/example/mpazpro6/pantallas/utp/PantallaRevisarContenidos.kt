package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.ContenidoApi
import com.example.mpazpro6.modelo.RevisionContenido
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaRevisarContenidos(onVolver: () -> Unit) {

    val repositorio = remember { MpazRepository() }
    val scope = rememberCoroutineScope()

    var contenidos by remember {
        mutableStateOf<List<ContenidoApi>>(emptyList())
    }

    var revision by remember {
        mutableStateOf<RevisionContenido?>(null)
    }

    var cargando by remember { mutableStateOf(true) }
    var revisando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    suspend fun cargarContenidos() {

        cargando = true

        try {
            contenidos = repositorio.obtenerContenidos()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mensaje = "Error al consultar los contenidos."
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Revisar contenidos",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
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
                    "Revisión pedagógica",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Consulta los contenidos y objetivos de aprendizaje registrados."
                )

                Text("Total de contenidos: ${contenidos.size}")
            }
        }

        if (cargando) {
            CircularProgressIndicator()
        } else if (contenidos.isEmpty()) {
            Text("No hay contenidos registrados.")
        }

        contenidos.forEach { contenido ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        contenido.titulo,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Asignatura: ${contenido.asignatura}")
                    Text("OA: ${contenido.objetivo}")

                    AssistChip(
                        onClick = {},
                        label = {
                            Text(contenido.estado)
                        }
                    )

                    Text(contenido.descripcion)

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !revisando,
                        onClick = {

                            revisando = true

                            scope.launch {

                                try {
                                    revision =
                                        repositorio.revisarContenido(
                                            contenido.id
                                        )

                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    mensaje =
                                        "No se pudo revisar el contenido."
                                } finally {
                                    revisando = false
                                }
                            }
                        }
                    ) {
                        Text("Revisar detalle")
                    }
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje)
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando && !revisando,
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
            onClick = onVolver
        ) {
            Text("Volver al panel")
        }
    }

    revision?.let { detalle ->

        val contenido = detalle.contenido

        AlertDialog(
            onDismissRequest = { revision = null },

            title = {
                Text(contenido.titulo)
            },

            text = {

                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text("Asignatura: ${contenido.asignatura}")
                    Text("OA: ${contenido.objetivo}")
                    Text(contenido.descripcion)

                    HorizontalDivider()

                    Text(contenido.pregunta)
                    Text("A) ${contenido.alternativaA}")
                    Text("B) ${contenido.alternativaB}")
                    Text("C) ${contenido.alternativaC}")
                    Text("D) ${contenido.alternativaD}")

                    Text(
                        "Respuesta correcta: ${detalle.respuestaCorrecta}"
                    )

                    Text("Intentos: ${contenido.maxIntentos}")
                    Text("Estado: ${contenido.estado}")
                }
            },

            confirmButton = {
                TextButton(
                    onClick = { revision = null }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}