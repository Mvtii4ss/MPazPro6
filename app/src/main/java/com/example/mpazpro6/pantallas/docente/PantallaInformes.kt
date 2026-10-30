
package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.componentes.MensajeInformativo
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

@Composable
fun PantallaInformes(onVolver: () -> Unit) {

    var mensaje by remember { mutableStateOf("") }

    val context = LocalContext.current

    val guardarInforme = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        if (uri != null) {
            try {
                val contenido = """
                MPAZ PRO 6.º
                INFORME PEDAGÓGICO - DEMOSTRACIÓN

                Estudiante: Estudiante Demo 01
                Curso: 6.º Básico
                Asignatura: Matemática
                Unidad: Operaciones matemáticas
                Objetivo de aprendizaje: MA06 OA 02

                Respuestas correctas: 2
                Respuestas incorrectas: 1
                Rendimiento: 67%

                Fortaleza: Multiplicación
                Contenido a reforzar: División
                Estado: Pendiente de validación

                NOTA: Este informe contiene datos ficticios.
                No representa resultados académicos reales.
            """.trimIndent()

                val archivo = context.contentResolver.openOutputStream(uri)
                    ?: error("No se pudo abrir el archivo")

                archivo.use { salida ->
                    salida.write(contenido.toByteArray(Charsets.UTF_8))
                }

                mensaje = "Informe descargado correctamente"

            } catch (e: Exception) {
                mensaje = "Error al guardar el informe"
            }
        }
    }


    val verdeFondo = Color(0xFFE5F5ED)
    val verdeTexto = Color(0xFF21643F)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Informes pedagógicos",
            style = MaterialTheme.typography.headlineMedium
        )

        // CABECERA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = verdeFondo
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Assessment,
                    contentDescription = null,
                    tint = verdeTexto,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "Seguimiento pedagógico",
                    style = MaterialTheme.typography.titleLarge,
                    color = verdeTexto
                )

                Text(
                    text = "Informe demostrativo con datos ficticios. No corresponde a resultados reales almacenados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = verdeTexto
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Datos del informe",
                    style = MaterialTheme.typography.titleMedium
                )

                HorizontalDivider()

                Text("Estudiante: Estudiante Demo 01")
                Text("Curso: 6.º Básico")
                Text("Asignatura: Matemática")
                Text("Unidad: Operaciones matemáticas")
                Text("Objetivo de aprendizaje: MA06 OA 02")
            }
        }

        // ESTADÍSTICAS
        Text(
            text = "Resumen de rendimiento",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaEstadistica(
                titulo = "Correctas",
                valor = "2",
                colorFondo = Color(0xFFE5F5ED),
                colorTexto = Color(0xFF21643F),
                modifier = Modifier.weight(1f)
            )

            TarjetaEstadistica(
                titulo = "Incorrectas",
                valor = "1",
                colorFondo = Color(0xFFFFE9E7),
                colorTexto = Color(0xFF9D3028),
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Rendimiento de ejemplo: 67%",
                    style = MaterialTheme.typography.titleMedium
                )

                LinearProgressIndicator(
                    progress = { 2f / 3f },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Dos respuestas correctas de tres preguntas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ANÁLISIS PEDAGÓGICO
        Text(
            text = "Observaciones pedagógicas",
            style = MaterialTheme.typography.titleLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Fortaleza: Multiplicación",
                    color = verdeTexto,
                    style = MaterialTheme.typography.bodyLarge
                )

                HorizontalDivider()

                Text(
                    text = "Contenido a reforzar: División",
                    style = MaterialTheme.typography.bodyLarge
                )

                HorizontalDivider()

                Text(
                    text = "Estado: Pendiente de validación",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // ACCIONES
        Button(
            onClick = {
                mensaje = "Para una futura actualización"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.FactCheck,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Validar informe")
        }


        OutlinedButton(
            onClick = {
                guardarInforme.launch("informe_pedagogico_mpaz.txt")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Descargar informe")
        }


        MensajeInformativo(mensaje)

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

@Composable
private fun TarjetaEstadistica(
    titulo: String,
    valor: String,
    colorFondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorFondo
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                color = colorTexto
            )

            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium,
                color = colorTexto
            )
        }
    }
}
