package com.example.mpazpro6.pantallas.utp

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.repositorio.MpazRepository
import com.example.mpazpro6.repositorio.PruebaFinalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PantallaGestionContenidos() {

    val repo = remember { MpazRepository() }
    val repoPruebas = remember { PruebaFinalRepository() }
    val scope = rememberCoroutineScope()

    var categoria by remember {
        mutableStateOf("Contenidos")
    }

    var filtro by remember {
        mutableStateOf("Pendientes")
    }

    var contenidos by remember {
        mutableStateOf<List<ContenidoApi>>(emptyList())
    }

    var pruebas by remember {
        mutableStateOf<List<PruebaFinalApiModelo>>(emptyList())
    }

    var contenidoElegido by remember {
        mutableStateOf<RevisionContenido?>(null)
    }

    var pruebaElegida by remember {
        mutableStateOf<DetallePruebaFinal?>(null)
    }

    var cargando by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }

    val enDetalle =
        contenidoElegido != null || pruebaElegida != null

    suspend fun cargarDatos() {

        if (categoria == "Contenidos") {

            contenidos = repo.obtenerContenidos()

        } else {

            pruebas = repoPruebas.listarUtp()
        }
    }

    fun ejecutar(accion: suspend () -> Unit) {

        if (cargando) return

        cargando = true
        error = ""

        scope.launch {

            try {

                accion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = "No se pudo completar la solicitud. " +
                        e.message.orEmpty()

            } finally {

                cargando = false
            }
        }
    }

    fun cargar() {

        ejecutar {
            cargarDatos()
        }
    }

    fun volver() {

        contenidoElegido = null
        pruebaElegida = null
        error = ""
        aviso = ""
    }

    fun coincideFiltro(estado: String): Boolean {

        return when (filtro) {

            "Pendientes" -> estado == "PENDIENTE"

            "Autorizados" -> estado == "AUTORIZADO"

            else -> true
        }
    }

    LaunchedEffect(Unit) {
        cargar()
    }

    BackHandler(enabled = enDetalle) {

        if (!cargando) {
            volver()
        }
    }

    val scroll = rememberScrollState()

    LaunchedEffect(enDetalle, categoria) {
        scroll.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        if (cargando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (error.isNotBlank()) {

            Text(
                error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (aviso.isNotBlank()) {

            Text(
                aviso,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // LISTADO PRINCIPAL

        if (!enDetalle) {

            Text(
                "Revisión pedagógica",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                "Revisa y autoriza el material educativo.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                listOf(
                    "Contenidos",
                    "Pruebas finales"
                ).forEach { opcion ->

                    FilterChip(
                        selected = categoria == opcion,
                        onClick = {

                            categoria = opcion
                            filtro = "Pendientes"
                            aviso = ""
                            cargar()
                        },
                        enabled = !cargando,
                        label = { Text(opcion) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val estados =
                if (categoria == "Contenidos")
                    contenidos.map { it.estado }
                else
                    pruebas.map { it.estado }

            // RESUMEN

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text("Pendientes")

                        Text(
                            estados.count {
                                it == "PENDIENTE"
                            }.toString(),
                            style =
                                MaterialTheme.typography.headlineLarge
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text("Autorizados")

                        Text(
                            estados.count {
                                it == "AUTORIZADO"
                            }.toString(),
                            style =
                                MaterialTheme.typography.headlineLarge
                        )
                    }
                }
            }

            // FILTROS

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                listOf(
                    "Pendientes",
                    "Autorizados",
                    "Todos"
                ).forEach { opcion ->

                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }

            // CONTENIDOS NORMALES

            if (categoria == "Contenidos") {

                val visibles = contenidos.filter {
                    coincideFiltro(it.estado)
                }

                if (
                    visibles.isEmpty() &&
                    !cargando &&
                    error.isBlank()
                ) {

                    Text(
                        "No hay contenidos en esta categoría."
                    )
                }

                visibles.forEach { contenido ->

                    TarjetaRevisionUtp(
                        titulo = contenido.titulo,
                        asignatura = contenido.asignatura,
                        estado = contenido.estado,
                        habilitada = !cargando
                    ) {

                        aviso = ""

                        ejecutar {

                            contenidoElegido =
                                repo.revisarContenido(contenido.id)
                        }
                    }
                }

            } else {

                // PRUEBAS FINALES

                val visibles = pruebas.filter {
                    coincideFiltro(it.estado)
                }

                if (
                    visibles.isEmpty() &&
                    !cargando &&
                    error.isBlank()
                ) {

                    Text(
                        "No hay pruebas finales en esta categoría."
                    )
                }

                visibles.forEach { prueba ->

                    TarjetaRevisionUtp(
                        titulo = prueba.titulo,
                        asignatura = prueba.asignatura,
                        estado = prueba.estado,
                        informacion =
                            "${prueba.cantidadPreguntas} preguntas",
                        habilitada = !cargando
                    ) {

                        aviso = ""

                        ejecutar {

                            pruebaElegida =
                                repoPruebas.detalleUtp(prueba.id)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { cargar() },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Actualizar")
            }
        }

        // DETALLE INDIVIDUAL

        if (enDetalle) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = { volver() },
                    enabled = !cargando
                ) {

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }

                Text(
                    if (contenidoElegido != null)
                        "Detalle del contenido"
                    else
                        "Detalle de la prueba",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // DETALLE DE CONTENIDO

            contenidoElegido?.let { datos ->

                val contenido = datos.contenido

                Text(
                    contenido.titulo,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    contenido.asignatura,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                EstadoRevisionUtp(contenido.estado)

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            "Objetivo de aprendizaje",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(contenido.objetivo)

                        HorizontalDivider()

                        Text(
                            "Contenido educativo",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(contenido.descripcion)
                    }
                }

                PreguntaRevisionUtp(
                    encabezado = "Actividad",
                    pregunta = contenido.pregunta,
                    alternativas = listOf(
                        contenido.alternativaA,
                        contenido.alternativaB,
                        contenido.alternativaC,
                        contenido.alternativaD
                    ),
                    respuestaCorrecta = datos.respuestaCorrecta
                )

                Text(
                    "Intentos permitidos: ${contenido.maxIntentos}"
                )

                if (contenido.estado == "PENDIENTE") {

                    Button(
                        onClick = { confirmar = true },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Autorizar contenido")
                    }
                }
            }

            // DETALLE DE PRUEBA FINAL

            pruebaElegida?.let { datos ->

                val prueba = datos.prueba

                Text(
                    prueba.titulo,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    prueba.asignatura,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                EstadoRevisionUtp(prueba.estado)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            "Objetivo de aprendizaje",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(prueba.objetivo)

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Column {

                                Text(
                                    datos.preguntas.size.toString(),
                                    style =
                                        MaterialTheme.typography.headlineMedium
                                )

                                Text("Preguntas")
                            }

                            Column {

                                Text(
                                    prueba.maxIntentos.toString(),
                                    style =
                                        MaterialTheme.typography.headlineMedium
                                )

                                Text("Intentos")
                            }
                        }

                        Text(
                            "Creada por: ${prueba.creador}"
                        )
                    }
                }

                Text(
                    "Preguntas de la evaluación",
                    style = MaterialTheme.typography.titleLarge
                )

                datos.preguntas
                    .sortedBy { it.orden }
                    .forEachIndexed { indice, pregunta ->

                        PreguntaRevisionUtp(
                            encabezado = "Pregunta ${indice + 1}",
                            pregunta = pregunta.pregunta,
                            alternativas = listOf(
                                pregunta.alternativaA,
                                pregunta.alternativaB,
                                pregunta.alternativaC,
                                pregunta.alternativaD
                            ),
                            respuestaCorrecta =
                                pregunta.respuestaCorrecta
                        )
                    }

                if (prueba.estado == "PENDIENTE") {

                    Button(
                        onClick = { confirmar = true },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Autorizar prueba final")
                    }
                }
            }
        }
    }

    // CONFIRMACIÓN

    if (confirmar) {

        val esPrueba = pruebaElegida != null

        AlertDialog(
            onDismissRequest = {
                confirmar = false
            },
            title = {

                Text(
                    if (esPrueba)
                        "Autorizar prueba final"
                    else
                        "Autorizar contenido"
                )
            },
            text = {

                Text(
                    if (esPrueba)
                        "La prueba quedará disponible para " +
                                "los estudiantes de esta asignatura. " +
                                "¿Deseas continuar?"
                    else
                        "El contenido quedará disponible para " +
                                "los estudiantes. ¿Deseas continuar?"
                )
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        confirmar = false
                    }
                ) {

                    Text("Cancelar")
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmar = false

                        ejecutar {

                            val idPrueba =
                                pruebaElegida?.prueba?.id

                            val idContenido =
                                contenidoElegido?.contenido?.id

                            if (idPrueba != null) {

                                repoPruebas.autorizar(idPrueba)

                                volver()

                                aviso =
                                    "Prueba autorizada correctamente."

                            } else if (idContenido != null) {

                                repo.autorizarContenido(idContenido)

                                volver()

                                aviso =
                                    "Contenido autorizado correctamente."
                            }

                            cargarDatos()
                        }
                    }
                ) {

                    Text("Autorizar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaRevisionUtp(
    titulo: String,
    asignatura: String,
    estado: String,
    informacion: String = "",
    habilitada: Boolean = true,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        enabled = habilitada,
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    asignatura,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (informacion.isNotBlank()) {

                    Text(
                        informacion,
                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }

                EstadoRevisionUtp(estado)
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Revisar"
            )
        }
    }
}

@Composable
private fun EstadoRevisionUtp(
    estado: String
) {

    Text(
        text = if (estado == "AUTORIZADO")
            "Autorizado"
        else
            "Pendiente de revisión",
        color = if (estado == "AUTORIZADO")
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
private fun PreguntaRevisionUtp(
    encabezado: String,
    pregunta: String,
    alternativas: List<String>,
    respuestaCorrecta: String?
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                encabezado,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                pregunta,
                style = MaterialTheme.typography.bodyLarge
            )

            alternativas.forEachIndexed { indice, alternativa ->

                val letra = ('A' + indice).toString()

                val correcta =
                    letra == respuestaCorrecta

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (correcta)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text("$letra) $alternativa")

                        if (correcta) {

                            Text(
                                "Respuesta correcta",
                                style =
                                    MaterialTheme.typography.labelMedium,
                                color =
                                    MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}