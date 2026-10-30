
package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.componentes.MensajeInformativo
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color

@Composable
fun PantallaActividades(
    asignatura: String,
    onVolver: () -> Unit
) {
    val vibracion = LocalHapticFeedback.current

    val codigoOA = when (asignatura) {
        "Matemática" -> "MA06 OA 02"
        "Lenguaje y Comunicación" -> "LE06 OA 06"
        "Ciencias Naturales" -> "CN06 OA 01"
        else -> "HI06 OA 15"
    }

    val pregunta: String
    val alternativas: List<String>

    when (asignatura) {
        "Matemática" -> {
            pregunta = "¿Cuánto es 8 × 7?"
            alternativas = listOf("54", "56", "64", "48")
        }

        "Lenguaje y Comunicación" -> {
            pregunta = "María salió con paraguas porque el cielo estaba oscuro. ¿Qué podemos inferir?"
            alternativas = listOf(
                "Hacía mucho calor",
                "Probablemente llovería",
                "María iba a nadar",
                "Era de noche"
            )
        }

        "Ciencias Naturales" -> {
            pregunta = "¿Qué necesitan las plantas para realizar la fotosíntesis?"
            alternativas = listOf(
                "Luz solar, agua y dióxido de carbono",
                "Solamente tierra",
                "Oxígeno y alimentos sólidos",
                "Solamente agua"
            )
        }

        else -> {
            pregunta = "¿Qué poder del Estado participa en la elaboración de las leyes?"
            alternativas = listOf(
                "Poder Judicial",
                "Poder Legislativo",
                "Poder Ejecutivo",
                "Ninguno"
            )
        }
    }


    val respuestaCorrecta = when (asignatura) {
        "Matemática" -> "56"
        "Lenguaje y Comunicación" -> "Probablemente llovería"
        "Ciencias Naturales" -> "Luz solar, agua y dióxido de carbono"
        else -> "Poder Legislativo"
    }



    var respuestaSeleccionada by remember(asignatura) {
        mutableStateOf("")
    }

    var respuestaEnviada by remember(asignatura) {
        mutableStateOf(false)
    }

    var mensaje by remember(asignatura) {
        mutableStateOf("")
    }

    fun seleccionarRespuesta(alternativa: String) {
        respuestaSeleccionada = alternativa
        mensaje = ""

        vibracion.performHapticFeedback(
            HapticFeedbackType.LongPress
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Actividades de $asignatura",
            style = MaterialTheme.typography.headlineMedium
        )

        // INFORMACIÓN DE LA ACTIVIDAD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Actividad de práctica",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Objetivo de aprendizaje: $codigoOA",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Selecciona la alternativa que consideres correcta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // PREGUNTA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pregunta",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = pregunta,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Text(
            text = "Alternativas",
            style = MaterialTheme.typography.titleMedium
        )

        // ALTERNATIVAS INTERACTIVAS
        alternativas.forEach { alternativa ->

            val seleccionada =
                respuestaSeleccionada == alternativa

            val colorAnimado by animateColorAsState(
                targetValue = if (seleccionada) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                animationSpec = tween(durationMillis = 250),
                label = "Color alternativa"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !respuestaEnviada) {
                        seleccionarRespuesta(alternativa)
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorAnimado
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(
                        selected = seleccionada,
                        enabled = !respuestaEnviada,
                        onClick = {
                            seleccionarRespuesta(alternativa)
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

        Button(
            onClick = {
                respuestaEnviada = true
            },
            enabled = respuestaSeleccionada.isNotEmpty() && !respuestaEnviada,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Enviar respuesta")
        }

        if (respuestaEnviada) {
            val esCorrecta = respuestaSeleccionada == respuestaCorrecta

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (esCorrecta) {
                        Color(0xFFE5F5ED)
                    } else {
                        Color(0xFFFFE9E7)
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (esCorrecta) {
                            "¡Respuesta correcta!"
                        } else {
                            "Respuesta incorrecta"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (!esCorrecta) {
                        Text("Respuesta correcta: $respuestaCorrecta")
                    }
                }
            }
        }

        MensajeInformativo(mensaje)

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
