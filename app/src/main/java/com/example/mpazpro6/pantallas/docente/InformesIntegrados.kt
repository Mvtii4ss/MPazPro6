package com.example.mpazpro6.pantallas.docente

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.repositorio.MpazRepository
import com.example.mpazpro6.repositorio.PruebaFinalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class InformeIntegrado(
    val id: Long,
    val grupoId: Long,
    val esPrueba: Boolean,
    val estudiante: String,
    val asignatura: String,
    val titulo: String,
    val objetivo: String,
    val intento: Int,
    val correctas: Int,
    val incorrectas: Int,
    val rendimiento: Int,
    val fortaleza: String,
    val reforzar: String,
    val estado: String,
    val fecha: String,
    val docente: String?,
    val respuesta: String? = null
)

private fun InformeApi.integrar() = InformeIntegrado(
    id = id,
    grupoId = contenidoId,
    esPrueba = false,
    estudiante = estudiante,
    asignatura = asignatura,
    titulo = titulo,
    objetivo = objetivo,
    intento = intento,
    correctas = correctas,
    incorrectas = incorrectas,
    rendimiento = rendimiento,
    fortaleza = fortaleza,
    reforzar = reforzar,
    estado = estado,
    fecha = fecha,
    docente = docente,
    respuesta = respuesta
)

private fun IntentoPruebaApi.integrar() = InformeIntegrado(
    id = id,
    grupoId = pruebaId,
    esPrueba = true,
    estudiante = estudiante,
    asignatura = asignatura,
    titulo = titulo,
    objetivo = objetivo,
    intento = intento,
    correctas = correctas,
    incorrectas = incorrectas,
    rendimiento = rendimiento,
    fortaleza = fortaleza,
    reforzar = reforzar,
    estado = estado,
    fecha = fecha,
    docente = docente
)

