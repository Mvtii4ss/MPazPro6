
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.validaciones.ValidacionIntentos
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import com.example.mpazpro6.componentes.MensajeInformativo
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.Color

@Composable
fun PantallaConfigurarIntentos(onVolver: () -> Unit) {

    var asignatura by remember { mutableStateOf("Matemática") }
    var intentos by remember { mutableStateOf("2") }
    var mensaje by remember { mutableStateOf("") }
    var errorIntentos by remember { mutableStateOf<String?>(null) }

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


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE5F5ED)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = Color(0xFF21643F),
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "Configuración de evaluaciones",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF21643F)
                )

                Text(
                    text = "Selecciona una asignatura y establece cuántas veces podrán intentar la evaluación los estudiantes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF21643F)
                )
            }
        }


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
                    errorIntentos = null
                    mensaje = ""
                }
            },
            label = { Text("Máximo de intentos") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = errorIntentos != null,
            supportingText = {
                errorIntentos?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )



        Button(
            onClick = {
                errorIntentos = ValidacionIntentos.validar(intentos)

                if (errorIntentos == null) {
                    mensaje = "Para una futura actualización"
                } else {
                    mensaje = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar configuración")
        }


        MensajeInformativo(mensaje)

        OutlinedButton(onClick = onVolver) {
            Text("Volver al panel")
        }
    }
}
