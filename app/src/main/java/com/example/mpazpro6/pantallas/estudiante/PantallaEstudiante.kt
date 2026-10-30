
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun PantallaEstudiante(
    onAsignaturas: () -> Unit,
    onActividades: () -> Unit,
    onPrueba: () -> Unit,
    onResultados: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // CABECERA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "MPAZ PRO 6.º",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "¡Bienvenido, estudiante!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Explora tus asignaturas, practica y pon a prueba tus conocimientos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            text = "¿Qué quieres hacer hoy?",
            style = MaterialTheme.typography.titleLarge
        )

        // PRIMERA FILA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaEstudiante(
                titulo = "Mis asignaturas",
                descripcion = "Explora contenidos",
                icono = Icons.Filled.MenuBook,
                onClick = onAsignaturas,
                modifier = Modifier.weight(1f)
            )

            TarjetaEstudiante(
                titulo = "Mis actividades",
                descripcion = "Practica lo aprendido",
                icono = Icons.Filled.Edit,
                onClick = onActividades,
                modifier = Modifier.weight(1f)
            )
        }

        // SEGUNDA FILA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaEstudiante(
                titulo = "Prueba final",
                descripcion = "Evalúa tus conocimientos",
                icono = Icons.Filled.Assignment,
                onClick = onPrueba,
                modifier = Modifier.weight(1f)
            )

            TarjetaEstudiante(
                titulo = "Mis resultados",
                descripcion = "Consulta tus avances",
                icono = Icons.Filled.BarChart,
                onClick = onResultados,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider()

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Logout,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Cerrar sesión")
        }
    }
}

@Composable
private fun TarjetaEstudiante(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )

            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
