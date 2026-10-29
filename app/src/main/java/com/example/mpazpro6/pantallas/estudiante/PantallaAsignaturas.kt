package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaAsignaturas(
    titulo: String = "Mis asignaturas",
    onSeleccionar: (String) -> Unit,
    onVolver: () -> Unit
) {
    val asignaturas = listOf(
        "Matemática",
        "Lenguaje y Comunicación",
        "Ciencias Naturales",
        "Historia, Geografía y Ciencias Sociales"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium
        )

        asignaturas.forEach { asignatura ->
            Button(
                onClick = { onSeleccionar(asignatura) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(asignatura)
            }
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}
