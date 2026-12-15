package com.example.mpazpro6.pantallas.academico

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.api.RetrofitClient
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.pantallas.estudiante.PantallaActividades
import com.example.mpazpro6.pantallas.estudiante.PantallaPruebaFinal
import com.example.mpazpro6.pantallas.docente.InformesDocenteNuevo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import java.io.IOException

internal val apiAcademica get() = RetrofitClient.api

internal fun mensajeAcademico(e: Exception): String = when(e) {
    is HttpException -> when(e.code()) {
        400 -> "Datos inválidos. Revisa los campos."
        401 -> "Sesión expirada. Cierra sesión e inicia nuevamente."
        403 -> "No tienes permiso para esta operación."
        404 -> "El recurso no está disponible."
        409 -> "Conflicto: revisa el estado, los intentos o si ya existe una solicitud pendiente."
        413 -> "El archivo supera el tamaño permitido."
        else -> "Error del servidor (${e.code()})."
    }
    is IOException -> e.message ?: "No se pudo conectar con el servidor."
    else -> e.message ?: "No se pudo completar la operación."
}

internal class AccionAcademica(private val scope: CoroutineScope) {
    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set
    fun ejecutar(accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        mensaje = ""
        scope.launch {
            try { accion() }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { mensaje = mensajeAcademico(e) }
            finally { ocupado = false }
        }
    }
}

@Composable internal fun recordarAccion(): AccionAcademica {
    val scope = rememberCoroutineScope()
    return remember(scope) { AccionAcademica(scope) }
}

@Composable internal fun EstadoAccion(a: AccionAcademica) {
    if (a.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (a.mensaje.isNotBlank()) Text(a.mensaje, color = MaterialTheme.colorScheme.error)
}

@Composable internal fun <T> CargarAcademico(clave: Any?, cargar: suspend () -> T, contenido: @Composable (T, () -> Unit) -> Unit) {
    var dato by remember(clave) { mutableStateOf<T?>(null) }
    var recarga by remember(clave) { mutableIntStateOf(0) }
    var error by remember(clave) { mutableStateOf<String?>(null) }
    var cargando by remember(clave) { mutableStateOf(true) }
    LaunchedEffect(clave, recarga) {
        cargando = true; error = null
        try { dato = cargar() }
        catch(e: CancellationException) { throw e }
        catch(e: Exception) { error = mensajeAcademico(e) }
        finally { cargando = false }
    }
    val actual = dato
    when {
        cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        error != null -> ColumnaAcademica { Text(error.orEmpty(), color = MaterialTheme.colorScheme.error); Button(onClick = { recarga++ }) { Text("Reintentar") } }
        actual != null -> contenido(actual) { recarga++ }
    }
}

@Composable internal fun ColumnaAcademica(contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
}

@Composable internal fun CabeceraAcademica(titulo: String, subtitulo: String? = null, volver: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (volver != null) IconButton(onClick = volver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
        Column(Modifier.weight(1f)) { Text(titulo, style = MaterialTheme.typography.headlineSmall); subtitulo?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
    }
}

@Composable internal fun TarjetaAcademica(titulo: String, subtitulo: String? = null, abrir: (() -> Unit)? = null, contenido: @Composable ColumnScope.() -> Unit = {}) {
    val cuerpo: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (abrir != null) Icon(Icons.Filled.ChevronRight, "Abrir")
            }
            subtitulo?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
            contenido()
        }
    }
    if (abrir == null) Card(Modifier.fillMaxWidth(), content = { cuerpo() })
    else Card(onClick = abrir, modifier = Modifier.fillMaxWidth(), content = { cuerpo() })
}

