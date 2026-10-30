package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.componentes.MensajeInformativo
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.ui.graphics.Color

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


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF1E9FF)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = Color(0xFF5E3298),
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "Autorización pedagógica",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF5E3298)
                )

                Text(
                    text = "Selecciona una asignatura y revisa la unidad antes de autorizar su publicación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5E3298)
                )
            }
        }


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


        MensajeInformativo(mensaje)


        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al panel")
        }
    }
}
