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
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaAutorizarUnidades(onVolver: () -> Unit) {

    val repositorio = remember { MpazRepository() }
    val scope = rememberCoroutineScope()

    var contenidos by remember {
        mutableStateOf<List<ContenidoApi>>(emptyList())
    }

    var cargando by remember { mutableStateOf(true) }
    var procesando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    suspend fun cargarContenidos() {
        cargando = true

        try {
            contenidos = repositorio.contenidosPendientes()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Autorizar contenidos",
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
                    "Jefatura UTP",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Revisa y autoriza los contenidos enviados por los docentes."
                )

                Text(
                    "Contenidos pendientes: ${contenidos.size}"
                )
            }
        }

        if (cargando) {
            CircularProgressIndicator()
        } else if (contenidos.isEmpty()) {
            Text("No hay contenidos pendientes de autorización.")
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
                    Text(contenido.descripcion)
                    Text("Pregunta: ${contenido.pregunta}")
                    Text("A) ${contenido.alternativaA}")
                    Text("B) ${contenido.alternativaB}")
                    Text("C) ${contenido.alternativaC}")
                    Text("D) ${contenido.alternativaD}")
                    Text("Intentos: ${contenido.maxIntentos}")
                    Text("Estado: ${contenido.estado}")

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !procesando,
                        onClick = {

                            procesando = true

                            scope.launch {
                                try {
                                    repositorio.autorizarContenido(
                                        contenido.id
                                    )

                                    mensaje =
                                        "Contenido autorizado correctamente."

                                    cargarContenidos()

                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    mensaje =
                                        "Error al autorizar el contenido."
                                } finally {
                                    procesando = false
                                }
                            }
                        }
                    ) {
                        Text("Autorizar contenido")
                    }
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje)
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando && !procesando,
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
}