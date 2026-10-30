
package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRevisarContenidos(onVolver: () -> Unit) {

    val moradoFondo = Color(0xFFF1E9FF)
    val moradoTexto = Color(0xFF5E3298)

    // Datos demostrativos de las unidades
    val unidades = listOf(
        Triple("Matemática", "Operaciones matemáticas", "MA06 OA 02"),
        Triple("Lenguaje y Comunicación", "Comprensión lectora", "LE06 OA 06"),
        Triple("Ciencias Naturales", "La fotosíntesis", "CN06 OA 01"),
        Triple(
            "Historia, Geografía y Ciencias Sociales",
            "Organización política de Chile",
            "HI06 OA 15"
        )
    )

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

        // CABECERA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = moradoFondo
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FactCheck,
                    contentDescription = null,
                    tint = moradoTexto,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "Revisión pedagógica",
                    style = MaterialTheme.typography.titleLarge,
                    color = moradoTexto
                )

                Text(
                    text = "Consulta las unidades y sus objetivos de aprendizaje antes de su autorización.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = moradoTexto
                )
            }
        }

        Text(
            text = "Unidades disponibles",
            style = MaterialTheme.typography.titleLarge
        )

        // TARJETAS DE UNIDADES
        unidades.forEach { (asignatura, unidad, codigoOA) ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = asignatura,
                        style = MaterialTheme.typography.titleMedium,
                        color = moradoTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Unidad: $unidad",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Objetivo de aprendizaje: $codigoOA",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Estado: En revisión",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            text = "Contenido de demostración con información ficticia.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Volver al panel")
        }
    }
}