@Composable internal fun BarraAvance(avance: AvanceApi) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${avance.completados} de ${avance.total} recursos", style = MaterialTheme.typography.bodySmall)
        Text("${avance.porcentaje}%", style = MaterialTheme.typography.titleMedium)
    }
    LinearProgressIndicator(progress = { (avance.porcentaje / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
}

@Composable internal fun BarraRecurso(a: AvanceRecursoApi) {
    Text(if (a.completado) { if (a.recurso.tipo == "MATERIAL") "Revisado" else "Completado" } else "Pendiente", color = if (a.completado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    LinearProgressIndicator(progress = { if (a.completado) 1f else 0f }, modifier = Modifier.fillMaxWidth())
    if (a.recurso.tipo != "MATERIAL") {
        Text("Mejor rendimiento: ${a.rendimiento?.let { "$it%" } ?: "Sin intentos"}")
        a.rendimiento?.let { LinearProgressIndicator(progress = { (it / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.tertiary) }
        Text("Intentos utilizados: ${a.intentosUtilizados}${a.recurso.maxIntentos?.let { " / $it" }.orEmpty()}", style = MaterialTheme.typography.bodySmall)
    }
}

internal fun etiquetaTipo(tipo: String) = when(tipo) { "MATERIAL" -> "Material"; "ACTIVIDAD" -> "Actividad"; "PRUEBA" -> "Prueba final"; else -> "Unidad" }
internal fun etiquetaEstado(estado: String) = when(estado) { "AUTORIZADO" -> "Publicado"; "PENDIENTE" -> "Pendiente de UTP"; "RECHAZADO" -> "Rechazado"; "ARCHIVADO" -> "Archivado"; else -> estado }

@Composable internal fun CampoAcademico(etiqueta: String, valor: String, cambiar: (String) -> Unit, lineas: Int = 1) {
    OutlinedTextField(value = valor, onValueChange = cambiar, label = { Text(etiqueta) }, modifier = Modifier.fillMaxWidth(), singleLine = lineas == 1, minLines = lineas)
}

@Composable internal fun ConfirmarAcademico(titulo: String, texto: String, cerrar: () -> Unit, aceptar: () -> Unit) {
    AlertDialog(onDismissRequest = cerrar, title = { Text(titulo) }, text = { Text(texto) }, confirmButton = { TextButton(onClick = { cerrar(); aceptar() }) { Text("Confirmar") } }, dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } })
}

internal fun parteTexto(s: String): RequestBody = RequestBody.create(MediaType.parse("text/plain; charset=utf-8"), s)
internal suspend fun archivoParaEnviar(context: Context, uri: Uri?): MultipartBody.Part? = withContext(Dispatchers.IO) {
    if (uri == null) return@withContext null
    val resolver = context.contentResolver
    val nombre = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: throw IOException("No se pudo obtener el nombre del documento.")
    val ext = nombre.substringAfterLast('.', "").lowercase()
    val mime = when(ext) { "txt" -> "text/plain"; "pdf" -> "application/pdf"; "doc" -> "application/msword"; "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"; else -> throw IOException("Selecciona un archivo Word, PDF o TXT.") }
    val bytes = resolver.openInputStream(uri)?.use { input ->
        val out = ByteArrayOutputStream(); val buffer = ByteArray(8192)
        while (true) { val n = input.read(buffer); if (n < 0) break; if (out.size() + n > 10 * 1024 * 1024) throw IOException("Máximo permitido: 10 MB."); out.write(buffer, 0, n) }
        out.toByteArray()
    } ?: throw IOException("No se pudo leer el archivo.")
    if (bytes.isEmpty()) throw IOException("El documento está vacío.")
    MultipartBody.Part.createFormData("archivo", nombre, RequestBody.create(MediaType.parse(mime), bytes))
}

@Composable internal fun DescargarAcademico(nombre: String, descargar: suspend () -> ResponseBody) {
    val context = LocalContext.current
    val accion = recordarAccion()
    var guardado by remember(nombre) { mutableStateOf(false) }
    val contrato = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) accion.ejecutar {
            val body = descargar()
            withContext(Dispatchers.IO) {
                body.use { respuesta -> context.contentResolver.openOutputStream(uri)?.use { salida -> respuesta.byteStream().use { it.copyTo(salida) } } ?: throw IOException("No se pudo guardar el documento.") }
            }
            guardado = true
        }
    }
    OutlinedButton(onClick = { contrato.launch(nombre) }, enabled = !accion.ocupado, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Download, null); Spacer(Modifier.width(8.dp)); Text("Descargar $nombre") }
    EstadoAccion(accion)
    if (guardado) Text("Documento guardado.", color = MaterialTheme.colorScheme.primary)
}

internal sealed interface RutaAcademica {
    data object Inicio : RutaAcademica
    data class Asignatura(val a: AsignaturaApi) : RutaAcademica
    data class Unidad(val u: UnidadApi) : RutaAcademica
    data class CrearUnidad(val a: AsignaturaApi, val numero: Int) : RutaAcademica
    data class EditarUnidad(val u: UnidadApi) : RutaAcademica
    data class Recurso(val r: RecursoApi, val u: UnidadApi, val completado: Boolean = false) : RutaAcademica
    data class Editor(val u: UnidadApi, val tipo: String, val r: RecursoApi? = null) : RutaAcademica
    data object Solicitudes : RutaAcademica
    data class Alumno(val e: EstudianteApi) : RutaAcademica
}

@Composable fun PantallaAcademica(rol: String, usuario: String, onResultadoActividad: (String, Long) -> Unit = { _, _ -> }) {
    val docente = rol == "DOCENTE"
    var pila by remember(rol) { mutableStateOf<List<RutaAcademica>>(listOf(RutaAcademica.Inicio)) }
    fun abrir(r: RutaAcademica) { pila = pila + r }
    fun volver() { if (pila.size > 1) pila = pila.dropLast(1) }
    val ruta = pila.last()
    BackHandler(enabled = pila.size > 1) { volver() }
    key(ruta) {
        when(ruta) {
            RutaAcademica.Inicio -> InicioAcademico(docente, usuario, { abrir(RutaAcademica.Asignatura(it)) }, { abrir(RutaAcademica.Solicitudes) })
            is RutaAcademica.Asignatura -> UnidadesAcademicas(docente, ruta.a, { volver() }, { abrir(RutaAcademica.Unidad(it)) }, { abrir(RutaAcademica.CrearUnidad(ruta.a, it)) })
            is RutaAcademica.Unidad -> RecursosAcademicos(docente, ruta.u, { volver() }, { r, terminado -> abrir(RutaAcademica.Recurso(r, ruta.u, terminado)) }, { abrir(RutaAcademica.EditarUnidad(ruta.u)) }, { abrir(RutaAcademica.Editor(ruta.u, it)) })
            is RutaAcademica.CrearUnidad -> FormularioUnidad(ruta.a, ruta.numero, null, { volver() })
            is RutaAcademica.EditarUnidad -> FormularioUnidad(ruta.u.asignatura, ruta.u.numero, ruta.u, { volver() })
            is RutaAcademica.Editor -> FormularioRecurso(ruta.u, ruta.tipo, ruta.r, { volver() })
            RutaAcademica.Solicitudes -> SolicitudesDocente { volver() }
            is RutaAcademica.Alumno -> PerfilProgresoAcademico(ruta.e) { volver() }
            is RutaAcademica.Recurso -> if (docente) DetalleDocenteAcademico(ruta.r, ruta.u, { volver() }, { abrir(RutaAcademica.Editor(ruta.u, ruta.r.tipo, ruta.r)) }, { abrir(RutaAcademica.Alumno(it)) }) else when(ruta.r.tipo) {
                "MATERIAL" -> DetalleMaterialEstudiante(ruta.r, ruta.completado) { volver() }
                "ACTIVIDAD" -> Column(Modifier.fillMaxSize()) {
                    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = { volver() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }; Text("Unidad ${ruta.u.numero} · Actividad") }
                    Box(Modifier.weight(1f)) { PantallaActividades(asignatura = ruta.r.asignatura, contenidoId = ruta.r.id, onResultados = { onResultadoActividad(ruta.r.asignatura, it) }) }
                }
                "PRUEBA" -> PantallaPruebaFinal(asignatura = ruta.r.asignatura, onVolver = { volver() }, pruebaId = ruta.r.id)
                else -> ColumnaAcademica { Text("Recurso no disponible"); Button(onClick = { volver() }) { Text("Volver") } }
            }
        }
    }
}

@Composable private fun InicioAcademico(docente: Boolean, usuario: String, abrir: (AsignaturaApi) -> Unit, solicitudes: () -> Unit) {
    CargarAcademico(docente, { if (docente) apiAcademica.asignaturas("docente").map { it to null } else apiAcademica.miProgreso().map { it.asignatura to it.avance } }) { datos, actualizar ->
        ColumnaAcademica {
            TarjetaAcademica("¡Hola, $usuario!", if (docente) "Gestiona tus asignaturas y recursos educativos." else "Tu espacio de aprendizaje · 6.º básico")
            Text("Mis asignaturas", style = MaterialTheme.typography.titleLarge)
            datos.forEach { (a, avance) ->
                TarjetaAcademica(a.nombre, a.codigo, abrir = { abrir(a) }) { avance?.let { BarraAvance(it) } }
            }
            if (docente) TarjetaAcademica("Solicitudes a UTP", "Revisa el estado de tus modificaciones", abrir = solicitudes)
            OutlinedButton(onClick = actualizar, modifier = Modifier.fillMaxWidth()) { Text("Actualizar") }
        }
    }
}

