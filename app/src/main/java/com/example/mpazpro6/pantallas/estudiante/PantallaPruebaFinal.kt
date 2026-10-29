package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaPruebaFinal(
    asignatura: String,
    onVolver: () -> Unit
) {

    val preguntas = when (asignatura) {
        "Matemática" -> listOf(
            "¿Cuánto es 12 × 5?" to listOf("50", "60", "70", "65"),
            "¿Cuánto es 144 ÷ 12?" to listOf("10", "11", "12", "14"),
            "¿Cuál es el 50% de 80?" to listOf("20", "30", "40", "50")
        )

        "Lenguaje y Comunicación" -> listOf(
            "¿Qué es un sustantivo?" to listOf(
                "Una acción", "Una cualidad",
                "Una palabra que nombra", "Una conexión"
            ),
            "¿Cuál es un verbo?" to listOf(
                "Mesa", "Correr", "Azul", "Grande"
            ),
            "¿Qué signo cierra una pregunta?" to listOf(
                ".", "!", "?", ","
            )
        )

        "Ciencias Naturales" -> listOf(
            "¿Qué órgano bombea la sangre?" to listOf(
                "Pulmón", "Corazón", "Hígado", "Riñón"
            ),
            "¿Qué necesitan las plantas para la fotosíntesis?" to listOf(
                "Luz solar", "Plástico", "Arena", "Metal"
            ),
            "¿En qué estado está el hielo?" to listOf(
                "Líquido", "Gaseoso", "Sólido", "Plasma"
            )
        )

        else -> listOf(
            "¿Cuál es la capital de Chile?" to listOf(
                "Temuco", "Santiago", "Valparaíso", "Concepción"
            ),
            "¿Qué océano limita con Chile?" to listOf(
                "Atlántico", "Índico", "Pacífico", "Ártico"
            ),
            "¿Cuál es un poder del Estado?" to listOf(
                "Legislativo", "Comercial", "Deportivo", "Escolar"
            )
        )
    }

    val respuestas = remember(asignatura) {
        mutableStateListOf("", "", "")
    }

    var mensaje by remember(asignatura) {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Prueba final: $asignatura",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Responde las tres preguntas.")

        preguntas.forEachIndexed { indice, pregunta ->

            Text(
                "${indice + 1}. ${pregunta.first}",
                style = MaterialTheme.typography.titleMedium
            )

            pregunta.second.forEach { alternativa ->
                Row {
                    RadioButton(
                        selected = respuestas[indice] == alternativa,
                        onClick = {
                            respuestas[indice] = alternativa
                        }
                    )

                    Text(
                        text = alternativa,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            HorizontalDivider()
        }

        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            enabled = respuestas.all { it.isNotEmpty() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Finalizar prueba")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje)
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}
