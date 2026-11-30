package com.example.mpazpro6.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.repositorio.MpazRepository
import com.example.mpazpro6.repositorio.PruebaFinalRepository
import kotlinx.coroutines.CancellationException

internal val materiasResultados = listOf(
    "Matemática",
    "Lenguaje y Comunicación",
    "Ciencias Naturales",
    "Historia, Geografía y Ciencias Sociales"
)

@Composable
fun PantallaResultados(
    asignatura: String? = null,
    resultadoId: Long? = null,
    onAsignatura: (String) -> Unit = {},
    onActividad: (Long) -> Unit = {}
) {
    val repo = remember { MpazRepository() }
    val repoPruebas = remember { PruebaFinalRepository() }

    var actividades by remember {
        mutableStateOf<List<ResultadoEstudiante>>(emptyList())
    }

    var pruebas by remember {
        mutableStateOf<List<IntentoPruebaApi>>(emptyList())
    }

    var detalles by remember {
        mutableStateOf<List<DetalleIntentoPrueba>>(emptyList())
    }

    var contenido by remember {
        mutableStateOf<ContenidoApi?>(null)
    }

    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }
    var recarga by remember { mutableIntStateOf(0) }
    var expandido by remember { mutableStateOf<Long?>(null) }

    val esPrueba = resultadoId != null && resultadoId < 0L

    LaunchedEffect(asignatura, resultadoId, recarga) {

        cargando = true
        error = ""
        aviso = ""
        contenido = null
        detalles = emptyList()

        try {
            actividades = repo.consultarResultados()
            pruebas = repoPruebas.resultados()

            if (asignatura != null && resultadoId != null) {

                if (esPrueba) {

                    val idPrueba = -resultadoId

                    val historial = pruebas.filter {
                        it.pruebaId == idPrueba &&
                                it.asignatura == asignatura
                    }.sortedByDescending { it.intento }

                    detalles = historial.map {
                        repoPruebas.detalleResultado(it.id)
                    }

                } else {

                    val referencia = actividades.firstOrNull {
                        it.id == resultadoId &&
                                it.asignatura == asignatura
                    }

                    if (referencia != null) {

                        val coincidencias =
                            repo.contenidosPorAsignatura(asignatura)
                                .filter {
                                    it.titulo == referencia.titulo
                                }

                        contenido = coincidencias.singleOrNull()

                        if (contenido == null) {
                            aviso =
                                "No se pudo identificar la pregunta " +
                                        "original de esta actividad."
                        }
                    }
                }
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "No se pudieron consultar todos los resultados."
        } finally {
            cargando = false
        }
    }

    val actividadesMateria = actividades.filter {
        it.asignatura == asignatura
    }

    val pruebasMateria = pruebas.filter {
        it.asignatura == asignatura
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        when {

            cargando -> {
                item {
                    CircularProgressIndicator()
                }
            }

            error.isNotBlank() -> {
                item {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(onClick = { recarga++ }) {
                        Text("Reintentar")
                    }
                }
            }

            // NIVEL 1: ASIGNATURAS

            asignatura == null -> {

                item {
                    Text(
                        "Selecciona una asignatura",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(materiasResultados) { materia ->

                    val totalActividades = actividades
                        .filter { it.asignatura == materia }
                        .distinctBy { it.titulo }
                        .size

                    val totalPruebas = pruebas
                        .filter { it.asignatura == materia }
                        .distinctBy { it.pruebaId }
                        .size

                    FilaResultadoIntegrado(
                        materia,
                        "$totalActividades actividades · " +
                                "$totalPruebas pruebas finales"
                    ) {
                        onAsignatura(materia)
                    }
                }
            }

            // NIVEL 2: ACTIVIDADES Y PRUEBAS

            resultadoId == null -> {

                item {
                    Text(
                        asignatura,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                item {
                    Text(
                        "Actividades",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                val grupos = actividadesMateria.groupBy { it.titulo }

                if (grupos.isEmpty()) {
                    item {
                        Text("No hay actividades realizadas.")
                    }
                }

                items(grupos.entries.toList()) { grupo ->

                    val historial = grupo.value

                    FilaResultadoIntegrado(
                        grupo.key,
                        "${historial.size} intentos · " +
                                "Mejor resultado: " +
                                "${historial.maxOf { it.rendimiento }}%"
                    ) {
                        onActividad(historial.first().id)
                    }
                }

                item {
                    HorizontalDivider()

                    Text(
                        "Pruebas finales",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                val gruposPruebas =
                    pruebasMateria.groupBy { it.pruebaId }

                if (gruposPruebas.isEmpty()) {
                    item {
                        Text("No hay pruebas finales realizadas.")
                    }
                }

                items(gruposPruebas.entries.toList()) { grupo ->

                    val historial = grupo.value

                    FilaResultadoIntegrado(
                        historial.first().titulo,
                        "${historial.size} intentos · " +
                                "Mejor resultado: " +
                                "${historial.maxOf { it.rendimiento }}%"
                    ) {
                        onActividad(-grupo.key)
                    }
                }
            }

            // NIVEL 3: RESULTADOS DE PRUEBAS FINALES

            esPrueba -> {

                val historial = detalles.map { it.intento }

                if (historial.isEmpty()) {
                    item {
                        Text("No se encontraron resultados de esta prueba.")
                    }
                } else {

                    item {
                        Text(
                            historial.first().titulo,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Text("Prueba final")

                        ResumenResultadoIntegrado(
                            mejor = historial.maxOf { it.rendimiento },
                            intentos = historial.size,
                            correctas = historial.sumOf { it.correctas },
                            incorrectas = historial.sumOf { it.incorrectas }
                        )
                    }

                    item {
                        Text(
                            "Objetivo de aprendizaje",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(historial.first().objetivo)
                    }

                    item {
                        Text(
                            "Historial de intentos",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    items(detalles, key = { it.intento.id }) { detalle ->

                        val intento = detalle.intento

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            "Intento ${intento.intento}",
                                            style =
                                                MaterialTheme.typography.titleMedium
                                        )

                                        Text(
                                            intento.fecha
                                                .replace("T", " ")
                                                .take(19)
                                        )
                                    }

                                    Text(
                                        "${intento.rendimiento}%",
                                        style =
                                            MaterialTheme.typography.headlineSmall,
                                        color =
                                            MaterialTheme.colorScheme.primary
                                    )
                                }

                                Text(
                                    "${intento.correctas} correctas · " +
                                            "${intento.incorrectas} incorrectas"
                                )

                                OutlinedButton(
                                    onClick = {
                                        expandido =
                                            if (expandido == intento.id)
                                                null
                                            else
                                                intento.id
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (expandido == intento.id)
                                            "Ocultar respuestas"
                                        else
                                            "Revisar preguntas y respuestas"
                                    )
                                }

                                if (expandido == intento.id) {

                                    detalle.respuestas
                                        .sortedBy { it.orden }
                                        .forEach { respuesta ->

                                            HorizontalDivider()

                                            Text(
                                                "${respuesta.orden}. " +
                                                        respuesta.pregunta,
                                                style =
                                                    MaterialTheme.typography.titleMedium
                                            )

                                            val alternativas = listOf(
                                                respuesta.alternativaA,
                                                respuesta.alternativaB,
                                                respuesta.alternativaC,
                                                respuesta.alternativaD
                                            )

                                            alternativas.forEachIndexed { i, texto ->

                                                val letra =
                                                    ('A' + i).toString()

                                                Text(
                                                    "$letra) $texto" +
                                                            if (letra == respuesta.respuesta)
                                                                " · Tu respuesta"
                                                            else
                                                                ""
                                                )
                                            }

                                            Text(
                                                if (respuesta.correcta)
                                                    "Correcta"
                                                else
                                                    "Incorrecta",
                                                color =
                                                    if (respuesta.correcta)
                                                        MaterialTheme.colorScheme.primary
                                                    else
                                                        MaterialTheme.colorScheme.error
                                            )
                                        }
                                }
                            }
                        }
                    }
                }
            }

            // NIVEL 3: RESULTADOS DE ACTIVIDADES NORMALES

            else -> {

                val referencia = actividadesMateria.firstOrNull {
                    it.id == resultadoId
                }

                val historial = actividadesMateria.filter {
                    it.titulo == referencia?.titulo
                }.sortedByDescending { it.intento }

                if (referencia == null || historial.isEmpty()) {

                    item {
                        Text("No se encontró esta actividad.")
                    }

                } else {

                    item {
                        Text(
                            referencia.titulo,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        ResumenResultadoIntegrado(
                            mejor = historial.maxOf { it.rendimiento },
                            intentos = historial.size,
                            correctas = historial.sumOf { it.correctas },
                            incorrectas = historial.sumOf { it.incorrectas }
                        )
                    }

                    contenido?.let { pregunta ->

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        "Pregunta realizada",
                                        style =
                                            MaterialTheme.typography.titleLarge
                                    )

                                    Text(pregunta.pregunta)

                                    listOf(
                                        pregunta.alternativaA,
                                        pregunta.alternativaB,
                                        pregunta.alternativaC,
                                        pregunta.alternativaD
                                    ).forEachIndexed { i, texto ->

                                        Text("${'A' + i}) $texto")
                                    }

                                    HorizontalDivider()

                                    Text("Objetivo de aprendizaje")
                                    Text(pregunta.objetivo)

                                    Text(
                                        "Intentos restantes: " +
                                                (pregunta.maxIntentos - historial.size)
                                                    .coerceAtLeast(0)
                                    )
                                }
                            }
                        }
                    }

                    if (aviso.isNotBlank()) {
                        item {
                            Text(aviso)
                        }
                    }

                    item {
                        Text(
                            "Historial de intentos",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    items(historial, key = { it.id }) { intento ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Intento ${intento.intento}")

                                    Text(
                                        if (intento.correctas > 0)
                                            "Respuesta correcta"
                                        else
                                            "Respuesta incorrecta",
                                        color =
                                            if (intento.correctas > 0)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.error
                                    )
                                }

                                Text(
                                    "${intento.rendimiento}%",
                                    style =
                                        MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaResultadoIntegrado(
    titulo: String,
    subtitulo: String,
    abrir: () -> Unit
) {
    Card(
        onClick = abrir,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                Icons.Filled.Assessment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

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
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Abrir"
            )
        }
    }
}

@Composable
private fun ResumenResultadoIntegrado(
    mejor: Int,
    intentos: Int,
    correctas: Int,
    incorrectas: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mejor rendimiento")

            Text(
                "$mejor%",
                style = MaterialTheme.typography.displaySmall
            )

            LinearProgressIndicator(
                progress = {
                    (mejor / 100f).coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "$intentos",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Intentos")
                }

                Column {
                    Text(
                        "$correctas",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Aciertos")
                }

                Column {
                    Text(
                        "$incorrectas",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Errores")
                }
            }
        }
    }
}