private data class UnidadesVista(val unidades: List<UnidadApi>, val progreso: AvanceAsignaturaApi?)
@Composable private fun UnidadesAcademicas(docente: Boolean, a: AsignaturaApi, volver: () -> Unit, abrir: (UnidadApi) -> Unit, crear: (Int) -> Unit) {
    CargarAcademico(a.id, {
        if (docente) UnidadesVista(apiAcademica.unidades("docente", a.id), null)
        else { val p = apiAcademica.miProgreso().firstOrNull { it.asignatura.id == a.id }; UnidadesVista(p?.unidades?.map { it.unidad }.orEmpty(), p) }
    }) { datos, actualizar ->
        ColumnaAcademica {
            CabeceraAcademica(a.nombre, "Unidades", volver)
            datos.progreso?.let { TarjetaAcademica("Progreso de la asignatura") { BarraAvance(it.avance) } }
            if (docente) Button(onClick = { crear((datos.unidades.maxOfOrNull { it.numero } ?: 0) + 1) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text("Crear unidad") }
            if (datos.unidades.isEmpty()) Text("No hay unidades disponibles.")
            datos.unidades.forEach { u -> TarjetaAcademica("Unidad ${u.numero} · ${u.titulo}", if (docente) etiquetaEstado(u.estado) else u.objetivo, abrir = { abrir(u) }) {
                datos.progreso?.unidades?.firstOrNull { it.unidad.id == u.id }?.let { BarraAvance(it.avance) }
                if (docente && !u.observaciones.isNullOrBlank()) Text("Observación UTP: ${u.observaciones}")
            } }
            OutlinedButton(onClick = actualizar, modifier = Modifier.fillMaxWidth()) { Text("Actualizar") }
        }
    }
}

private data class RecursosVista(val unidad: UnidadApi, val recursos: List<RecursoApi>, val progreso: AvanceUnidadApi?)
@Composable private fun RecursosAcademicos(docente: Boolean, inicial: UnidadApi, volver: () -> Unit, abrir: (RecursoApi, Boolean) -> Unit, editar: () -> Unit, crear: (String) -> Unit) {
    val accion = recordarAccion()
    var confirmar by remember { mutableStateOf(false) }
    var filtro by remember { mutableStateOf("TODOS") }
    CargarAcademico(inicial.id, {
        if (docente) RecursosVista(apiAcademica.unidad("docente", inicial.id), apiAcademica.recursos("docente", inicial.id), null)
        else { val p = apiAcademica.progresoUnidad(inicial.id); RecursosVista(p.unidad, p.recursos.map { it.recurso }, p) }
    }) { datos, actualizar ->
        val u = datos.unidad
        ColumnaAcademica {
            CabeceraAcademica("Unidad ${u.numero} · ${u.titulo}", u.asignatura.nombre, volver)
            TarjetaAcademica("Objetivo de aprendizaje", if (docente) etiquetaEstado(u.estado) else null) { Text(u.objetivo); if (!u.descripcion.isNullOrBlank()) Text(u.descripcion); if (docente && !u.observaciones.isNullOrBlank()) Text("UTP: ${u.observaciones}") }
            datos.progreso?.let { TarjetaAcademica("Progreso de la unidad") { BarraAvance(it.avance) } }
            if (docente && u.estado == "AUTORIZADO") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedButton(onClick = editar, modifier = Modifier.weight(1f)) { Text("Editar unidad") }; OutlinedButton(onClick = { confirmar = true }, enabled = !accion.ocupado, modifier = Modifier.weight(1f)) { Text("Eliminar") } }
                Text("Crear recurso", style = MaterialTheme.typography.titleMedium)
                listOf("MATERIAL", "ACTIVIDAD", "PRUEBA").forEach { tipo -> FilledTonalButton(onClick = { crear(tipo) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text("Crear ${etiquetaTipo(tipo).lowercase()}") } }
            }
            EstadoAccion(accion)
            Text("Recursos educativos · orden de subida", style = MaterialTheme.typography.titleLarge)
            FiltroTipo(filtro, { filtro = it }, incluirUnidad = false)
            val visibles = datos.recursos.filter { filtro == "TODOS" || it.tipo == filtro }
            if (visibles.isEmpty()) Text("No hay recursos en esta sección.")
            visibles.forEach { r ->
                val p = datos.progreso?.recursos?.firstOrNull { it.recurso.id == r.id && it.recurso.tipo == r.tipo }
                TarjetaAcademica(r.titulo, "${etiquetaTipo(r.tipo)}${if (docente) " · ${etiquetaEstado(r.estado)}" else ""}", abrir = { abrir(r, p?.completado == true) }) {
                    r.nombreArchivo?.let { Text(it) }; p?.let { BarraRecurso(it) }
                }
            }
            OutlinedButton(onClick = actualizar, modifier = Modifier.fillMaxWidth()) { Text("Actualizar") }
        }
        if (confirmar) ConfirmarAcademico("Solicitar eliminación", "La unidad seguirá publicada hasta que UTP apruebe. Se conservará el historial.", { confirmar = false }) { accion.ejecutar { apiAcademica.solicitarEliminar("UNIDAD", u.id); volver() } }
    }
}

@Composable internal fun FiltroTipo(actual: String, cambiar: (String) -> Unit, incluirUnidad: Boolean = true) {
    val tipos = listOf("TODOS") + (if (incluirUnidad) listOf("UNIDAD") else emptyList()) + listOf("MATERIAL", "ACTIVIDAD", "PRUEBA")
    tipos.chunked(2).forEach { fila -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        fila.forEach { t -> FilterChip(selected = actual == t, onClick = { cambiar(t) }, label = { Text(if (t == "TODOS") "Todos" else etiquetaTipo(t)) }, modifier = Modifier.weight(1f)) }
        if (fila.size == 1) Spacer(Modifier.weight(1f))
    } }
}

@Composable private fun FormularioUnidad(a: AsignaturaApi, numeroInicial: Int, original: UnidadApi?, volver: () -> Unit) {
    var numero by remember { mutableStateOf(numeroInicial.toString()) }; var titulo by remember { mutableStateOf(original?.titulo.orEmpty()) }; var objetivo by remember { mutableStateOf(original?.objetivo.orEmpty()) }; var descripcion by remember { mutableStateOf(original?.descripcion.orEmpty()) }
    val accion = recordarAccion()
    ColumnaAcademica {
        CabeceraAcademica(if (original == null) "Crear unidad" else "Solicitar edición", a.nombre, volver)
        if (original == null) CampoAcademico("Número de unidad", numero, { numero = it.filter(Char::isDigit).take(6) }) else Text("Unidad $numeroInicial")
        CampoAcademico("Título", titulo, { titulo = it })
        CampoAcademico("Objetivo de aprendizaje", objetivo, { objetivo = it }, 3)
        CampoAcademico("Descripción (opcional)", descripcion, { descripcion = it }, 3)
        Text("La solicitud será revisada por UTP antes de publicarse.")
        EstadoAccion(accion)
        Button(onClick = { accion.ejecutar {
            if (original == null) apiAcademica.crearUnidad(NuevaUnidadApi(a.id, numero.toIntOrNull() ?: 0, titulo.trim(), objetivo.trim(), descripcion)) else apiAcademica.editarUnidad(original.id, CambioUnidadApi(titulo.trim(), objetivo.trim(), descripcion)); volver()
        } }, enabled = !accion.ocupado && titulo.isNotBlank() && titulo.length <= 255 && objetivo.isNotBlank() && objetivo.length <= 2000 && descripcion.length <= 5000 && (numero.toIntOrNull() ?: 0) > 0, modifier = Modifier.fillMaxWidth()) { Text("Enviar a UTP") }
    }
}