@Composable
fun InformesDocenteNuevo() {

    val repo = remember { MpazRepository() }
    val repoPruebas = remember { PruebaFinalRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val scroll = rememberScrollState()

    var informes by remember {
        mutableStateOf<List<InformeIntegrado>>(emptyList())
    }

    var alumno by remember {
        mutableStateOf<String?>(null)
    }

    var materia by remember {
        mutableStateOf<String?>(null)
    }

    var grupo by remember {
        mutableStateOf<Pair<Boolean, Long>?>(null)
    }

    var seleccionado by remember {
        mutableStateOf<InformeIntegrado?>(null)
    }

    var detallePrueba by remember {
        mutableStateOf<DetalleIntentoPrueba?>(null)
    }

    var contenidoActividad by remember {
        mutableStateOf<RevisionContenido?>(null)
    }

    var busqueda by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }

    var pendienteDescarga by remember {
        mutableStateOf<InformeIntegrado?>(null)
    }

    suspend fun cargarDatos() {

        val normales = repo.consultarInformes().map {
            it.integrar()
        }

        val finales = repoPruebas.informes().map {
            it.integrar()
        }

        informes = normales + finales
    }

    fun ejecutar(accion: suspend () -> Unit) {

        if (ocupado) return

        ocupado = true
        mensaje = ""
        error = false

        scope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = "No se pudo completar la solicitud."
                error = true
            } finally {
                ocupado = false
            }
        }
    }

    fun cargar() = ejecutar {
        cargarDatos()
    }

    val descargar =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->

            val informe = pendienteDescarga

            pendienteDescarga = null

            if (uri != null && informe != null) {

                ejecutar {

                    val bytes =
                        if (informe.esPrueba)
                            repoPruebas.descargarInforme(informe.id)
                        else
                            repo.descargarInforme(informe.id)

                    withContext(Dispatchers.IO) {

                        context.contentResolver
                            .openOutputStream(uri)
                            ?.use { archivo ->

                                archivo.write(bytes)

                            } ?: error("No se pudo guardar el archivo")
                    }

                    mensaje = "Informe descargado correctamente."
                }
            }
        }

    fun volver() {

        if (ocupado) return

        mensaje = ""
        error = false

        when {
            seleccionado != null -> {
                seleccionado = null
                detallePrueba = null
                contenidoActividad = null
            }

            grupo != null -> grupo = null
            materia != null -> materia = null
            alumno != null -> alumno = null
        }
    }

    fun abrirInforme(informe: InformeIntegrado) {

        ejecutar {

            detallePrueba = null
            contenidoActividad = null

            if (informe.esPrueba) {

                detallePrueba =
                    repoPruebas.detalleInforme(informe.id)

            } else {

                // El detalle de contenido es complementario.
                // Si no está disponible, el informe sigue siendo visible.

                try {
                    contenidoActividad =
                        repo.revisarContenido(informe.grupoId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    contenidoActividad = null
                }
            }

            seleccionado = informe
        }
    }

    LaunchedEffect(Unit) {
        cargar()
    }

    val nivel = when {
        seleccionado != null -> 4
        grupo != null -> 3
        materia != null -> 2
        alumno != null -> 1
        else -> 0
    }

    LaunchedEffect(nivel) {
        scroll.scrollTo(0)
    }

    BackHandler(enabled = nivel > 0) {
        volver()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        if (nivel > 0) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { volver() },
                    enabled = !ocupado
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }

                Text(
                    when (nivel) {
                        1 -> alumno.orEmpty()
                        2 -> materia.orEmpty()
                        3 -> "Historial de intentos"
                        else -> "Detalle del informe"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        if (ocupado) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (mensaje.isNotBlank()) {
            Text(
                mensaje,
                color =
                    if (error)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
            )
        }

        when (nivel) {

            // NIVEL 1: ESTUDIANTES

            0 -> {

                Text(
                    "Selecciona un estudiante",
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar estudiante") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val estudiantes = informes
                    .groupBy { it.estudiante }
                    .toSortedMap()
                    .filterKeys {
                        it.contains(busqueda, ignoreCase = true)
                    }

                if (estudiantes.isEmpty() && !ocupado) {
                    Text("No hay estudiantes con informes disponibles.")
                }

                estudiantes.forEach { (usuario, registros) ->

                    FilaInformeIntegrado(
                        titulo = usuario,
                        subtitulo =
                            "${registros.size} informes · " +
                                    "${registros.count { it.estado != "VALIDADO" }} pendientes",
                        habilitado = !ocupado
                    ) {
                        alumno = usuario
                    }
                }

                OutlinedButton(
                    onClick = { cargar() },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar informes")
                }
            }

            // NIVEL 2: ASIGNATURAS

            1 -> {

                Text(
                    "Asignaturas",
                    style = MaterialTheme.typography.headlineSmall
                )

                val asignaturas = listOf(
                    "Matemática",
                    "Lenguaje y Comunicación",
                    "Ciencias Naturales",
                    "Historia, Geografía y Ciencias Sociales"
                )

                asignaturas.forEach { nombre ->

                    val registros = informes.filter {
                        it.estudiante == alumno &&
                                it.asignatura == nombre
                    }

                    FilaInformeIntegrado(
                        titulo = nombre,
                        subtitulo = "${registros.size} informes",
                        habilitado = !ocupado
                    ) {
                        materia = nombre
                    }
                }
            }

            // NIVEL 3: ACTIVIDADES Y PRUEBAS FINALES

            2 -> {

                val registros = informes.filter {
                    it.estudiante == alumno &&
                            it.asignatura == materia
                }

                listOf(false, true).forEach { esPrueba ->

                    Text(
                        if (esPrueba)
                            "Pruebas finales"
                        else
                            "Actividades",
                        style = MaterialTheme.typography.titleLarge
                    )

                    val grupos = registros.filter {
                        it.esPrueba == esPrueba
                    }.groupBy { it.grupoId }

                    if (grupos.isEmpty()) {
                        Text("No hay informes en esta categoría.")
                    }

                    grupos.forEach { (id, historial) ->

                        FilaInformeIntegrado(
                            titulo = historial.first().titulo,
                            subtitulo =
                                "${historial.size} intentos · " +
                                        "Mejor resultado: " +
                                        "${historial.maxOf { it.rendimiento }}%",
                            habilitado = !ocupado
                        ) {
                            grupo = esPrueba to id
                        }
                    }

                    HorizontalDivider()
                }
            }

            // NIVEL 4: HISTORIAL

            3 -> {

                val historial = informes.filter {
                    it.estudiante == alumno &&
                            it.asignatura == materia &&
                            (it.esPrueba to it.grupoId) == grupo
                }.sortedByDescending { it.intento }

                historial.firstOrNull()?.let { primero ->

                    Text(
                        primero.titulo,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Mejor rendimiento")

                            Text(
                                "${historial.maxOf { it.rendimiento }}%",
                                style =
                                    MaterialTheme.typography.displaySmall
                            )

                            Text(
                                "${historial.size} intentos realizados"
                            )

                            Text(
                                "${historial.sumOf { it.correctas }} aciertos"
                            )

                            Text(
                                "${historial.sumOf { it.incorrectas }} errores"
                            )
                        }
                    }
                }

                historial.forEach { informe ->

                    FilaInformeIntegrado(
                        titulo =
                            "Intento ${informe.intento} · " +
                                    "${informe.rendimiento}%",
                        subtitulo =
                            if (informe.estado == "VALIDADO")
                                "Informe validado"
                            else
                                "Pendiente de validación",
                        habilitado = !ocupado
                    ) {
                        abrirInforme(informe)
                    }
                }
            }

            // NIVEL 5: INFORME PEDAGÓGICO

            4 -> {

                seleccionado?.let { informe ->

                    Text(
                        informe.titulo,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(informe.estudiante)
                    Text(informe.asignatura)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Rendimiento")

                            Text(
                                "${informe.rendimiento}%",
                                style = MaterialTheme.typography.displaySmall
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (informe.rendimiento / 100f)
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Intento: ${informe.intento}")
                            Text("Correctas: ${informe.correctas}")
                            Text("Incorrectas: ${informe.incorrectas}")

                            Text(
                                informe.fecha
                                    .replace("T", " ")
                                    .take(19)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Text(
                                "Análisis pedagógico",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text("Objetivo de aprendizaje")
                            Text(informe.objetivo)

                            HorizontalDivider()

                            Text(
                                "Fortalezas",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(informe.fortaleza)

                            HorizontalDivider()

                            Text(
                                "Aspectos a reforzar",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(informe.reforzar)
                        }
                    }

                    if (informe.esPrueba) {

                        Text(
                            "Preguntas y respuestas",
                            style = MaterialTheme.typography.titleLarge
                        )

                        detallePrueba?.respuestas
                            ?.sortedBy { it.orden }
                            ?.forEach { r ->

                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {

                                        Text(
                                            "${r.orden}. ${r.pregunta}",
                                            style =
                                                MaterialTheme.typography.titleMedium
                                        )

                                        listOf(
                                            r.alternativaA,
                                            r.alternativaB,
                                            r.alternativaC,
                                            r.alternativaD
                                        ).forEachIndexed { i, texto ->

                                            val letra =
                                                ('A' + i).toString()

                                            Text(
                                                "$letra) $texto" +
                                                        if (letra == r.respuestaCorrecta)
                                                            " · Solución"
                                                        else
                                                            ""
                                            )
                                        }

                                        HorizontalDivider()

                                        Text(
                                            "Respuesta del estudiante: " +
                                                    r.respuesta
                                        )

                                        Text(
                                            if (r.correcta)
                                                "Correcta"
                                            else
                                                "Incorrecta",
                                            color =
                                                if (r.correcta)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                    } else {

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    "Respuesta del estudiante",
                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                contenidoActividad?.let { revision ->
                                    val c = revision.contenido

                                    Text(c.pregunta)

                                    listOf(
                                        c.alternativaA,
                                        c.alternativaB,
                                        c.alternativaC,
                                        c.alternativaD
                                    ).forEachIndexed { i, texto ->
                                        Text("${'A' + i}) $texto")
                                    }

                                    Text(
                                        "Solución: ${revision.respuestaCorrecta}"
                                    )
                                }

                                Text(
                                    informe.respuesta
                                        ?: "Respuesta no disponible"
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        if (informe.estado == "VALIDADO")
                            "Informe validado"
                        else
                            "Pendiente de validación",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (informe.estado == "VALIDADO") {

                        informe.docente?.let {
                            Text("Validado por: $it")
                        }

                        Button(
                            onClick = {

                                pendienteDescarga = informe

                                val tipo =
                                    if (informe.esPrueba)
                                        "prueba"
                                    else
                                        "actividad"

                                descargar.launch(
                                    "informe-$tipo-${informe.id}.txt"
                                )
                            },
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Descargar informe")
                        }

                    } else {

                        Button(
                            onClick = { confirmar = true },
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Validar informe")
                        }

                        Text(
                            "Debes validar el informe antes de descargarlo."
                        )
                    }
                }
            }
        }
    }

    // CONFIRMACIÓN DE VALIDACIÓN

    if (confirmar) {

        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Validar informe") },
            text = {
                Text(
                    "¿Confirmas que has revisado el informe pedagógico?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmar = false

                        seleccionado?.let { informe ->

                            ejecutar {

                                if (informe.esPrueba) {

                                    val validado =
                                        repoPruebas.validarInforme(informe.id)
                                            .integrar()

                                    seleccionado = validado

                                } else {

                                    repo.validarInforme(informe.id)

                                    seleccionado = informe.copy(
                                        estado = "VALIDADO"
                                    )
                                }

                                cargarDatos()

                                seleccionado = informes.firstOrNull {
                                    it.id == informe.id &&
                                            it.esPrueba == informe.esPrueba
                                } ?: seleccionado

                                mensaje =
                                    "Informe validado correctamente."
                            }
                        }
                    }
                ) {
                    Text("Validar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { confirmar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FilaInformeIntegrado(
    titulo: String,
    subtitulo: String,
    habilitado: Boolean,
    abrir: () -> Unit
) {
    Card(
        onClick = abrir,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Abrir"
            )
        }
    }
}