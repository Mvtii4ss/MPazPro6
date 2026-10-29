
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.validaciones.ValidacionContenido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAsignarContenidos(onVolver: () -> Unit) {

    var asignatura by remember { mutableStateOf("Matemática") }
    var menuExpandido by remember { mutableStateOf(false) }
    var objetivo by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var errorObjetivo by remember { mutableStateOf<String?>(null) }
    var errorTitulo by remember { mutableStateOf<String?>(null) }
    var errorDescripcion by remember { mutableStateOf<String?>(null) }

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
            onValueChange = {
                objetivo = it
                errorObjetivo = null
                mensaje = ""
            },
            label = { Text("Objetivo de aprendizaje (OA)") },
            isError = errorObjetivo != null,
            supportingText = {
                errorObjetivo?.let { Text(it) }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )



        OutlinedTextField(
            value = titulo,
            onValueChange = {
                titulo = it
                errorTitulo = null
                mensaje = ""
            },
            label = { Text("Título del contenido o actividad") },
            isError = errorTitulo != null,
            supportingText = {
                errorTitulo?.let { Text(it) }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )



        OutlinedTextField(
            value = descripcion,
            onValueChange = {
                descripcion = it
                errorDescripcion = null
                mensaje = ""
            },
            label = { Text("Descripción e instrucciones") },
            isError = errorDescripcion != null,
            supportingText = {
                errorDescripcion?.let { Text(it) }
            },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )



        Button(
            onClick = {
                mensaje = ""

                errorObjetivo =
                    ValidacionContenido.validarObjetivo(objetivo)

                errorTitulo =
                    ValidacionContenido.validarTitulo(titulo)

                errorDescripcion =
                    ValidacionContenido.validarDescripcion(descripcion)

                if (
                    errorObjetivo != null ||
                    errorTitulo != null ||
                    errorDescripcion != null
                ) {
                    return@Button
                }

                mensaje = "Para una futura actualización"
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
