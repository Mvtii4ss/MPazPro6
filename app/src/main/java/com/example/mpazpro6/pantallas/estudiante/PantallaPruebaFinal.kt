package com.example.mpazpro6.pantallas.estudiante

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
import com.example.mpazpro6.repositorio.PruebaFinalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun PantallaPruebaFinal(
    asignatura: String,
    onVolver: () -> Unit,
    pruebaId: Long? = null
) {
    val repo = remember { PruebaFinalRepository() }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    var pruebas by remember {
        mutableStateOf<List<PruebaFinalApiModelo>>(emptyList())
    }

    var detalle by remember {
        mutableStateOf<DetallePruebaFinal?>(null)
    }

    var resultado by remember {
        mutableStateOf<DetalleIntentoPrueba?>(null)
    }

    val respuestas = remember {
        mutableStateMapOf<Long, String>()
    }

    var indice by remember { mutableIntStateOf(0) }
    var modo by remember { mutableIntStateOf(0) }
    var ocupado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf(false) }
    var abandonar by remember { mutableStateOf(false) }

    fun ejecutar(accion: suspend () -> Unit) {
        if (ocupado) return

        ocupado = true
        mensaje = ""

        scope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensaje = when (e.code()) {
                    409 -> "No quedan intentos disponibles. Actualiza la lista."
                    403 -> "No tienes permiso para realizar esta prueba."
                    else -> "Error del servidor: ${e.code()}"
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con el servidor."
            } finally {
                ocupado = false
            }
        }
    }

    fun cargar() = ejecutar {
        pruebas = repo.listarEstudiante(asignatura).filter { pruebaId == null || it.id == pruebaId }
    }

    fun regresarLista() {
        modo = 0
        detalle = null
        resultado = null
        respuestas.clear()
        indice = 0
        cargar()
    }

    fun abrirPrueba(id: Long) = ejecutar {
        detalle = repo.detalleEstudiante(id)
        respuestas.clear()
        indice = 0
        resultado = null
        modo = 1
    }

    fun volver() {
        if (ocupado) return

        when (modo) {
            0 -> onVolver()
            2 -> abandonar = true
            4 -> modo = 3
            else -> regresarLista()
        }
    }

    LaunchedEffect(asignatura, pruebaId) {
        cargar()
    }

    LaunchedEffect(modo, indice) {
        scroll.scrollTo(0)
    }

    BackHandler {
        volver()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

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
                when (modo) {
                    0 -> "Pruebas finales"
                    1 -> "Información de la prueba"
                    2 -> "Evaluación"
                    3 -> "Resultado final"
                    else -> "Revisar respuestas"
                },
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (ocupado) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (mensaje.isNotBlank()) {
            Text(
                mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        when (modo) {

            // LISTADO DE PRUEBAS AUTORIZADAS

            0 -> {
                Text(
                    asignatura,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text("Selecciona una evaluación.")

                if (pruebas.isEmpty() && !ocupado) {
                    Text("No hay pruebas autorizadas disponibles.")
                }

                pruebas.forEach { prueba ->

                    val restantes =
                        (prueba.maxIntentos.toLong() -
                                prueba.intentosUtilizados)
                            .coerceAtLeast(0L)

                    Card(
                        onClick = { abrirPrueba(prueba.id) },
                        enabled = !ocupado,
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
                                    prueba.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "${prueba.cantidadPreguntas} preguntas"
                                )

                                Text(
                                    "${prueba.intentosUtilizados} de " +
                                            "${prueba.maxIntentos} intentos"
                                )

                                Text(
                                    if (restantes > 0)
                                        "$restantes intentos disponibles"
                                    else
                                        "Intentos agotados",
                                    color =
                                        if (restantes > 0)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.error
                                )
                            }

                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = "Abrir prueba"
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { cargar() },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar")
                }
            }

            // INFORMACIÓN ANTES DE COMENZAR

            1 -> {
                detalle?.let { d ->

                    val prueba = d.prueba

                    val restantes =
                        (prueba.maxIntentos.toLong() -
                                prueba.intentosUtilizados)
                            .coerceAtLeast(0L)

                    Text(
                        prueba.titulo,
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
                                Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Objetivo de aprendizaje",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(prueba.objetivo)

                            HorizontalDivider()

                            Text("${d.preguntas.size} preguntas")
                            Text("Intentos restantes: $restantes")
                        }
                    }

                    Text(
                        "Puedes regresar a las preguntas anteriores " +
                                "antes de enviar la evaluación."
                    )

                    Button(
                        onClick = { modo = 2 },
                        enabled = restantes > 0 &&
                                d.preguntas.isNotEmpty() &&
                                !ocupado,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (restantes > 0)
                                "Comenzar prueba"
                            else
                                "Sin intentos disponibles"
                        )
                    }
                }
            }

            // REALIZAR EVALUACIÓN

            2 -> {
                detalle?.let { d ->

                    val preguntas = d.preguntas.sortedBy { it.orden }
                    val pregunta = preguntas.getOrNull(indice)

                    if (pregunta != null) {

                        Text(
                            d.prueba.titulo,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Pregunta ${indice + 1} de ${preguntas.size}"
                            )

                            Text(
                                "${respuestas.size}/${preguntas.size} respondidas"
                            )
                        }

                        LinearProgressIndicator(
                            progress = {
                                respuestas.size.toFloat() /
                                        preguntas.size
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                pregunta.pregunta,
                                modifier = Modifier.padding(18.dp),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        val alternativas = listOf(
                            pregunta.alternativaA,
                            pregunta.alternativaB,
                            pregunta.alternativaC,
                            pregunta.alternativaD
                        )

                        alternativas.forEachIndexed { i, texto ->

                            val letra = ('A' + i).toString()
                            val seleccionada =
                                respuestas[pregunta.id] == letra

                            Card(
                                onClick = {
                                    respuestas[pregunta.id] = letra
                                },
                                enabled = !ocupado,
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        if (seleccionada)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = seleccionada,
                                        enabled = !ocupado,
                                        onClick = {
                                            respuestas[pregunta.id] = letra
                                        }
                                    )

                                    Text("$letra) $texto")
                                }
                            }
                        }

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { indice-- },
                                enabled = indice > 0 && !ocupado,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Anterior")
                            }

                            if (indice < preguntas.lastIndex) {

                                Button(
                                    onClick = { indice++ },
                                    enabled =
                                        respuestas.containsKey(pregunta.id) &&
                                                !ocupado,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Siguiente")
                                }

                            } else {

                                Button(
                                    onClick = { confirmar = true },
                                    enabled =
                                        preguntas.all {
                                            respuestas.containsKey(it.id)
                                        } && !ocupado,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Finalizar")
                                }
                            }
                        }
                    }
                }
            }

            // RESUMEN DEL RESULTADO

            3 -> {
                resultado?.let { datos ->

                    val intento = datos.intento

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "¡Prueba finalizada!",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                "${intento.rendimiento}%",
                                style = MaterialTheme.typography.displayLarge
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (intento.rendimiento / 100f)
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                "${intento.correctas} respuestas correctas"
                            )

                            Text(
                                "${intento.incorrectas} respuestas incorrectas"
                            )

                            Text(
                                "Intento ${intento.intento} " +
                                        "de ${intento.maxIntentos}"
                            )
                        }
                    }

                    Text(
                        "Tu resultado fue guardado en la base de datos."
                    )

                    Button(
                        onClick = { modo = 4 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Revisar respuestas")
                    }

                    if (intento.intento < intento.maxIntentos) {
                        OutlinedButton(
                            onClick = {
                                abrirPrueba(intento.pruebaId)
                            },
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volver a intentar")
                        }
                    }

                    OutlinedButton(
                        onClick = { regresarLista() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver a pruebas finales")
                    }
                }
            }

            // REVISIÓN DE RESPUESTAS

            4 -> {
                resultado?.respuestas
                    ?.sortedBy { it.orden }
                    ?.forEach { respuesta ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "${respuesta.orden}. ${respuesta.pregunta}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                val opciones = listOf(
                                    respuesta.alternativaA,
                                    respuesta.alternativaB,
                                    respuesta.alternativaC,
                                    respuesta.alternativaD
                                )

                                opciones.forEachIndexed { i, texto ->

                                    val letra = ('A' + i).toString()

                                    if (letra == respuesta.respuesta) {
                                        Text("Tu respuesta: $letra) $texto")
                                    }
                                }

                                Text(
                                    if (respuesta.correcta)
                                        "Respuesta correcta"
                                    else
                                        "Respuesta incorrecta",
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

    // CONFIRMAR ENVÍO

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Finalizar evaluación") },
            text = {
                Text(
                    "Se enviarán todas tus respuestas. " +
                            "Esta acción consumirá un intento."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmar = false

                        detalle?.let { d ->

                            val envio = d.preguntas.map {
                                SeleccionPrueba(
                                    it.id,
                                    respuestas.getValue(it.id)
                                )
                            }

                            ejecutar {
                                resultado =
                                    repo.enviar(d.prueba.id, envio)

                                modo = 3
                            }
                        }
                    }
                ) {
                    Text("Finalizar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmar = false }
                ) {
                    Text("Continuar revisando")
                }
            }
        )
    }

    // CONFIRMAR ABANDONO

    if (abandonar) {
        AlertDialog(
            onDismissRequest = { abandonar = false },
            title = { Text("Abandonar prueba") },
            text = {
                Text(
                    "Perderás las respuestas que aún no has enviado. " +
                            "No se consumirá un intento."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        abandonar = false
                        regresarLista()
                    }
                ) {
                    Text("Abandonar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { abandonar = false }
                ) {
                    Text("Continuar")
                }
            }
        )
    }
}