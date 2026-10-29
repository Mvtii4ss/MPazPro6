package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaEstudiante(
    onAsignaturas: () -> Unit,
    onActividades: () -> Unit,
    onPrueba: () -> Unit,
    onResultados: () -> Unit,
    onCerrarSesion: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "MPAZ PRO 6.º",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Panel del Estudiante")

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAsignaturas,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mis asignaturas")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onActividades,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mis actividades")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPrueba,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Prueba final")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onResultados,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mis resultados")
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