@Composable private fun DetalleMaterialEstudiante(r: RecursoApi, completado: Boolean, volver: () -> Unit) {
    val accion = recordarAccion()
    var revisado by remember(r.id) { mutableStateOf(completado) }
    ColumnaAcademica {
        CabeceraAcademica(r.titulo, r.asignatura, volver)
        TarjetaAcademica("Material educativo") { Text(r.descripcion.orEmpty()) }
        r.nombreArchivo?.let { nombre -> DescargarAcademico(nombre) { apiAcademica.descargarMaterial("estudiante", r.id) } }
        EstadoAccion(accion)
        Button(onClick = { accion.ejecutar { apiAcademica.marcarRevisado(r.id); revisado = true } }, enabled = !accion.ocupado && !revisado, modifier = Modifier.fillMaxWidth()) { Text(if (revisado) "Material revisado" else "Marcar como revisado") }
        Text("Marca el material cuando hayas terminado de estudiarlo.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable private fun SolicitudesDocente(volver: () -> Unit) {
    CargarAcademico("solicitudes", { apiAcademica.solicitudes("docente") }) { datos, actualizar ->
        ColumnaAcademica { CabeceraAcademica("Solicitudes de cambio", "Ediciones y eliminaciones", volver); if (datos.isEmpty()) Text("No hay solicitudes registradas."); datos.forEach { s -> TarjetaAcademica("${s.accion} · ${etiquetaTipo(s.tipo)}", "${s.unidad.asignatura.nombre} · Unidad ${s.unidad.numero}") { Text(etiquetaEstado(s.estado)); s.titulo?.let { Text(it) }; s.observaciones?.let { Text("UTP: $it") } } }; OutlinedButton(onClick = actualizar) { Text("Actualizar") } }
    }
}

@Composable private fun DetalleDocenteAcademico(r: RecursoApi, u: UnidadApi, volver: () -> Unit, editar: () -> Unit, abrirAlumno: (EstudianteApi) -> Unit) {
    val accion = recordarAccion()
    var confirmar by remember { mutableStateOf(false) }; var limite by remember { mutableStateOf((r.maxIntentos ?: 3).toString()) }; var aviso by remember { mutableStateOf("") }
    CargarAcademico(r.tipo to r.id, {
        val lista = if (r.estado == "AUTORIZADO") apiAcademica.seguimiento(r.tipo, r.id) else emptyList()
        val alumnos = if (lista.isNotEmpty()) apiAcademica.estudiantes() else emptyList()
        lista to alumnos
    }) { (lista, alumnos), actualizar ->
        ColumnaAcademica {
            CabeceraAcademica(r.titulo, "${r.asignatura} · Unidad ${u.numero} · ${etiquetaTipo(r.tipo)}", volver)
            Text(etiquetaEstado(r.estado)); if (!r.descripcion.isNullOrBlank()) Text(r.descripcion)
            if (r.tipo == "MATERIAL") r.nombreArchivo?.let { nombre -> DescargarAcademico(nombre) { apiAcademica.descargarMaterial("docente", r.id) } }
            if (r.tipo != "MATERIAL") VistaPreguntas(r, "docente")
            if (r.estado == "AUTORIZADO") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedButton(onClick = editar, modifier = Modifier.weight(1f)) { Text("Editar") }; OutlinedButton(onClick = { confirmar = true }, modifier = Modifier.weight(1f), enabled = !accion.ocupado) { Text("Eliminar") } }
                if (r.tipo != "MATERIAL") {
                    CampoAcademico("Máximo de intentos (1–20)", limite, { limite = it.filter(Char::isDigit).take(2) })
                    OutlinedButton(onClick = { accion.ejecutar { val n = limite.toInt(); if (r.tipo == "ACTIVIDAD") apiAcademica.configurarIntentos(r.id, ConfigurarIntentos(n)) else apiAcademica.configurarPrueba(r.id, LimitePrueba(n)); aviso = "Límite actualizado."; actualizar() } }, enabled = !accion.ocupado && (limite.toIntOrNull() ?: 0) in 1..20) { Text("Guardar límite de intentos") }
                }
                Text("Seguimiento de estudiantes", style = MaterialTheme.typography.titleLarge)
                BarraAvance(AvanceApi(lista.count { it.avance.completado }, lista.size, if (lista.isEmpty()) 0 else (100.0 * lista.count { it.avance.completado } / lista.size).toInt()))
                if (lista.isEmpty()) Text("No hay estudiantes registrados.")
                lista.forEach { s -> val alumno = alumnos.firstOrNull { it.usuario == s.estudiante }; TarjetaAcademica(s.estudiante, abrir = alumno?.let { e -> { abrirAlumno(e) } }) { BarraRecurso(s.avance) } }
            }
            EstadoAccion(accion); if (aviso.isNotBlank()) Text(aviso); OutlinedButton(onClick = actualizar) { Text("Actualizar") }
        }
        if (confirmar) ConfirmarAcademico("Solicitar eliminación", "El recurso quedará disponible hasta que UTP autorice.", { confirmar = false }) { accion.ejecutar { apiAcademica.solicitarEliminar(r.tipo, r.id); volver() } }
    }
}

internal data class PreguntaBorrador(val pregunta: String = "", val a: String = "", val b: String = "", val c: String = "", val d: String = "", val correcta: String = "") {
    fun valida() = listOf(pregunta,a,b,c,d).all { it.isNotBlank() && it.length <= 1000 } && correcta in listOf("A","B","C","D")
    fun api() = NuevaPreguntaPrueba(pregunta,a,b,c,d,correcta)
}

@Composable internal fun EditorPregunta(p: PreguntaBorrador, cambiar: (PreguntaBorrador) -> Unit, numero: Int) {
    Text("Pregunta $numero", style = MaterialTheme.typography.titleMedium)
    CampoAcademico("Enunciado", p.pregunta, { cambiar(p.copy(pregunta = it)) }, 2)
    CampoAcademico("Alternativa A", p.a, { cambiar(p.copy(a = it)) }); CampoAcademico("Alternativa B", p.b, { cambiar(p.copy(b = it)) }); CampoAcademico("Alternativa C", p.c, { cambiar(p.copy(c = it)) }); CampoAcademico("Alternativa D", p.d, { cambiar(p.copy(d = it)) })
    Text("Respuesta correcta")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("A","B","C","D").forEach { l -> FilterChip(selected = p.correcta == l, onClick = { cambiar(p.copy(correcta = l)) }, label = { Text(l) }) } }
}

