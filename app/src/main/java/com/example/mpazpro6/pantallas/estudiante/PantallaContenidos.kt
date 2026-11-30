package com.example.mpazpro6.pantallas.estudiante

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.R
import com.example.mpazpro6.modelo.ContenidoApi
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.CancellationException

@Composable
fun PantallaContenidos(
    asignatura: String,
    contenidoId: Long? = null,
    onSeleccionar: (Long) -> Unit = {},
    onActividad: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember { MpazRepository() }
    var datos by remember { mutableStateOf(emptyList<ContenidoApi>()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var recarga by remember { mutableIntStateOf(0) }
    LaunchedEffect(asignatura, recarga) {
        cargando = true; error = false
        try { datos = repo.contenidosPorAsignatura(asignatura) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = true }
        finally { cargando = false }
    }
    val imagen = when (asignatura) {
        "Matemática" -> R.drawable.matematicas
        "Lenguaje y Comunicación" -> R.drawable.lenguaje
        "Ciencias Naturales" -> R.drawable.ciencias
        else -> R.drawable.historia
    }
    val contenido = datos.firstOrNull { it.id == contenidoId }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            cargando -> item { CircularProgressIndicator() }
            error -> item { Text("No se pudieron cargar los contenidos."); TextButton(onClick = { recarga++ }) { Text("Reintentar") } }
            contenidoId == null -> {
                item { Text(asignatura, style = MaterialTheme.typography.headlineSmall); Text("Selecciona un contenido", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (datos.isEmpty()) item { Text("No hay contenidos disponibles.") }
                items(datos, key = { it.id }) { c ->
                    Card(onClick = { onSeleccionar(c.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
                            Text(c.titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            Icon(Icons.Filled.ChevronRight, null)
                        }
                    }
                }
                if (datos.isNotEmpty()) item { Button(onClick = onActividad, modifier = Modifier.fillMaxWidth()) { Text("Realizar actividades") } }
            }
            contenido == null -> item { Text("Este contenido ya no está disponible.") }
            else -> {
                item {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Image(painterResource(imagen), asignatura, Modifier.fillMaxWidth().height(180.dp).padding(12.dp), contentScale = ContentScale.Fit)
                    }
                }
                item { Text(contenido.titulo, style = MaterialTheme.typography.headlineSmall) }
                item {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Objetivo de aprendizaje", style = MaterialTheme.typography.titleMedium)
                            Text(contenido.objetivo)
                            HorizontalDivider()
                            Text("Explicación", style = MaterialTheme.typography.titleMedium)
                            Text(contenido.descripcion, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        val texto = "MPAZ PRO 6.º\n${contenido.asignatura}\n${contenido.titulo}\n\nOA: ${contenido.objetivo}\n\n${contenido.descripcion}"
                        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, texto) }
                        context.startActivity(Intent.createChooser(intent, "Compartir contenido"))
                    }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Share, null); Spacer(Modifier.width(8.dp)); Text("Compartir contenido") }
                }
            }
        }
    }
}
