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
