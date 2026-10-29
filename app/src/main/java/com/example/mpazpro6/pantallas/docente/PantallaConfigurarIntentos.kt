
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaConfigurarIntentos(onVolver: () -> Unit) {

    var asignatura by remember { mutableStateOf("Matemática") }
    var intentos by remember { mutableStateOf("2") }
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
            text = "Configurar intentos",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Selecciona la asignatura:")

        asignaturas.forEach { opcion ->
            Row {
                RadioButton(
                    selected = asignatura == opcion,
                    onClick = { asignatura = opcion }
                )
                Text(
                    text = opcion,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        OutlinedTextField(
            value = intentos,
            onValueChange = { valor ->
                if (valor.all { it.isDigit() }) {
                    intentos = valor
                }
            },
            label = { Text("Máximo de intentos") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val cantidad = intentos.toIntOrNull()

                mensaje = if (cantidad == null || cantidad < 1) {
                    "Ingresa una cantidad válida de intentos"
                } else {
                    "Para una futura actualización"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar configuración")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje)
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver al panel")
        }
    }
}
