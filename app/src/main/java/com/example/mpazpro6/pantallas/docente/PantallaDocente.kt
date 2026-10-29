package com.example.mpazpro6.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaDocente(
    onAsignarContenidos: () -> Unit,
    onConfigurarIntentos: () -> Unit,
    onInformes: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Panel del Docente",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAsignarContenidos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Asignar contenidos y actividades")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onConfigurarIntentos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Configurar intentos")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onInformes,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Informes pedagógicos")
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}
