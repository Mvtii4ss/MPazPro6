package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaActividades(
    asignatura: String,
    onVolver: () -> Unit
) {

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


        val pregunta: String
        val alternativas: List<String>

        when (asignatura) {
            "Matemática" -> {
                pregunta = "¿Cuánto es 8 × 7?"
                alternativas = listOf("54", "56", "64", "48")
            }

            "Lenguaje y Comunicación" -> {
                pregunta = "¿Cuál de estas palabras es un adjetivo?"
                alternativas = listOf("Correr", "Hermoso", "Mesa", "Saltar")
            }

            "Ciencias Naturales" -> {
                pregunta = "¿Qué órgano bombea la sangre?"
                alternativas = listOf("Pulmón", "Cerebro", "Corazón", "Estómago")
            }

            else -> {
                pregunta = "¿Cuál es la capital de Chile?"
                alternativas = listOf("Valparaíso", "Concepción", "Santiago", "Temuco")
            }
        }

        Text(pregunta)


        alternativas.forEach { alternativa ->

            Row {
                RadioButton(
                    selected = respuestaSeleccionada == alternativa,
                    onClick = {
                        respuestaSeleccionada = alternativa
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
