
package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PantallaPruebaFinal(
    asignatura: String,
    onVolver: () -> Unit
) {
    val codigoOA = when (asignatura) {
        "Matemática" -> "MA06 OA 02"
        "Lenguaje y Comunicación" -> "LE06 OA 06"
        "Ciencias Naturales" -> "CN06 OA 01"
        else -> "HI06 OA 15"
    }

    // PREGUNTAS DE CADA ASIGNATURA
    val preguntas = when (asignatura) {

        "Matemática" -> listOf(
            "¿Cuánto es 12 × 5?" to listOf(
                "50", "60", "70", "65"
            ),
            "¿Cuánto es 144 ÷ 12?" to listOf(
                "10", "11", "12", "14"
            ),
            "Si repartimos 48 lápices entre 6 estudiantes, ¿cuántos recibe cada uno?" to listOf(
                "6", "7", "8", "9"
            )
        )

        "Lenguaje y Comunicación" -> listOf(
            "Pedro salió con paraguas porque el cielo estaba oscuro. ¿Qué podemos inferir?" to listOf(
                "Hacía calor",
                "Probablemente llovería",
                "Pedro iba a nadar",
                "Era de noche"
            ),
            "Ana estudió durante toda la tarde y obtuvo una buena nota. ¿Qué podemos concluir?" to listOf(
                "No estudió",
                "Su esfuerzo ayudó a su resultado",
                "Olvidó la prueba",
                "Estaba enferma"
            ),
            "¿Qué significa inferir información de un texto?" to listOf(
                "Copiar palabras",
                "Leer solamente el título",
                "Deducir información utilizando pistas",
                "Contar las páginas"
            )
        )

        "Ciencias Naturales" -> listOf(
            "¿Qué energía utilizan las plantas para realizar la fotosíntesis?" to listOf(
                "Energía eléctrica",
                "Energía de la luz solar",
                "Energía del viento",
                "Energía del sonido"
            ),
            "¿Qué gas absorben las plantas durante la fotosíntesis?" to listOf(
                "Oxígeno",
                "Nitrógeno",
                "Dióxido de carbono",
                "Helio"
            ),
            "¿Qué gas liberan las plantas durante la fotosíntesis?" to listOf(
                "Dióxido de carbono",
                "Nitrógeno",
                "Oxígeno",
                "Hidrógeno"
            )
        )

        else -> listOf(
            "¿Qué poder del Estado participa en la elaboración de las leyes?" to listOf(
                "Judicial", "Legislativo", "Ejecutivo", "Municipal"
            ),
            "¿Cuál es una función del Poder Judicial?" to listOf(
                "Administrar justicia",
                "Organizar campeonatos",
                "Imprimir libros",
                "Dirigir empresas"
            ),
            "¿Qué poder del Estado encabeza el Presidente de la República?" to listOf(
                "Legislativo", "Judicial", "Ejecutivo", "Electoral"
            )
        )
    }

    // RESPUESTAS CORRECTAS EN EL MISMO ORDEN DE LAS PREGUNTAS
    val respuestasCorrectas = when (asignatura) {
        "Matemática" -> listOf(
            "60",
            "12",
            "8"
        )

        "Lenguaje y Comunicación" -> listOf(
            "Probablemente llovería",
            "Su esfuerzo ayudó a su resultado",
            "Deducir información utilizando pistas"
        )

        "Ciencias Naturales" -> listOf(
            "Energía de la luz solar",
            "Dióxido de carbono",
            "Oxígeno"
        )

        else -> listOf(
            "Legislativo",
            "Administrar justicia",
            "Ejecutivo"
        )
    }

    val respuestas = remember(asignatura) {
        mutableStateListOf("", "", "")
    }

    var pruebaFinalizada by remember(asignatura) {
        mutableStateOf(false)
    }

    val respondidas = respuestas.count { it.isNotEmpty() }

    val cantidadCorrectas = respuestas.indices.count { indice ->
        respuestas[indice] == respuestasCorrectas[indice]
    }

    val cantidadIncorrectas = preguntas.size - cantidadCorrectas

    val porcentaje = cantidadCorrectas * 100 / preguntas.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Prueba final: $asignatura",
            style = MaterialTheme.typography.headlineMedium
        )

        // INFORMACIÓN GENERAL
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Evaluación de la unidad",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Objetivo de aprendizaje: $codigoOA",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "$respondidas de ${preguntas.size} preguntas respondidas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                LinearProgressIndicator(
                    progress = {
                        respondidas.toFloat() / preguntas.size
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // PREGUNTAS
        preguntas.forEachIndexed { indice, pregunta ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pregunta ${indice + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = pregunta.first,
                        style = MaterialTheme.typography.titleMedium
                    )

                    pregunta.second.forEach { alternativa ->

                        val seleccionada =
                            respuestas[indice] == alternativa

                        val esCorrecta =
                            alternativa == respuestasCorrectas[indice]

                        val colorObjetivo = when {
                            pruebaFinalizada && esCorrecta ->
                                Color(0xFFE5F5ED)

                            pruebaFinalizada && seleccionada && !esCorrecta ->
                                Color(0xFFFFE9E7)

                            seleccionada ->
                                MaterialTheme.colorScheme.secondaryContainer

                            else ->
                                MaterialTheme.colorScheme.surfaceVariant
                        }

                        val colorAnimado by animateColorAsState(
                            targetValue = colorObjetivo,
                            animationSpec = tween(durationMillis = 250),
                            label = "Color respuesta"
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !pruebaFinalizada) {
                                    respuestas[indice] = alternativa
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorAnimado
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(
                                    selected = seleccionada,
                                    enabled = !pruebaFinalizada,
                                    onClick = {
                                        respuestas[indice] = alternativa
                                    }
                                )

                                Text(
                                    text = alternativa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // RETROALIMENTACIÓN DE CADA PREGUNTA
                    if (pruebaFinalizada) {
                        HorizontalDivider()

                        val acertada =
                            respuestas[indice] == respuestasCorrectas[indice]

                        Text(
                            text = if (acertada) {
                                "✓ Respuesta correcta"
                            } else {
                                "✗ Respuesta incorrecta"
                            },
                            color = if (acertada) {
                                Color(0xFF21643F)
                            } else {
                                Color(0xFF9D3028)
                            },
                            style = MaterialTheme.typography.titleSmall
                        )

                        if (!acertada) {
                            Text(
                                text = "Respuesta correcta: ${respuestasCorrectas[indice]}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        // FINALIZAR PRUEBA
        if (!pruebaFinalizada) {
            Button(
                onClick = {
                    pruebaFinalizada = true
                },
                enabled = respuestas.all { it.isNotEmpty() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Finalizar prueba")
            }
        }

        // RESULTADO FINAL
        if (pruebaFinalizada) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Resultado de la evaluación",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "$cantidadCorrectas de ${preguntas.size} correctas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Rendimiento: $porcentaje%",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    HorizontalDivider()

                    Text(
                        text = "Respuestas correctas: $cantidadCorrectas",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Respuestas incorrectas: $cantidadIncorrectas",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Revisa las preguntas anteriores para conocer tus respuestas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    respuestas.indices.forEach { indice ->
                        respuestas[indice] = ""
                    }
                    pruebaFinalizada = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Repetir prueba")
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Volver")
        }
    }
}
