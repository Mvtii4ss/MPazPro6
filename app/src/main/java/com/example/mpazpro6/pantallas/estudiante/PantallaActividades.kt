package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.ContenidoApi
import com.example.mpazpro6.modelo.ResultadoEstudiante
import com.example.mpazpro6.modelo.ResultadoActividad
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun PantallaActividades(
    asignatura: String,
    contenidoId: Long? = null,
    onSeleccionar: (Long) -> Unit = {},
    onResultados: (Long) -> Unit = {}
) {
    val repo = remember { MpazRepository() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var contenidos by remember(asignatura) { mutableStateOf(emptyList<ContenidoApi>()) }
    var historial by remember(asignatura) { mutableStateOf(emptyList<ResultadoEstudiante>()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var recarga by remember { mutableIntStateOf(0) }
    var respuesta by remember(contenidoId) { mutableStateOf("") }
    var resultado by remember(contenidoId) { mutableStateOf<ResultadoActividad?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var bloqueado by remember(contenidoId) { mutableStateOf(false) }
    var mensaje by remember(contenidoId) { mutableStateOf("") }
    LaunchedEffect(asignatura, contenidoId, recarga) {
        cargando = true; error = false
        try {
            contenidos = repo.contenidosPorAsignatura(asignatura)
            historial = repo.consultarResultados().filter { it.asignatura == asignatura }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = true }
        finally { cargando = false }
    }
    fun registros(c: ContenidoApi): List<ResultadoEstudiante>? =
        if (contenidos.count { it.titulo == c.titulo } == 1)
            historial.filter { it.titulo == c.titulo } else null
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            cargando -> item { CircularProgressIndicator() }
            error -> item { Text("No se pudieron cargar las actividades."); Button(onClick = { recarga++ }) { Text("Reintentar") } }
            contenidoId == null -> {
                item { Text(asignatura, style = MaterialTheme.typography.headlineSmall); Text("Elige una actividad para practicar.") }
                if (contenidos.isEmpty()) item { Text("No hay actividades disponibles.") }
                items(contenidos, key = { it.id }) { c ->
                    val lista = registros(c)
                    val usados = lista?.maxOfOrNull { it.intento } ?: 0
                    val agotado = lista != null && usados >= c.maxIntentos
                    val estado = when {
                        lista == null -> "Historial no identificable"
                        agotado -> "Intentos agotados"
                        lista.any { it.correctas > 0 } -> "Lograda"
                        usados > 0 -> "En progreso"
                        else -> "Sin realizar"
                    }
                    Card(onClick = { onSeleccionar(c.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(if (agotado) Icons.Filled.Lock else if (lista?.any { it.correctas > 0 } == true) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(c.titulo, style = MaterialTheme.typography.titleMedium)
                                Text(estado, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (lista == null) "Máximo: ${c.maxIntentos}" else "$usados de ${c.maxIntentos} intentos", style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Filled.ChevronRight, "Abrir")
                        }
                    }
                }
            }
            else -> {
                val c = contenidos.firstOrNull { it.id == contenidoId }
                if (c == null) item { Text("Actividad no disponible.") }
                else {
                    val lista = registros(c)
                    val usados = maxOf(lista?.maxOfOrNull { it.intento } ?: 0, resultado?.intento ?: 0)
                    val maximo = resultado?.maxIntentos ?: c.maxIntentos
                    val agotado = bloqueado || ((lista != null || resultado != null) && usados >= maximo)
                    item {
                        Text(c.titulo, style = MaterialTheme.typography.headlineSmall)
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (agotado) "Intentos agotados" else if (lista == null && resultado == null) "Máximo de intentos: $maximo" else "Intentos utilizados: $usados de $maximo")
                                if (lista != null || resultado != null) LinearProgressIndicator(progress = { (usados.toFloat() / maximo.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    item { Text(c.pregunta, style = MaterialTheme.typography.titleLarge) }
                    items(listOf("A" to c.alternativaA, "B" to c.alternativaB, "C" to c.alternativaC, "D" to c.alternativaD)) { (letra, texto) ->
                        val habilitado = !agotado && !enviando && resultado == null
                        Card(Modifier.fillMaxWidth().selectable(selected = respuesta == letra, enabled = habilitado, role = Role.RadioButton, onClick = { respuesta = letra; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }), colors = CardDefaults.cardColors(containerColor = if (respuesta == letra) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                RadioButton(selected = respuesta == letra, onClick = null, enabled = habilitado)
                                Text("$letra) $texto")
                            }
                        }
                    }
                    item {
                        if (!agotado && resultado == null) Button(modifier = Modifier.fillMaxWidth(), enabled = respuesta.isNotBlank() && !enviando, onClick = {
                            enviando = true; mensaje = ""
                            scope.launch {
                                try {
                                    resultado = repo.realizarActividad(c.id, respuesta)
                                } catch (e: CancellationException) { throw e }
                                catch (e: HttpException) { if (e.code() == 409) { bloqueado = true; mensaje = "No quedan intentos disponibles." } else mensaje = "No se pudo enviar la respuesta (${e.code()})." }
                                catch (e: Exception) { mensaje = "No se confirmó el envío. Actualiza el historial antes de reintentar."; bloqueado = true }
                                finally { enviando = false }
                            }
                        }) { Text(if (enviando) "Enviando…" else "Enviar respuesta") }
                        resultado?.let { r ->
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (r.correcta) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(if (r.correcta) "¡Respuesta correcta!" else "Respuesta incorrecta", style = MaterialTheme.typography.titleLarge)
                                    Text("Rendimiento: ${r.rendimiento}%")
                                    Text("Intento ${r.intento} de ${r.maxIntentos}")
                                }
                            }
                            if (!agotado) OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = { resultado = null; respuesta = ""; recarga++ }) { Text("Volver a intentar") }
                        }
                        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.error)
                        val id = if (lista == null) null else resultado?.id ?: lista.maxByOrNull { it.id }?.id
                        if (id != null) OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !enviando, onClick = { onResultados(id) }) { Text("Ver resultados") }
                    }
                }
            }
        }
    }
}
