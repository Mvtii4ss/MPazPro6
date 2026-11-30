package com.example.mpazpro6.pantallas.docente

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.repositorio.MpazRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val materiasDocente = listOf("Matemática", "Lenguaje y Comunicación", "Ciencias Naturales", "Historia, Geografía y Ciencias Sociales")

@Composable
private fun SelectorDocente(valor: String, opciones: List<String>, cambiar: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) { Text(valor) }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion -> DropdownMenuItem(text = { Text(opcion) }, onClick = { cambiar(opcion); abierto = false }) }
        }
    }
}
@Composable
private fun CampoDocente(valor: String, cambiar: (String) -> Unit, etiqueta: String, lineas: Int = 1) {
    OutlinedTextField(value = valor, onValueChange = cambiar, label = { Text(etiqueta) }, modifier = Modifier.fillMaxWidth(), minLines = lineas, singleLine = lineas == 1)
}
@Composable
private fun FilaDocente(titulo: String, subtitulo: String, abrir: () -> Unit) {
    Card(onClick = abrir, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ChevronRight, "Abrir detalle")
        }
    }
}
@Composable
private fun VolverDocente(titulo: String, volver: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = volver) { Icon(Icons.Filled.ArrowBack, "Volver") }
        Text(titulo, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun CrearContenidoNuevo(onVolver: () -> Unit) {
    val repo = remember { MpazRepository() }
    val scope = rememberCoroutineScope()
    var paso by rememberSaveable { mutableStateOf(0) }
    var asignatura by rememberSaveable { mutableStateOf(materiasDocente.first()) }
    var titulo by rememberSaveable { mutableStateOf("") }
    var objetivo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var pregunta by rememberSaveable { mutableStateOf("") }
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("") }
    var c by rememberSaveable { mutableStateOf("") }
    var d by rememberSaveable { mutableStateOf("") }
    var correcta by rememberSaveable { mutableStateOf("A") }
    var enviando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var exito by remember { mutableStateOf(false) }
    fun volver() { if (!enviando) { if (paso > 0 && !exito) paso-- else onVolver() } }
    BackHandler { volver() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VolverDocente("Crear contenido", ::volver)
        if (exito) {
            Text("Contenido enviado a UTP", style = MaterialTheme.typography.headlineSmall)
            Text("Estará disponible para los estudiantes cuando sea autorizado.")
            Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Ir al inicio") }
        } else {
            Text("Paso ${paso + 1} de 3")
            LinearProgressIndicator(progress = { (paso + 1) / 3f }, modifier = Modifier.fillMaxWidth())
            when (paso) {
                0 -> {
                    Text("Información educativa", style = MaterialTheme.typography.titleLarge)
                    SelectorDocente(asignatura, materiasDocente) { asignatura = it }
                    CampoDocente(titulo, { titulo = it }, "Título")
                    CampoDocente(objetivo, { objetivo = it }, "Objetivo de aprendizaje")
                    CampoDocente(descripcion, { descripcion = it }, "Explicación", 4)
                }
                1 -> {
                    Text("Pregunta y alternativas", style = MaterialTheme.typography.titleLarge)
                    CampoDocente(pregunta, { pregunta = it }, "Pregunta", 2)
                    CampoDocente(a, { a = it }, "Alternativa A")
                    CampoDocente(b, { b = it }, "Alternativa B")
                    CampoDocente(c, { c = it }, "Alternativa C")
                    CampoDocente(d, { d = it }, "Alternativa D")
                    Text("Respuesta correcta")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("A", "B", "C", "D").forEach { letra -> FilterChip(selected = correcta == letra, onClick = { correcta = letra }, label = { Text(letra) }) }
                    }
                }
                else -> {
                    Text("Revisa antes de enviar", style = MaterialTheme.typography.titleLarge)
                    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(titulo, style = MaterialTheme.typography.titleLarge); Text(asignatura); Text(objetivo); Text(descripcion); HorizontalDivider(); Text(pregunta, style = MaterialTheme.typography.titleMedium)
                        listOf(a,b,c,d).forEachIndexed { i, alternativa -> val letra = ('A' + i).toString(); Text("$letra) $alternativa" + if (letra == correcta) " · Correcta" else "") }
                    } }
                }
            }
            val valido = when (paso) { 0 -> listOf(titulo, objetivo, descripcion).all { it.isNotBlank() }; 1 -> listOf(pregunta,a,b,c,d).all { it.isNotBlank() }; else -> true }
            Button(enabled = valido && !enviando, modifier = Modifier.fillMaxWidth(), onClick = {
                if (paso < 2) { paso++; mensaje = "" } else {
                    enviando = true; mensaje = ""
                    scope.launch {
                        try { repo.crearContenido(NuevoContenido(asignatura, objetivo.trim(), titulo.trim(), descripcion.trim(), pregunta.trim(), a.trim(), b.trim(), c.trim(), d.trim(), correcta)); exito = true }
                        catch (e: CancellationException) { throw e }
                        catch (e: Exception) { mensaje = "No se pudo guardar el contenido. Revisa la conexión y los datos." }
                        finally { enviando = false }
                    }
                }
            }) { Text(if (enviando) "Enviando..." else if (paso == 2) "Enviar a UTP" else "Siguiente") }
            if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun ConfigurarIntentosNuevo(onVolver: () -> Unit) {
    val repo = remember { MpazRepository() }; val scope = rememberCoroutineScope()
    var lista by remember { mutableStateOf<List<ContenidoApi>>(emptyList()) }
    var materia by remember { mutableStateOf("Todas las asignaturas") }
    var elegido by remember { mutableStateOf<ContenidoApi?>(null) }
    var numero by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }; var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }; var error by remember { mutableStateOf(false) }
    suspend fun cargar() { cargando = true; try { lista = repo.obtenerContenidos() } catch (e: CancellationException) { throw e } catch (e: Exception) { mensaje = "No se pudieron cargar los contenidos."; error = true } finally { cargando = false } }
    LaunchedEffect(Unit) { cargar() }
    fun volver() { if (!guardando) { if (elegido != null) { elegido = null; mensaje = "" } else onVolver() } }
    BackHandler { volver() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VolverDocente("Configurar intentos", ::volver)
        val contenido = elegido
        if (contenido == null) {
            SelectorDocente(materia, listOf("Todas las asignaturas") + materiasDocente) { materia = it }
            val visibles = lista.filter { materia == "Todas las asignaturas" || it.asignatura == materia }
            if (cargando) CircularProgressIndicator() else if (visibles.isEmpty()) Text("No hay actividades disponibles.")
            if (!cargando) visibles.forEach { item -> FilaDocente(item.titulo, "${item.asignatura} · ${item.maxIntentos} intentos") { elegido = item; numero = item.maxIntentos.toString(); mensaje = "" } }
            OutlinedButton(onClick = { scope.launch { mensaje = ""; cargar() } }, enabled = !cargando) { Text("Actualizar") }
        } else {
            Text(contenido.titulo, style = MaterialTheme.typography.headlineSmall); Text(contenido.asignatura); Text("Límite actual: ${contenido.maxIntentos}")
            CampoDocente(numero, { numero = it.filter(Char::isDigit).take(2) }, "Nuevo límite (1 a 20)")
            Text("Los intentos ya realizados se conservan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            val limite = numero.toIntOrNull()
            Button(enabled = limite != null && limite in 1..20 && !guardando, modifier = Modifier.fillMaxWidth(), onClick = {
                val nuevo = numero.toIntOrNull() ?: return@Button
                guardando = true; mensaje = ""
                scope.launch { try { repo.configurarIntentos(contenido.id, nuevo); elegido = null; cargar(); if (!error || mensaje.isBlank()) { mensaje = "Límite actualizado."; error = false } } catch (e: CancellationException) { throw e } catch (e: Exception) { mensaje = "No se pudo actualizar el límite."; error = true } finally { guardando = false } }
            }) { Text(if (guardando) "Guardando..." else "Guardar cambios") }
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun InformesDocenteAnterior() {
    val repo = remember { MpazRepository() }; val scope = rememberCoroutineScope(); val context = LocalContext.current
    var informes by remember { mutableStateOf<List<InformeApi>>(emptyList()) }
    var alumno by rememberSaveable { mutableStateOf<String?>(null) }
    var materia by rememberSaveable { mutableStateOf<String?>(null) }
    var actividad by rememberSaveable { mutableStateOf<Long?>(null) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }; var ocupado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }; var error by remember { mutableStateOf(false) }
    var descargaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmarId by remember { mutableStateOf<Long?>(null) }
    suspend fun cargar() {
        cargando = true; mensaje = ""; error = false
        try { informes = repo.consultarInformes() } catch (e: CancellationException) { throw e } catch (e: Exception) { mensaje = "No se pudieron cargar los informes."; error = true } finally { cargando = false }
    }
    LaunchedEffect(Unit) { cargar() }
    val descargar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val id = descargaId; descargaId = null
        if (uri != null && id != null) {
            ocupado = true; mensaje = ""
            scope.launch {
                try {
                    val bytes = repo.descargarInforme(id)
                    withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("No se pudo abrir el archivo") }
                    mensaje = "Informe descargado."; error = false
                } catch (e: CancellationException) { throw e } catch (e: Exception) { mensaje = "No se pudo descargar el informe."; error = true } finally { ocupado = false }
            }
        }
    }
    fun volver() { if (!ocupado) { when { actividad != null -> actividad = null; materia != null -> materia = null; else -> alumno = null }; mensaje = "" } }
    BackHandler(enabled = alumno != null) { volver() }
    val delAlumno = informes.filter { it.estudiante == alumno }
    val deMateria = delAlumno.filter { it.asignatura == materia }
    val intentos = deMateria.filter { it.contenidoId == actividad }.sortedByDescending { it.intento }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (alumno != null) VolverDocente(when { actividad != null -> intentos.firstOrNull()?.titulo ?: "Actividad"; materia != null -> materia.orEmpty(); else -> alumno.orEmpty() }, ::volver)
        if (cargando) CircularProgressIndicator() else when {
            alumno == null -> {
                Text("Selecciona un estudiante", style = MaterialTheme.typography.titleLarge)
                CampoDocente(busqueda, { busqueda = it }, "Buscar estudiante")
                val grupos = informes.groupBy { it.estudiante }.toSortedMap().filterKeys { it.contains(busqueda.trim(), ignoreCase = true) }
                if (grupos.isEmpty()) Text("No hay estudiantes con informes disponibles.")
                grupos.forEach { (nombre, registros) -> FilaDocente(nombre, "${registros.size} informes · ${registros.count { it.estado != "VALIDADO" }} pendientes") { alumno = nombre } }
            }
            materia == null -> {
                Text("Selecciona una asignatura")
                (materiasDocente + delAlumno.map { it.asignatura }).distinct().forEach { nombre ->
                    val registros = delAlumno.filter { it.asignatura == nombre }
                    FilaDocente(nombre, "${registros.size} informes · ${registros.map { it.contenidoId }.distinct().size} actividades") { materia = nombre }
                }
            }
            actividad == null -> {
                Text(alumno.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (deMateria.isEmpty()) Text("No hay informes para esta asignatura.")
                deMateria.groupBy { it.contenidoId }.forEach { (id, registros) -> FilaDocente(registros.first().titulo, "${registros.size} intentos · Mejor rendimiento: ${registros.maxOf { it.rendimiento }}%") { actividad = id } }
            }
            else -> {
                Text("${alumno.orEmpty()} · ${materia.orEmpty()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (intentos.isEmpty()) Text("No hay informes disponibles.") else {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Mejor rendimiento", style = MaterialTheme.typography.titleMedium)
                            Text("${intentos.maxOf { it.rendimiento }}%", style = MaterialTheme.typography.headlineLarge)
                            Text("${intentos.size} intentos · ${intentos.sumOf { it.correctas }} aciertos · ${intentos.sumOf { it.incorrectas }} errores")
                            Text("Objetivo: ${intentos.first().objetivo}")
                        }
                    }
                    Text("Historial de informes", style = MaterialTheme.typography.titleLarge)
                    intentos.forEach { informe ->
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Intento ${informe.intento} · ${informe.rendimiento}%", style = MaterialTheme.typography.titleLarge)
                            Text(informe.estado, color = if (informe.estado == "VALIDADO") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(informe.fecha.replace("T", " ").take(19))
                            Text("Respuesta: ${informe.respuesta}")
                            HorizontalDivider()
                            Text("Fortalezas", style = MaterialTheme.typography.titleMedium); Text(informe.fortaleza)
                            Text("Aspectos a reforzar", style = MaterialTheme.typography.titleMedium); Text(informe.reforzar)
                            informe.docente?.let { Text("Validado por: $it") }
                            if (informe.estado != "VALIDADO") Button(onClick = { confirmarId = informe.id }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text("Validar informe") }
                            OutlinedButton(onClick = { descargaId = informe.id; descargar.launch("informe_${informe.id}.txt") }, enabled = !ocupado && informe.estado == "VALIDADO", modifier = Modifier.fillMaxWidth()) { Text("Descargar informe") }
                        } }
                    }
                }
            }
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        if (alumno == null || error) OutlinedButton(onClick = { scope.launch { cargar() } }, enabled = !cargando && !ocupado) { Text("Actualizar informes") }
    }
    confirmarId?.let { id -> AlertDialog(onDismissRequest = { confirmarId = null }, title = { Text("Validar informe") }, text = { Text("¿Confirmas la validación de este informe pedagógico?") }, dismissButton = { TextButton(onClick = { confirmarId = null }) { Text("Cancelar") } }, confirmButton = { TextButton(onClick = {
        confirmarId = null; ocupado = true; mensaje = ""
        scope.launch { try { repo.validarInforme(id); cargar(); if (!error) mensaje = "Informe validado." } catch (e: CancellationException) { throw e } catch (e: Exception) { mensaje = "No se pudo validar el informe."; error = true } finally { ocupado = false } }
    }) { Text("Validar") } }) }
}
