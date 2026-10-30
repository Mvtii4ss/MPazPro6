
package com.example.mpazpro6.pantallas.docente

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
fun PantallaDocente(
    onAsignarContenidos: () -> Unit,
    onConfigurarIntentos: () -> Unit,
    onInformes: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val verdeFondo = Color(0xFFE5F5ED)
    val verdeTexto = Color(0xFF21643F)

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
                containerColor = verdeFondo
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = verdeTexto,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "MPAZ PRO 6.º",
                    style = MaterialTheme.typography.titleMedium,
                    color = verdeTexto
                )

                Text(
                    text = "¡Bienvenido, docente!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = verdeTexto
                )

                Text(
                    text = "Gestiona los contenidos, configura evaluaciones y revisa informes pedagógicos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = verdeTexto
                )
            }
        }

        Text(
            text = "Herramientas del docente",
            style = MaterialTheme.typography.titleLarge
        )

        // PRIMERA FILA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDocente(
                titulo = "Asignar contenidos",
                descripcion = "Organiza las actividades",
                icono = Icons.Filled.MenuBook,
                onClick = onAsignarContenidos,
                modifier = Modifier.weight(1f)
            )

            TarjetaDocente(
                titulo = "Configurar intentos",
                descripcion = "Define las oportunidades",
                icono = Icons.Filled.Settings,
                onClick = onConfigurarIntentos,
                modifier = Modifier.weight(1f)
            )
        }

        // SEGUNDA FILA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDocente(
                titulo = "Informes pedagógicos",
                descripcion = "Consulta los resultados",
                icono = Icons.Filled.Assessment,
                onClick = onInformes,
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
private fun TarjetaDocente(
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
                tint = Color(0xFF26794D),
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
