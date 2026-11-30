package com.example.mpazpro6.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class AccionPanel(val titulo: String, val icono: ImageVector, val fondo: Color, val acento: Color, val abrir: () -> Unit)

@Composable
fun EncabezadoPerfil(
    titulo: String,
    subtitulo: String?,
    usuario: String,
    rol: String,
    onCerrarSesion: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.headlineSmall)
                subtitulo?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Box {
                FilledTonalIconButton(onClick = { menu = true }) {
                    Icon(Icons.Filled.Person, "Perfil")
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("$usuario · $rol") }, onClick = {}, enabled = false)
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Cerrar sesión", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Filled.ExitToApp, null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; confirmar = true }
                    )
                }
            }
        }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text("Cerrar sesión") },
        text = { Text("¿Estás seguro de que quieres cerrar sesión?") },
        confirmButton = { TextButton(onClick = { confirmar = false; onCerrarSesion() }) { Text("Cerrar sesión") } },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } }
    )
}

@Composable
fun PanelPerfil(usuario: String, rol: String, acciones: List<AccionPanel>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("¡Hola, $usuario!", style = MaterialTheme.typography.headlineSmall)
                Text(when (rol) { "Estudiante" -> "¿Qué aprenderemos hoy?"; "Docente" -> "Organiza el aprendizaje de tu curso."; else -> "Gestiona la revisión pedagógica." })
                if (rol == "Estudiante") Text("6.º Básico", style = MaterialTheme.typography.labelLarge)
            }
        }
        Text(if (rol == "Estudiante") "Mis asignaturas" else "Herramientas", style = MaterialTheme.typography.titleLarge)
        acciones.chunked(2).forEach { fila ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { accion ->
                    Card(onClick = accion.abrir, modifier = Modifier.weight(1f).heightIn(min = 120.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = accion.fondo, contentColor = Color.White)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Icon(accion.icono, null, tint = accion.acento, modifier = Modifier.size(32.dp))
                            Text(accion.titulo, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MenuAsignatura(nombre: String, onContenidos: () -> Unit, onActividades: () -> Unit, onPrueba: () -> Unit, onVolver: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onVolver) { Icon(Icons.Filled.ArrowBack, "Volver") }; Text(nombre, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        listOf(Triple("Contenidos", Icons.Filled.MenuBook, onContenidos), Triple("Actividades", Icons.Filled.Edit, onActividades), Triple("Prueba final", Icons.Filled.Assignment, onPrueba)).forEach { (titulo, icono, accion) ->
            Card(onClick = accion, modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) { Icon(icono, null); Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium); Icon(Icons.Filled.ChevronRight, null) } }
        }
    }
}

@Composable
fun ConfiguracionApp(tema: String, cambiarTema: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Apariencia", style = MaterialTheme.typography.titleLarge)
        Text("Elige cómo quieres ver la aplicación.")
        listOf("SISTEMA" to "Predeterminado del sistema", "CLARO" to "Tema claro", "OSCURO" to "Tema oscuro").forEach { (valor, etiqueta) ->
            Card(onClick = { cambiarTema(valor) }, modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = tema == valor, onClick = { cambiarTema(valor) }); Text(etiqueta) } }
        }
        Text("La preferencia se guarda en este dispositivo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
