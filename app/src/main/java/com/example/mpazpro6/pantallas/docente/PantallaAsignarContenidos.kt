package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.NuevoContenido
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaAsignarContenidos(onVolver: () -> Unit) {

    val repositorio = remember { MpazRepository() }
    val scope = rememberCoroutineScope()

    val asignaturas = listOf(
        "Matemática",
        "Lenguaje y Comunicación",
        "Ciencias Naturales",
        "Historia, Geografía y Ciencias Sociales"
    )

    var asignatura by remember { mutableStateOf(asignaturas.first()) }
    var menuExpandido by remember { mutableStateOf(false) }

    var objetivo by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var pregunta by remember { mutableStateOf("") }

    var alternativaA by remember { mutableStateOf("") }
    var alternativaB by remember { mutableStateOf("") }
    var alternativaC by remember { mutableStateOf("") }
    var alternativaD by remember { mutableStateOf("") }

    var respuestaCorrecta by remember { mutableStateOf("A") }

    var mensaje by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var exito by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Crear contenido",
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
                    "Gestión de contenidos",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Crea material educativo y envíalo a UTP para su autorización."
                )
            }
        }

        Text("Asignatura")

        Box {

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { menuExpandido = true }
            ) {
                Text(asignatura)
            }

            DropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = {
                    menuExpandido = false
                }
            ) {

                asignaturas.forEach { opcion ->

                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            asignatura = opcion
                            menuExpandido = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = objetivo,
            onValueChange = { objetivo = it },
            label = { Text("Objetivo de aprendizaje") },
            placeholder = { Text("Ej: MA06 OA 02") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del contenido") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción y explicación") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        HorizontalDivider()

        Text(
            "Actividad de aprendizaje",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = pregunta,
            onValueChange = { pregunta = it },
            label = { Text("Pregunta") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        OutlinedTextField(
            value = alternativaA,
            onValueChange = { alternativaA = it },
            label = { Text("Alternativa A") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = alternativaB,
            onValueChange = { alternativaB = it },
            label = { Text("Alternativa B") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = alternativaC,
            onValueChange = { alternativaC = it },
            label = { Text("Alternativa C") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = alternativaD,
            onValueChange = { alternativaD = it },
            label = { Text("Alternativa D") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Selecciona la respuesta correcta")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            listOf("A", "B", "C", "D").forEach { letra ->

                Column {

                    RadioButton(
                        selected = respuestaCorrecta == letra,
                        onClick = {
                            respuestaCorrecta = letra
                        }
                    )

                    Text(
                        letra,
                        modifier = Modifier.padding(start = 18.dp)
                    )
                }
            }
        }

        if (mensaje.isNotBlank()) {

            Text(
                text = mensaje,
                color = if (exito)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !guardando,
            onClick = {

                exito = false

                val campos = listOf(
                    objetivo,
                    titulo,
                    descripcion,
                    pregunta,
                    alternativaA,
                    alternativaB,
                    alternativaC,
                    alternativaD
                )

                if (campos.any { it.isBlank() }) {

                    mensaje = "Debes completar todos los campos."

                } else if (
                    objetivo.length > 255 ||
                    titulo.length > 255 ||
                    descripcion.length > 5000 ||
                    pregunta.length > 1000 ||
                    listOf(
                        alternativaA,
                        alternativaB,
                        alternativaC,
                        alternativaD
                    ).any { it.length > 255 }
                ) {

                    mensaje = "Uno de los campos supera la longitud permitida."

                } else {

                    guardando = true
                    mensaje = ""

                    scope.launch {

                        try {

                            repositorio.crearContenido(
                                NuevoContenido(
                                    asignatura = asignatura,
                                    objetivo = objetivo.trim(),
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim(),
                                    pregunta = pregunta.trim(),
                                    alternativaA = alternativaA.trim(),
                                    alternativaB = alternativaB.trim(),
                                    alternativaC = alternativaC.trim(),
                                    alternativaD = alternativaD.trim(),
                                    respuestaCorrecta = respuestaCorrecta
                                )
                            )

                            exito = true

                            mensaje =
                                "Contenido creado y enviado a UTP correctamente."

                            objetivo = ""
                            titulo = ""
                            descripcion = ""
                            pregunta = ""
                            alternativaA = ""
                            alternativaB = ""
                            alternativaC = ""
                            alternativaD = ""
                            respuestaCorrecta = "A"

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            mensaje =
                                "No se pudo guardar el contenido. Comprueba la conexión."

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
                    "Crear contenido"
            )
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