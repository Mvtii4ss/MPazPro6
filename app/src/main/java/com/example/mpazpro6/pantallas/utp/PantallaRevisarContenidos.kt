
package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRevisarContenidos(onVolver: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Revisar contenidos",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Revisión pedagógica de unidades")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Asignatura: Matemática")
                Text("Unidad: Operaciones matemáticas")
                Text("OA: Resolver problemas utilizando operaciones")
                Text("Contenido: Multiplicación y división")
                Text("Actividad: Resolución de ejercicios")
                Text("Estado: En revisión")
            }
        }

        Text(
            "Contenido de demostración con información ficticia."
        )

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel")
        }
    }
}
