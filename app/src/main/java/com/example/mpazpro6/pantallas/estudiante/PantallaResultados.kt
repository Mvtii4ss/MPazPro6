package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaResultados(
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Mis resultados",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Aquí podrás consultar tus resultados por asignatura.")

        Text("Respuestas correctas: Pendiente")
        Text("Respuestas incorrectas: Pendiente")
        Text("Estado de la evaluación: Pendiente")

        Text("Para una futura actualización")

        OutlinedButton(onClick = onVolver) {
            Text("Volver al menú")
        }
    }
}
