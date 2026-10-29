package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaAutorizarUnidades(onVolver: () -> Unit) {

    var asignatura by remember { mutableStateOf("Matemática") }
    var mensaje by remember { mutableStateOf("") }
    val unidad = when (asignatura) {
        "Matemática" -> "Operaciones matemáticas"
        "Lenguaje y Comunicación" -> "Comprensión lectora"
        "Ciencias Naturales" -> "La fotosíntesis"
        else -> "Organización política de Chile"
    }

    val codigoOA = when (asignatura) {
        "Matemática" -> "MA06 OA 02"
        "Lenguaje y Comunicación" -> "LE06 OA 06"
        "Ciencias Naturales" -> "CN06 OA 01"
        else -> "HI06 OA 15"
    }

    val asignaturas = listOf(
        "Matemática",
        "Lenguaje y Comunicación",
        "Ciencias Naturales",
        "Historia, Geografía y Ciencias Sociales"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Autorizar unidades",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Selecciona la asignatura:")

        asignaturas.forEach { opcion ->
            Row {
                RadioButton(
                    selected = asignatura == opcion,
                    onClick = {
                        asignatura = opcion
                        mensaje = ""
                    }
                )

                Text(
                    opcion,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }


        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Unidad pendiente de revisión",
                    style = MaterialTheme.typography.titleMedium
                )

                HorizontalDivider()

                Text("Asignatura: $asignatura")
                Text("Unidad: $unidad")
                Text("Objetivo de aprendizaje: $codigoOA")

                Text(
                    text = "Estado: En revisión",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }


        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Autorizar unidad")
        }


        if (mensaje.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mensaje,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }


        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel")
        }
    }
}
