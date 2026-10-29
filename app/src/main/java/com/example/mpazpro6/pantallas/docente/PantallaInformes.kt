
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaInformes(onVolver: () -> Unit) {

    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Informes pedagógicos",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Informe de ejemplo (datos ficticios)")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Estudiante: Estudiante Demo 01")
                Text("Curso: 6.º Básico")
                Text("Asignatura: Matemática")
                Text("Unidad: Operaciones matemáticas")

                HorizontalDivider()

                Text("Objetivo de aprendizaje: Resolver problemas con operaciones")
                Text("Respuestas correctas: 2")
                Text("Respuestas incorrectas: 1")
                Text("Rendimiento: 67%")

                HorizontalDivider()

                Text("Fortaleza: Multiplicación")
                Text("Contenido a reforzar: División")
                Text("Estado: Pendiente de validación")
            }
        }

        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Validar informe")
        }

        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Descargar informe")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje)
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel")
        }
    }
}
