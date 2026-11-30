package com.example.mpazpro6.pantallas.docente

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.InformeApi
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaInformes(onVolver: () -> Unit) {

    val repositorio = remember { MpazRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var informes by remember {
        mutableStateOf<List<InformeApi>>(emptyList())
    }

    var archivoPendiente by remember {
        mutableStateOf<ByteArray?>(null)
    }

    var cargando by remember { mutableStateOf(true) }
    var procesando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var exito by remember { mutableStateOf(false) }

    val guardarInforme =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->

            val archivo = archivoPendiente

            if (uri != null && archivo != null) {

                scope.launch {

                    try {

                        withContext(Dispatchers.IO) {

                            val salida =
                                context.contentResolver
                                    .openOutputStream(uri)
                                    ?: error("No se pudo abrir el archivo")

                            salida.use {
                                it.write(archivo)
                            }
                        }

                        exito = true
                        mensaje = "Informe descargado correctamente."

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        exito = false
                        mensaje = "Error al guardar el informe."

                    } finally {

                        archivoPendiente = null
                        procesando = false
                    }
                }

            } else {

                archivoPendiente = null
                procesando = false
                mensaje = "Descarga cancelada."
            }
        }

    suspend fun cargarInformes() {

        cargando = true

        try {

            informes = repositorio.consultarInformes()
                .sortedByDescending { it.id }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            exito = false
            mensaje = "No se pudieron consultar los informes."

        } finally {

            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarInformes()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Informes pedagógicos",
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
                    "Rendimiento estudiantil",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Consulta los resultados registrados por los estudiantes."
                )

                Text("Informes disponibles: ${informes.size}")

                Text(
                    "Informes validados: ${
                        informes.count { it.estado == "VALIDADO" }
                    }"
                )
            }
        }

        if (cargando) {

            CircularProgressIndicator()

        } else if (informes.isEmpty()) {

            Text(
                "Todavía no hay resultados de estudiantes registrados."
            )
        }

        informes.forEach { informe ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        informe.estudiante,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Curso: 6.º Básico")
                    Text("Asignatura: ${informe.asignatura}")
                    Text("Contenido: ${informe.titulo}")
                    Text("OA: ${informe.objetivo}")

                    HorizontalDivider()

                    Text(
                        "Rendimiento: ${informe.rendimiento}%",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    LinearProgressIndicator(
                        progress = {
                            (informe.rendimiento / 100f)
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Respuestas correctas: ${informe.correctas}"
                    )

                    Text(
                        "Respuestas incorrectas: ${informe.incorrectas}"
                    )

                    Text("Intento: ${informe.intento}")

                    HorizontalDivider()

                    Text("Fortaleza: ${informe.fortaleza}")

                    Text(
                        "Contenido a reforzar: ${informe.reforzar}"
                    )

                    Text(
                        "Fecha: ${informe.fecha.replace("T", " ").take(19)}"
                    )

                    Text(
                        "Docente: ${informe.docente ?: "Sin validar"}"
                    )

                    Text(
                        text = "Estado: ${informe.estado}",
                        color = if (
                            informe.estado == "VALIDADO"
                        )
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.tertiary
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !procesando &&
                                informe.estado != "VALIDADO",
                        onClick = {

                            procesando = true
                            mensaje = ""
                            exito = false

                            scope.launch {

                                try {

                                    val validado =
                                        repositorio.validarInforme(
                                            informe.id
                                        )

                                    informes = informes.map {

                                        if (it.id == validado.id)
                                            validado
                                        else
                                            it
                                    }

                                    exito = true

                                    mensaje =
                                        "Informe validado correctamente."

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    mensaje =
                                        "No se pudo validar el informe."

                                } finally {

                                    procesando = false
                                }
                            }
                        }
                    ) {

                        Text(
                            if (informe.estado == "VALIDADO")
                                "Informe validado"
                            else
                                "Validar informe"
                        )
                    }

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !procesando,
                        onClick = {

                            procesando = true
                            mensaje = ""
                            exito = false

                            scope.launch {

                                try {

                                    archivoPendiente =
                                        repositorio.descargarInforme(
                                            informe.id
                                        )

                                    guardarInforme.launch(
                                        "informe-${informe.id}.txt"
                                    )

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    archivoPendiente = null

                                    mensaje =
                                        "No se pudo descargar el informe."

                                    procesando = false
                                }
                            }
                        }
                    ) {
                        Text("Descargar informe")
                    }
                }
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
            enabled = !cargando && !procesando,
            onClick = {

                scope.launch {
                    mensaje = ""
                    cargarInformes()
                }
            }
        ) {
            Text("Actualizar informes")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !procesando,
            onClick = onVolver
        ) {
            Text("Volver al panel")
        }
    }
}