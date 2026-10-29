
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAsignarContenidos(onVolver: () -> Unit) {

    var asignatura by remember { mutableStateOf("Matemática") }
    var menuExpandido by remember { mutableStateOf(false) }
    var objetivo by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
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
            text = "Asignar contenidos y actividades",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Selecciona una asignatura:")

        ExposedDropdownMenuBox(
            expanded = menuExpandido,
            onExpandedChange = { menuExpandido = it }
        ) {
            OutlinedTextField(
                value = asignatura,
                onValueChange = {},
                readOnly = true,
                label = { Text("Asignatura") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = menuExpandido
                    )
                },
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = { menuExpandido = false }
            ) {
                asignaturas.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            asignatura = opcion
                            menuExpandido = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = objetivo,
            onValueChange = { objetivo = it },
            label = { Text("Objetivo de aprendizaje (OA)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del contenido o actividad") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción e instrucciones") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                mensaje = if (
                    objetivo.isBlank() ||
                    titulo.isBlank() ||
                    descripcion.isBlank()
                ) {
                    "Completa todos los campos"
                } else {
                    "Para una futura actualización"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar contenido")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje)
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver al panel")
        }
    }
}
