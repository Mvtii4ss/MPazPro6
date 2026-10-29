
package com.example.mpazpro6.pantallas.utp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaUTP(
    onRevisarContenidos: () -> Unit,
    onAutorizarUnidades: () -> Unit,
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
            text = "Panel de Jefatura UTP",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Administración y autorización pedagógica")

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRevisarContenidos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Revisar contenidos")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAutorizarUnidades,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Autorizar unidades")
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}