private data class DatosEditor(val titulo: String = "", val objetivo: String = "", val descripcion: String = "", val preguntas: List<PreguntaBorrador> = emptyList(), val limite: Int = 3)
@Composable private fun FormularioRecurso(u: UnidadApi, tipo: String, original: RecursoApi?, volver: () -> Unit) {
    CargarAcademico(original?.id to tipo, {
        when {
            original == null -> DatosEditor(objetivo = u.objetivo, preguntas = List(if (tipo == "PRUEBA") 2 else if (tipo == "ACTIVIDAD") 1 else 0) { PreguntaBorrador() })
            tipo == "ACTIVIDAD" -> { val c = apiAcademica.obtenerContenidos().first { it.id == original.id }; DatosEditor(c.titulo,c.objetivo,c.descripcion,listOf(PreguntaBorrador(c.pregunta,c.alternativaA,c.alternativaB,c.alternativaC,c.alternativaD)),c.maxIntentos) }
            tipo == "PRUEBA" -> { val p = apiAcademica.detallePruebaDocente(original.id); DatosEditor(p.prueba.titulo,p.prueba.objetivo,"",p.preguntas.map { PreguntaBorrador(it.pregunta,it.alternativaA,it.alternativaB,it.alternativaC,it.alternativaD,it.respuestaCorrecta.orEmpty()) },p.prueba.maxIntentos) }
            else -> DatosEditor(original.titulo,u.objetivo,original.descripcion.orEmpty())
        }
    }) { datos, _ -> FormularioRecursoCampos(u,tipo,original,datos,volver) }
}

