
package com.example.mpazpro6.pantallas.utp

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
fun PantallaUTP(
    onRevisarContenidos: () -> Unit,
    onAutorizarUnidades: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val moradoFondo = Color(0xFFF1E9FF)
    val moradoTexto = Color(0xFF5E3298)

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
                containerColor = moradoFondo
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = moradoTexto,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "MPAZ PRO 6.º",
                    style = MaterialTheme.typography.titleMedium,
                    color = moradoTexto
                )

                Text(
                    text = "¡Bienvenido a Jefatura UTP!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = moradoTexto
                )

                Text(
                    text = "Revisa los contenidos educativos y gestiona su autorización pedagógica.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = moradoTexto
                )
            }
        }

        Text(
            text = "Herramientas de UTP",
            style = MaterialTheme.typography.titleLarge
        )

        // TARJETAS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaUTP(
                titulo = "Revisar contenidos",
                descripcion = "Consulta las unidades",
                icono = Icons.Filled.FactCheck,
                onClick = onRevisarContenidos,
                modifier = Modifier.weight(1f)
            )

            TarjetaUTP(
                titulo = "Autorizar unidades",
                descripcion = "Revisa su aprobación",
                icono = Icons.Filled.Verified,
                onClick = onAutorizarUnidades,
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
private fun TarjetaUTP(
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
                tint = Color(0xFF7441B4),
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
