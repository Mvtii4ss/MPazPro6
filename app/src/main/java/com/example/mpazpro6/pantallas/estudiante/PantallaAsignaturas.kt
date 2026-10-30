
package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun PantallaAsignaturas(
    titulo: String = "Mis asignaturas",
    onSeleccionar: (String) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Selecciona una asignatura para continuar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TarjetaAsignatura(
            nombre = "Matemática",
            descripcion = "Operaciones matemáticas y resolución de problemas",
            icono = Icons.Filled.Calculate,
            colorFondo = Color(0xFFE8F2FF),
            colorTexto = Color(0xFF174A91),
            onClick = {
                onSeleccionar("Matemática")
            }
        )

        TarjetaAsignatura(
            nombre = "Lenguaje y Comunicación",
            descripcion = "Comprensión lectora e inferencias",
            icono = Icons.Filled.MenuBook,
            colorFondo = Color(0xFFFFF1DD),
            colorTexto = Color(0xFF8A4B00),
            onClick = {
                onSeleccionar("Lenguaje y Comunicación")
            }
        )

        TarjetaAsignatura(
            nombre = "Ciencias Naturales",
            descripcion = "La fotosíntesis y el mundo de las plantas",
            icono = Icons.Filled.Eco,
            colorFondo = Color(0xFFE5F5ED),
            colorTexto = Color(0xFF21643F),
            onClick = {
                onSeleccionar("Ciencias Naturales")
            }
        )

        TarjetaAsignatura(
            nombre = "Historia, Geografía y Ciencias Sociales",
            descripcion = "Organización política y poderes del Estado",
            icono = Icons.Filled.AccountBalance,
            colorFondo = Color(0xFFF1E9FF),
            colorTexto = Color(0xFF5E3298),
            onClick = {
                onSeleccionar("Historia, Geografía y Ciencias Sociales")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Volver")
        }
    }
}

@Composable
private fun TarjetaAsignatura(
    nombre: String,
    descripcion: String,
    icono: ImageVector,
    colorFondo: Color,
    colorTexto: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorFondo
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colorTexto,
                modifier = Modifier.size(32.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorTexto
                )

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorTexto
                )
            }
        }
    }
}
