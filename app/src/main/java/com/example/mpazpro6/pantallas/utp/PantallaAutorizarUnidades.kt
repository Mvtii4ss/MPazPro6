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

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Asignatura: $asignatura")
                Text("Unidad: Pendiente de autorización")
                Text("Estado: En revisión")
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