@Composable private fun FormularioRecursoCampos(u: UnidadApi, tipo: String, original: RecursoApi?, datos: DatosEditor, volver: () -> Unit) {
    val accion = recordarAccion(); val context = LocalContext.current
    var titulo by remember { mutableStateOf(datos.titulo) }; var objetivo by remember { mutableStateOf(datos.objetivo) }; var descripcion by remember { mutableStateOf(datos.descripcion) }; var limite by remember { mutableStateOf(datos.limite.toString()) }
    var preguntas by remember { mutableStateOf(datos.preguntas) }; var uri by remember { mutableStateOf<Uri?>(null) }; var nombre by remember { mutableStateOf("") }
    var errorArchivo by remember { mutableStateOf("") }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { elegido ->
        if (elegido != null) {
            val elegidoNombre = runCatching { context.contentResolver.query(elegido,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use { if(it.moveToFirst()) it.getString(0) else null } }.getOrNull().orEmpty()
            if (elegidoNombre.substringAfterLast('.', "").lowercase() in setOf("doc", "docx", "pdf", "txt")) {
                uri = elegido; nombre = elegidoNombre; errorArchivo = ""
            } else errorArchivo = "Selecciona un archivo Word, PDF o TXT."
        }
    }
    ColumnaAcademica {
        CabeceraAcademica("${if (original == null) "Crear" else "Solicitar edición de"} ${etiquetaTipo(tipo).lowercase()}", "${u.asignatura.nombre} · Unidad ${u.numero}", volver)
        CampoAcademico("Título", titulo, { titulo = it })
        if (tipo != "MATERIAL") CampoAcademico("Objetivo", objetivo, { objetivo = it }, 2)
        if (tipo != "PRUEBA") CampoAcademico("Descripción o contenido de texto", descripcion, { descripcion = it }, 3)
        if (tipo == "MATERIAL") {
            OutlinedButton(onClick = { selector.launch("*/*") }, modifier = Modifier.fillMaxWidth()) { Text("Adjuntar Word, PDF o TXT (hasta 10 MB)") }
            if (errorArchivo.isNotBlank()) Text(errorArchivo, color = MaterialTheme.colorScheme.error)
            if (uri != null) { Text(nombre); TextButton(onClick = { uri = null; nombre = "" }) { Text("Quitar nuevo archivo") } }
            else original?.nombreArchivo?.let { Text("Se conservará: $it") }
        } else {
            if (tipo == "ACTIVIDAD" && original != null) Text("Selecciona nuevamente la alternativa correcta.", color = MaterialTheme.colorScheme.primary)
            preguntas.forEachIndexed { i,p -> key(i) { EditorPregunta(p, { nuevo -> preguntas = preguntas.mapIndexed { j, v -> if(j == i) nuevo else v } }, i+1); if (tipo == "PRUEBA" && preguntas.size > 2) TextButton(onClick = { preguntas = preguntas.filterIndexed { j,_ -> i != j } }) { Text("Quitar pregunta") }; HorizontalDivider() } }
            if (tipo == "PRUEBA") { OutlinedButton(onClick = { preguntas = preguntas + PreguntaBorrador() }, enabled = preguntas.size < 30) { Text("Añadir pregunta") }; CampoAcademico("Intentos permitidos (1–20)", limite, { limite = it.filter(Char::isDigit).take(2) }) }
        }
        val valido = titulo.isNotBlank() && titulo.length <= 255 && when(tipo) {
            "MATERIAL" -> descripcion.length <= 5000 && (descripcion.isNotBlank() || uri != null || original?.nombreArchivo != null)
            "ACTIVIDAD" -> objetivo.isNotBlank() && objetivo.length <= 255 && descripcion.isNotBlank() && descripcion.length <= 5000 && preguntas.size == 1 && preguntas.all { it.valida() && listOf(it.a,it.b,it.c,it.d).all { x -> x.length <= 255 } }
            else -> objetivo.isNotBlank() && objetivo.length <= 1000 && preguntas.size in 2..30 && preguntas.all { it.valida() } && (limite.toIntOrNull() ?: 0) in 1..20
        }
        Text("El recurso quedará pendiente de autorización de UTP.")
        EstadoAccion(accion)
        Button(enabled = valido && !accion.ocupado, modifier = Modifier.fillMaxWidth(), onClick = { accion.ejecutar {
            when(tipo) {
                "MATERIAL" -> { val archivo = archivoParaEnviar(context, uri); if (original == null) apiAcademica.crearMaterial(u.id,parteTexto(titulo),parteTexto(descripcion),archivo) else apiAcademica.editarMaterial(original.id,parteTexto(titulo),parteTexto(descripcion),archivo) }
                "ACTIVIDAD" -> { val p = preguntas.first(); val d = NuevoContenido(u.asignatura.nombre,objetivo,titulo,descripcion,p.pregunta,p.a,p.b,p.c,p.d,p.correcta,u.id); if (original == null) apiAcademica.crearContenido(d) else apiAcademica.editarActividad(original.id,d) }
                "PRUEBA" -> { val d = NuevaPruebaFinal(u.asignatura.nombre,titulo,objetivo,limite.toInt(),preguntas.map { it.api() },u.id); if (original == null) apiAcademica.crearPrueba(d) else apiAcademica.editarPrueba(original.id,d) }
            }; volver()
        } }) { Text("Enviar a UTP") }
        OutlinedButton(onClick = volver, enabled = !accion.ocupado, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

@Composable internal fun VistaPreguntas(r: RecursoApi, rol: String) {
    // Standalone compact preview inside a scrolling parent; no nested scroll container.
    var detalle by remember(r.tipo, r.id, rol) { mutableStateOf<List<PreguntaBorrador>?>(null) }; var error by remember { mutableStateOf("") }
    LaunchedEffect(r.tipo, r.id, rol) {
        try {
            detalle = if (r.tipo == "PRUEBA") {
                val d = if(rol == "utp") apiAcademica.detallePruebaUtp(r.id) else apiAcademica.detallePruebaDocente(r.id)
                d.preguntas.map { PreguntaBorrador(it.pregunta,it.alternativaA,it.alternativaB,it.alternativaC,it.alternativaD,it.respuestaCorrecta.orEmpty()) }
            } else if (rol == "utp") { val d = apiAcademica.revisarContenido(r.id); val c=d.contenido; listOf(PreguntaBorrador(c.pregunta,c.alternativaA,c.alternativaB,c.alternativaC,c.alternativaD,d.respuestaCorrecta)) }
            else { val c=apiAcademica.obtenerContenidos().first { it.id == r.id }; listOf(PreguntaBorrador(c.pregunta,c.alternativaA,c.alternativaB,c.alternativaC,c.alternativaD)) }
        } catch(e: CancellationException) { throw e } catch(e: Exception) { error = mensajeAcademico(e) }
    }
    if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error)
    else if(detalle == null) LinearProgressIndicator(Modifier.fillMaxWidth())
    else detalle.orEmpty().forEachIndexed { i,p -> TarjetaAcademica("${i+1}. ${p.pregunta}") { Text("A. ${p.a}"); Text("B. ${p.b}"); Text("C. ${p.c}"); Text("D. ${p.d}"); if(p.correcta.isNotBlank()) Text("Correcta: ${p.correcta}",color=MaterialTheme.colorScheme.primary) } }
}

@Composable fun PantallaInformesAcademicos() {
    var alumno by remember { mutableStateOf<EstudianteApi?>(null) }; var anteriores by remember { mutableStateOf(false) }; var buscar by remember { mutableStateOf("") }
    val seleccionado = alumno
    BackHandler(enabled = seleccionado != null || anteriores) { alumno = null; anteriores = false }
    when {
        anteriores -> Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = { anteriores = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }; Text("Informes pedagógicos") }
            Box(Modifier.weight(1f)) { InformesDocenteNuevo() }
        }
        seleccionado != null -> key(seleccionado.id) { PerfilProgresoAcademico(seleccionado) { alumno = null } }
        else -> CargarAcademico("estudiantes", { apiAcademica.estudiantes() }) { lista, actualizar ->
            ColumnaAcademica {
                CabeceraAcademica("Informes académicos", "Selecciona un estudiante para consultar su avance.")
                TarjetaAcademica("Validar y descargar informes", "Accede a los informes pedagógicos de actividades y pruebas.", abrir = { anteriores = true })
                CampoAcademico("Buscar estudiante", buscar, { buscar = it })
                val visibles = lista.filter { it.usuario.contains(buscar.trim(), ignoreCase = true) }
                if(visibles.isEmpty()) Text("No hay estudiantes para mostrar.")
                visibles.forEach { e -> TarjetaAcademica(e.usuario, "6.º básico · Ver progreso", abrir = { alumno = e }) }
                OutlinedButton(onClick = actualizar) { Text("Actualizar") }
            }
        }
    }
}

@Composable internal fun PerfilProgresoAcademico(e: EstudianteApi, cerrar: () -> Unit) {
    var asignaturaId by remember(e.id) { mutableStateOf<Long?>(null) }; var unidadId by remember(e.id) { mutableStateOf<Long?>(null) }; var recurso by remember(e.id) { mutableStateOf<AvanceRecursoApi?>(null) }
    fun volver() { if (recurso != null) recurso = null else if (unidadId != null) unidadId = null else if (asignaturaId != null) asignaturaId = null else cerrar() }
    BackHandler { volver() }
    val r = recurso
    if (r != null) { HistorialAcademico(e,r) { volver() }; return }
    CargarAcademico(e.id, { apiAcademica.progresoEstudiante(e.id) }) { materias, actualizar ->
        val a = materias.firstOrNull { it.asignatura.id == asignaturaId }; val u = a?.unidades?.firstOrNull { it.unidad.id == unidadId }
        ColumnaAcademica {
            CabeceraAcademica(u?.unidad?.titulo ?: a?.asignatura?.nombre ?: e.usuario, if(a == null) "Perfil académico · 6.º básico" else e.usuario, { volver() })
            when {
                u != null -> {
                    TarjetaAcademica("Progreso de la unidad") { BarraAvance(u.avance); Text(u.unidad.objetivo) }
                    if (u.recursos.isEmpty()) Text("No hay recursos autorizados.")
                    u.recursos.forEach { x -> TarjetaAcademica(x.recurso.titulo, etiquetaTipo(x.recurso.tipo), abrir = { recurso = x }) { BarraRecurso(x) } }
                }
                a != null -> {
                    TarjetaAcademica("Progreso general del ramo") { BarraAvance(a.avance) }
                    a.unidades.forEach { x -> TarjetaAcademica("Unidad ${x.unidad.numero} · ${x.unidad.titulo}", abrir = { unidadId = x.unidad.id }) { BarraAvance(x.avance) } }
                }
                else -> {
                    val completados = materias.sumOf { it.avance.completados }; val total = materias.sumOf { it.avance.total }
                    TarjetaAcademica("Progreso académico general") { BarraAvance(AvanceApi(completados,total,if(total == 0) 0 else kotlin.math.round(100f*completados/total).toInt())) }
                    materias.forEach { x -> TarjetaAcademica(x.asignatura.nombre, abrir = { asignaturaId = x.asignatura.id }) { BarraAvance(x.avance) } }
                }
            }
            OutlinedButton(onClick = actualizar) { Text("Actualizar") }
        }
    }
}

@Composable private fun HistorialAcademico(e: EstudianteApi, a: AvanceRecursoApi, volver: () -> Unit) {
    val r = a.recurso
    var detalleId by remember(r.id, r.tipo) { mutableStateOf<Long?>(null) }
    val accion = recordarAccion()
    BackHandler(enabled = detalleId != null) { detalleId = null }
    if (r.tipo == "MATERIAL") {
        ColumnaAcademica { CabeceraAcademica(r.titulo,e.usuario,volver); Text(r.descripcion.orEmpty()); TarjetaAcademica("Estado de revisión") { BarraRecurso(a) }; r.nombreArchivo?.let { n -> DescargarAcademico(n) { apiAcademica.descargarMaterial("docente",r.id) } } }; return
    }
    val id = detalleId
    if (r.tipo == "PRUEBA" && id != null) {
        CargarAcademico(id, { apiAcademica.detalleInformePrueba(id) }) { d, actualizar ->
            ColumnaAcademica { CabeceraAcademica("Intento ${d.intento.intento}", e.usuario, { detalleId = null }); Text("Rendimiento: ${d.intento.rendimiento}% · ${d.intento.estado}"); d.respuestas.forEach { x -> TarjetaAcademica("${x.orden}. ${x.pregunta}") { Text("Respuesta: ${x.respuesta}"); Text("Correcta: ${x.respuestaCorrecta.orEmpty()}"); Text(if (x.correcta) "Acierto" else "Error") } }; EstadoAccion(accion); if (d.intento.estado != "VALIDADO") Button(onClick = { accion.ejecutar { apiAcademica.validarInformePrueba(id); actualizar() } },enabled = !accion.ocupado) { Text("Validar informe") } else DescargarAcademico("prueba-informe-$id.txt") { apiAcademica.descargarInformePrueba(id) } }
        }; return
    }
    if (r.tipo == "ACTIVIDAD") CargarAcademico(r.id, { apiAcademica.consultarInformes().filter { it.estudiante == e.usuario && it.contenidoId == r.id }.sortedByDescending { it.intento } }) { lista, actualizar ->
        ColumnaAcademica { CabeceraAcademica(r.titulo,e.usuario,volver); TarjetaAcademica("Avance del recurso") { BarraRecurso(a) }; Text("Historial de intentos",style=MaterialTheme.typography.titleLarge); if(lista.isEmpty()) Text("No hay intentos registrados."); lista.forEach { x -> TarjetaAcademica("Intento ${x.intento}", "${x.rendimiento}% · ${x.estado}") { Text("Respuesta: ${x.respuesta}"); Text("Aciertos: ${x.correctas} · Errores: ${x.incorrectas}"); Text("Fortaleza: ${x.fortaleza}"); Text("Refuerzo: ${x.reforzar}"); if (x.estado != "VALIDADO") OutlinedButton(onClick = { accion.ejecutar { apiAcademica.validarInforme(x.id); actualizar() } },enabled = !accion.ocupado) { Text("Validar informe") } else DescargarAcademico("informe-${x.id}.txt") { apiAcademica.descargarInforme(x.id) } } }; EstadoAccion(accion) }
    } else CargarAcademico(r.id, { apiAcademica.informesPruebas().filter { it.estudiante == e.usuario && it.pruebaId == r.id }.sortedByDescending { it.intento } }) { lista, _ ->
        ColumnaAcademica { CabeceraAcademica(r.titulo,e.usuario,volver); TarjetaAcademica("Avance del recurso") { BarraRecurso(a) }; Text("Historial de intentos",style=MaterialTheme.typography.titleLarge); if(lista.isEmpty()) Text("No hay intentos registrados."); lista.forEach { x -> TarjetaAcademica("Intento ${x.intento}","${x.rendimiento}% · ${x.estado}",abrir={ detalleId=x.id }) { Text("Aciertos: ${x.correctas} · Errores: ${x.incorrectas}") } } }
    }
}

private data class BandejaUtp(val unidades: List<UnidadApi>, val recursos: List<RecursoApi>, val solicitudes: List<SolicitudCambioApi>)
private sealed interface DetalleUtp {
    data class Unidad(val u: UnidadApi) : DetalleUtp
    data class Recurso(val r: RecursoApi) : DetalleUtp
    data class Solicitud(val s: SolicitudCambioApi) : DetalleUtp
}

@Composable fun PantallaUtpAcademica() {
    var tipo by remember { mutableStateOf("TODOS") }; var estado by remember { mutableStateOf("PENDIENTE") }; var asignatura by remember { mutableStateOf("TODAS") }; var unidad by remember { mutableStateOf<Long?>(null) }; var detalle by remember { mutableStateOf<DetalleUtp?>(null) }
    val d = detalle
    BackHandler(enabled = d != null) { detalle = null }
    if(d != null) { key(d) { when(d) { is DetalleUtp.Unidad -> RevisarUnidadUtp(d.u) { detalle = null }; is DetalleUtp.Recurso -> RevisarRecursoUtp(d.r) { detalle = null }; is DetalleUtp.Solicitud -> RevisarSolicitudUtp(d.s) { detalle = null } } }; return }
    CargarAcademico("utp", { BandejaUtp(apiAcademica.unidadesUtp(),apiAcademica.recursosUtp(),apiAcademica.solicitudes("utp")) }) { datos, actualizar ->
        ColumnaAcademica {
            CabeceraAcademica("Gestión académica", "Revisión y autorización UTP")
            val pendientes = datos.unidades.count { it.estado == "PENDIENTE" } + datos.recursos.count { it.estado == "PENDIENTE" } + datos.solicitudes.count { it.estado == "PENDIENTE" }
            TarjetaAcademica("$pendientes solicitudes pendientes", "Creaciones, ediciones y eliminaciones")
            FiltroTipo(tipo, { tipo = it; unidad = null })
            listOf("PENDIENTE","AUTORIZADO","RECHAZADO","TODOS").chunked(2).forEach { fila -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) { fila.forEach { s -> FilterChip(selected=estado==s,onClick={estado=s},label={Text(if(s=="TODOS") "Todos los estados" else etiquetaEstado(s))},modifier=Modifier.weight(1f)) } } }
            var menuAs by remember { mutableStateOf(false) }
            Box { OutlinedButton(onClick={menuAs=true},modifier=Modifier.fillMaxWidth()) { Text(if(asignatura=="TODAS") "Todas las asignaturas" else asignatura); Icon(Icons.Filled.ArrowDropDown,null) }; DropdownMenu(expanded=menuAs,onDismissRequest={menuAs=false}) { (listOf("TODAS") + datos.unidades.map { it.asignatura.nombre }.distinct()).forEach { x -> DropdownMenuItem(text={Text(if(x=="TODAS") "Todas las asignaturas" else x)},onClick={asignatura=x;unidad=null;menuAs=false}) } } }
            if(tipo!="UNIDAD") {
                var menuU by remember { mutableStateOf(false) }
                Box { OutlinedButton(onClick={menuU=true},modifier=Modifier.fillMaxWidth()) { Text(datos.unidades.firstOrNull { it.id==unidad }?.let { "Unidad ${it.numero} · ${it.titulo}" } ?: "Todas las unidades"); Icon(Icons.Filled.ArrowDropDown,null) }; DropdownMenu(expanded=menuU,onDismissRequest={menuU=false}) { DropdownMenuItem(text={Text("Todas las unidades")},onClick={unidad=null;menuU=false}); datos.unidades.filter { asignatura=="TODAS"||it.asignatura.nombre==asignatura }.forEach { x -> DropdownMenuItem(text={Text("${x.asignatura.codigo} · Unidad ${x.numero} · ${x.titulo}")},onClick={unidad=x.id;menuU=false}) } } }
            }
            fun coincide(t:String,s:String,a:String,u:Long):Boolean = (tipo=="TODOS"||t==tipo)&&(estado=="TODOS"||s==estado)&&(asignatura=="TODAS"||a==asignatura)&&(unidad==null||u==unidad)
            val us=datos.unidades.filter { coincide("UNIDAD",it.estado,it.asignatura.nombre,it.id) }
            val rs=datos.recursos.filter { coincide(it.tipo,it.estado,it.asignatura,it.unidadId) }
            val ss=datos.solicitudes.filter { coincide(it.tipo,it.estado,it.unidad.asignatura.nombre,it.unidad.id) }
            if(us.isEmpty()&&rs.isEmpty()&&ss.isEmpty()) Text("No hay solicitudes para estos filtros.")
            if(us.isNotEmpty()) Text("Unidades",style=MaterialTheme.typography.titleLarge)
            us.forEach { u -> TarjetaAcademica(u.titulo,"${u.asignatura.nombre} · Unidad ${u.numero}",abrir={detalle=DetalleUtp.Unidad(u)}) { Text("Creación · ${etiquetaEstado(u.estado)}"); Text("Docente: ${u.creador.orEmpty()}") } }
            if(rs.isNotEmpty()) Text("Recursos",style=MaterialTheme.typography.titleLarge)
            rs.forEach { r -> val u=datos.unidades.firstOrNull{it.id==r.unidadId}; TarjetaAcademica(r.titulo,"${r.asignatura} · Unidad ${u?.numero ?: r.unidadId} · ${u?.titulo.orEmpty()}",abrir={detalle=DetalleUtp.Recurso(r)}) { Text("Creación · ${etiquetaTipo(r.tipo)} · ${etiquetaEstado(r.estado)}") } }
            if(ss.isNotEmpty()) Text("Solicitudes de cambio",style=MaterialTheme.typography.titleLarge)
            ss.forEach { s -> val original=datos.recursos.firstOrNull { it.tipo==s.tipo&&it.id==s.recursoId }; TarjetaAcademica(s.titulo ?: original?.titulo ?: if(s.tipo=="UNIDAD") s.unidad.titulo else "${etiquetaTipo(s.tipo)} #${s.recursoId}","${s.unidad.asignatura.nombre} · Unidad ${s.unidad.numero} · ${s.unidad.titulo}",abrir={detalle=DetalleUtp.Solicitud(s)}) { Text("${s.accion} · ${etiquetaTipo(s.tipo)} · ${etiquetaEstado(s.estado)}"); Text("Docente: ${s.creador.orEmpty()}") } }
            OutlinedButton(onClick=actualizar,modifier=Modifier.fillMaxWidth()) { Text("Actualizar") }
        }
    }
}

