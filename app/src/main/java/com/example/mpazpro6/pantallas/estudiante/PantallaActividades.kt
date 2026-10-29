package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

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


    var respuestaSeleccionada by remember {
        mutableStateOf("")
    }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Actividades de $asignatura",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Actividad de práctica")

        Text(
            text = "Objetivo de aprendizaje: $codigoOA",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )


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


        Text(pregunta)


        alternativas.forEach { alternativa ->

            Row {
                RadioButton(
                    selected = respuestaSeleccionada == alternativa,
                    onClick = {
                        respuestaSeleccionada = alternativa

                        vibracion.performHapticFeedback(
                            HapticFeedbackType.LongPress
                        )
                    }
                )

                Text(alternativa)
            }
        }

        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            enabled = respuestaSeleccionada.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar respuesta")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje)
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}