@Composable private fun ControlesRevision(estado: String, aprobar: suspend () -> Unit, rechazar: suspend (String) -> Unit, volver: () -> Unit) {
    val accion=recordarAccion(); var confirmar by remember { mutableStateOf(false) }; var rechazo by remember { mutableStateOf(false) }; var motivo by remember { mutableStateOf("") }
    EstadoAccion(accion)
    if(estado!="PENDIENTE") { Text("Estado: ${etiquetaEstado(estado)}"); return }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Button(onClick={confirmar=true},enabled=!accion.ocupado,modifier=Modifier.weight(1f)) { Text("Autorizar") }
        OutlinedButton(onClick={rechazo=true},enabled=!accion.ocupado,modifier=Modifier.weight(1f)) { Text("Rechazar") }
    }
    if(confirmar) ConfirmarAcademico("Autorizar solicitud","Confirma la publicación o el cambio solicitado.",{confirmar=false}) { accion.ejecutar { aprobar(); volver() } }
    if(rechazo) AlertDialog(onDismissRequest={rechazo=false},title={Text("Rechazar solicitud")},text={CampoAcademico("Motivo del rechazo",motivo,{motivo=it},3)},confirmButton={TextButton(enabled=motivo.isNotBlank()&&motivo.length<=2000,onClick={rechazo=false;accion.ejecutar{rechazar(motivo.trim());volver()}}){Text("Rechazar")}},dismissButton={TextButton(onClick={rechazo=false}){Text("Cancelar")}})
}

@Composable private fun RevisarUnidadUtp(u: UnidadApi, volver: () -> Unit) {
    ColumnaAcademica { CabeceraAcademica("Revisar unidad","${u.asignatura.nombre} · Unidad ${u.numero}",volver); TarjetaAcademica(u.titulo,"Docente: ${u.creador.orEmpty()}") { Text("Objetivo: ${u.objetivo}"); Text(u.descripcion.orEmpty()); u.observaciones?.let {Text("Observación: $it")} }; ControlesRevision(u.estado,{apiAcademica.aprobarUnidad(u.id);Unit},{apiAcademica.rechazarUnidad(u.id,RevisionApi(it));Unit},volver) }
}

@Composable private fun ContenidoRevision(r: RecursoApi, etiqueta: String) {
    TarjetaAcademica(etiqueta,"${etiquetaTipo(r.tipo)} · ${etiquetaEstado(r.estado)}") { Text(r.titulo,style=MaterialTheme.typography.titleMedium); Text(r.descripcion.orEmpty()) }
    if(r.tipo=="MATERIAL") r.nombreArchivo?.let { n -> DescargarAcademico(n) { apiAcademica.descargarMaterial("utp",r.id) } } else VistaPreguntas(r,"utp")
}

@Composable private fun RevisarRecursoUtp(r: RecursoApi, volver: () -> Unit) {
    CargarAcademico(r.unidadId, {apiAcademica.unidad("utp",r.unidadId)}) { u,_ ->
        ColumnaAcademica { CabeceraAcademica("Revisar ${etiquetaTipo(r.tipo).lowercase()}","${u.asignatura.nombre} · Unidad ${u.numero} · ${u.titulo}",volver); ContenidoRevision(r,"Recurso solicitado"); ControlesRevision(r.estado,{apiAcademica.aprobarRecurso(r.tipo,r.id);Unit},{apiAcademica.rechazarRecurso(r.tipo,r.id,RevisionApi(it));Unit},volver) }
    }
}

@Composable private fun RevisarSolicitudUtp(s: SolicitudCambioApi, volver: () -> Unit) {
    CargarAcademico(s.id, {apiAcademica.detalleSolicitud(s.id)}) { json,_ ->
        val gson = remember { com.google.gson.Gson() }
        val original=remember(json) { if(s.tipo=="UNIDAD") null else gson.fromJson(json.get("original"),RecursoApi::class.java) }
        val propuesta=remember(json) { json.get("propuesta")?.takeUnless { it.isJsonNull }?.let { gson.fromJson(it,RecursoApi::class.java) } }
        ColumnaAcademica {
            CabeceraAcademica("${s.accion} · ${etiquetaTipo(s.tipo)}","${s.unidad.asignatura.nombre} · Unidad ${s.unidad.numero} · ${s.unidad.titulo}",volver)
            Text("Docente: ${s.creador.orEmpty()}")
            if(s.tipo=="UNIDAD") { TarjetaAcademica("Versión actual") { Text(s.unidad.titulo); Text(s.unidad.objetivo); Text(s.unidad.descripcion.orEmpty()) }; if(s.accion=="EDITAR") TarjetaAcademica("Versión propuesta") { Text(s.titulo.orEmpty()); Text(s.objetivo.orEmpty()); Text(s.descripcion.orEmpty()) } }
            else { original?.let { ContenidoRevision(it,"Versión original") }; propuesta?.let { HorizontalDivider(); ContenidoRevision(it,"Versión propuesta") } }
            if(s.accion=="ELIMINAR") Text("La autorización archivará el recurso y conservará los resultados históricos.")
            s.observaciones?.let {Text("Observación UTP: $it")}
            ControlesRevision(s.estado,{apiAcademica.aprobarSolicitud(s.id);Unit},{apiAcademica.rechazarSolicitud(s.id,RevisionApi(it));Unit},volver)
        }
    }
}
