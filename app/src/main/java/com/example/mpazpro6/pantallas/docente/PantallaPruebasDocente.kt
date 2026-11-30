package com.example.mpazpro6.pantallas.docente

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mpazpro6.modelo.*
import com.example.mpazpro6.repositorio.PruebaFinalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val materiasPrueba = listOf(
    "Matemática",
    "Lenguaje y Comunicación",
    "Ciencias Naturales",
    "Historia, Geografía y Ciencias Sociales"
)

private fun preguntaVacia() =
    NuevaPreguntaPrueba("", "", "", "", "", "")

private fun valida(q: NuevaPreguntaPrueba): Boolean {

    return listOf(
        q.pregunta,
        q.alternativaA,
        q.alternativaB,
        q.alternativaC,
        q.alternativaD
    ).all {
        it.isNotBlank() && it.length <= 1000
    } && q.respuestaCorrecta in listOf("A", "B", "C", "D")
}

@Composable
private fun CampoPrueba(
    valor: String,
    etiqueta: String,
    cambiar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PantallaPruebasDocente(
    onVolver: () -> Unit
) {

    val repo = remember { PruebaFinalRepository() }
    val scope = rememberCoroutineScope()

    var lista by remember {
        mutableStateOf<List<PruebaFinalApiModelo>>(emptyList())
    }

    var detalle by remember {
        mutableStateOf<DetallePruebaFinal?>(null)
    }

    var modo by remember { mutableStateOf(0) }
    var ocupado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    var filtro by remember { mutableStateOf("Todas") }

    var materia by remember {
        mutableStateOf(materiasPrueba.first())
    }

    var titulo by remember { mutableStateOf("") }
    var objetivo by remember { mutableStateOf("") }
    var limite by remember { mutableStateOf("2") }

    val preguntas = remember {
        mutableStateListOf(
            preguntaVacia(),
            preguntaVacia()
        )
    }

    var indice by remember { mutableStateOf(0) }
    var confirmar by remember { mutableStateOf(false) }
    var salir by remember { mutableStateOf(false) }

    fun ejecutar(accion: suspend () -> Unit) {

        if (ocupado) return

        ocupado = true
        mensaje = ""

        scope.launch {

            try {

                accion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                mensaje =
                    "No se pudo completar la solicitud. " +
                            e.message.orEmpty()

            } finally {

                ocupado = false
            }
        }
    }

    fun cargar() = ejecutar {
        lista = repo.listarDocente()
    }

    fun atras() {

        if (!ocupado) {

            when (modo) {

                0 -> onVolver()

                1 -> salir = true

                2 -> modo = 1

                3 -> modo = 2

                else -> {
                    modo = 0
                    detalle = null
                    cargar()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        cargar()
    }

    BackHandler {
        atras()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = { atras() },
                enabled = !ocupado
            ) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Volver"
                )
            }

            Text(
                text = when (modo) {
                    0 -> "Gestionar pruebas"
                    1 -> "Nueva prueba"
                    2 -> "Preguntas"
                    3 -> "Revisión"
                    else -> "Detalle de prueba"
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
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (modo in 1..3) {

            Text("Paso $modo de 3")

            LinearProgressIndicator(
                progress = { modo / 3f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        when (modo) {

            // LISTADO DE PRUEBAS

            0 -> {

                Button(
                    onClick = {

                        titulo = ""
                        objetivo = ""
                        limite = "2"
                        materia = materiasPrueba.first()

                        preguntas.clear()

                        preguntas.addAll(
                            listOf(
                                preguntaVacia(),
                                preguntaVacia()
                            )
                        )

                        indice = 0
                        modo = 1
                        mensaje = ""
                    },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear prueba final")
                }

                SelectorPrueba(
                    filtro,
                    listOf("Todas") + materiasPrueba
                ) {
                    filtro = it
                }

                val visibles = lista.filter {
                    filtro == "Todas" ||
                            it.asignatura == filtro
                }

                if (visibles.isEmpty() && !ocupado) {

                    Text(
                        "No hay pruebas en esta categoría."
                    )
                }

                visibles.forEach { prueba ->

                    Card(
                        onClick = {

                            ejecutar {

                                detalle =
                                    repo.detalleDocente(prueba.id)

                                limite =
                                    detalle!!.prueba.maxIntentos
                                        .toString()

                                modo = 4
                            }
                        },
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                prueba.titulo,
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(prueba.asignatura)

                            Text(
                                "${prueba.cantidadPreguntas} preguntas"
                            )

                            Text(
                                "${prueba.maxIntentos} intentos permitidos"
                            )

                            Text(
                                if (prueba.estado == "AUTORIZADO")
                                    "Autorizada"
                                else
                                    "Pendiente de UTP",
                                color =
                                    MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { cargar() },
                    enabled = !ocupado
                ) {
                    Text("Actualizar")
                }
            }

            // PASO 1: INFORMACIÓN GENERAL

            1 -> {

                Text(
                    "Información general",
                    style = MaterialTheme.typography.headlineSmall
                )

                SelectorPrueba(
                    materia,
                    materiasPrueba
                ) {
                    materia = it
                }

                CampoPrueba(
                    titulo,
                    "Título de la prueba"
                ) {
                    titulo = it
                }

                CampoPrueba(
                    objetivo,
                    "Objetivo de aprendizaje"
                ) {
                    objetivo = it
                }

                CampoPrueba(
                    limite,
                    "Máximo de intentos (1 a 20)"
                ) {
                    limite = it
                }

                Button(
                    onClick = { modo = 2 },
                    enabled = titulo.isNotBlank() &&
                            titulo.length <= 255 &&
                            objetivo.isNotBlank() &&
                            objetivo.length <= 1000 &&
                            (limite.toIntOrNull() ?: 0) in 1..20,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Siguiente")
                }
            }

            // PASO 2: CREAR PREGUNTAS

            2 -> {

                val q = preguntas[indice]

                Text(
                    "Pregunta ${indice + 1} de ${preguntas.size}",
                    style = MaterialTheme.typography.titleLarge
                )

                CampoPrueba(
                    q.pregunta,
                    "Pregunta"
                ) {
                    preguntas[indice] = q.copy(pregunta = it)
                }

                CampoPrueba(
                    q.alternativaA,
                    "Alternativa A"
                ) {
                    preguntas[indice] = q.copy(alternativaA = it)
                }

                CampoPrueba(
                    q.alternativaB,
                    "Alternativa B"
                ) {
                    preguntas[indice] = q.copy(alternativaB = it)
                }

                CampoPrueba(
                    q.alternativaC,
                    "Alternativa C"
                ) {
                    preguntas[indice] = q.copy(alternativaC = it)
                }

                CampoPrueba(
                    q.alternativaD,
                    "Alternativa D"
                ) {
                    preguntas[indice] = q.copy(alternativaD = it)
                }

                Text("Selecciona la respuesta correcta")

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    listOf("A", "B", "C", "D").forEach { letra ->

                        FilterChip(
                            selected =
                                q.respuestaCorrecta == letra,
                            onClick = {

                                preguntas[indice] = q.copy(
                                    respuestaCorrecta = letra
                                )
                            },
                            label = { Text(letra) }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = { indice-- },
                        enabled = indice > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Anterior")
                    }

                    OutlinedButton(
                        onClick = { indice++ },
                        enabled = indice < preguntas.lastIndex,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Siguiente")
                    }
                }

                OutlinedButton(
                    onClick = {

                        preguntas.add(preguntaVacia())

                        indice = preguntas.lastIndex
                    },
                    enabled = preguntas.size < 30,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar pregunta")
                }

                TextButton(
                    onClick = {

                        preguntas.removeAt(indice)

                        indice = indice.coerceAtMost(
                            preguntas.lastIndex
                        )
                    },
                    enabled = preguntas.size > 2
                ) {
                    Text("Eliminar esta pregunta")
                }

                Button(
                    onClick = { modo = 3 },
                    enabled = preguntas.all(::valida),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Revisar prueba")
                }

                if (!preguntas.all(::valida)) {

                    Text(
                        "Completa todas las preguntas y marca " +
                                "su respuesta correcta.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // PASO 3: REVISIÓN FINAL

            3 -> {

                Text(
                    titulo,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(materia)

                Text(objetivo)

                Text("$limite intentos permitidos")

                Text("${preguntas.size} preguntas")

                preguntas.forEachIndexed { i, q ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                "${i + 1}. ${q.pregunta}",
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            listOf(
                                q.alternativaA,
                                q.alternativaB,
                                q.alternativaC,
                                q.alternativaD
                            ).forEachIndexed { j, alternativa ->

                                val letra = ('A' + j).toString()

                                val correcta =
                                    letra == q.respuestaCorrecta

                                Text(
                                    "$letra) $alternativa" +
                                            if (correcta)
                                                " · Correcta"
                                            else
                                                "",
                                    color = if (correcta)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { confirmar = true },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enviar a UTP")
                }
            }

            // DETALLE DE PRUEBA EXISTENTE

            4 -> {

                detalle?.let { d ->

                    Text(
                        d.prueba.titulo,
                        style =
                            MaterialTheme.typography.headlineSmall
                    )

                    Text(d.prueba.asignatura)

                    Text(d.prueba.objetivo)

                    Text(
                        if (d.prueba.estado == "AUTORIZADO")
                            "Autorizada"
                        else
                            "Pendiente de autorización"
                    )

                    HorizontalDivider()

                    Text(
                        "Configurar intentos",
                        style = MaterialTheme.typography.titleMedium
                    )

                    CampoPrueba(
                        limite,
                        "Máximo de intentos (1 a 20)"
                    ) {
                        limite = it
                    }

                    Button(
                        onClick = {

                            ejecutar {

                                val actualizada =
                                    repo.configurarIntentos(
                                        d.prueba.id,
                                        limite.toInt()
                                    )

                                detalle = d.copy(
                                    prueba = actualizada
                                )

                                mensaje =
                                    "Límite actualizado correctamente."
                            }
                        },
                        enabled = !ocupado &&
                                (limite.toIntOrNull() ?: 0) in 1..20,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar límite")
                    }

                    HorizontalDivider()

                    Text(
                        "Preguntas de la prueba",
                        style = MaterialTheme.typography.titleLarge
                    )

                    d.preguntas.forEach { q ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    "${q.orden}. ${q.pregunta}",
                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                listOf(
                                    q.alternativaA,
                                    q.alternativaB,
                                    q.alternativaC,
                                    q.alternativaD
                                ).forEachIndexed { j, alternativa ->

                                    val letra = ('A' + j).toString()

                                    val correcta =
                                        letra == q.respuestaCorrecta

                                    Text(
                                        "$letra) $alternativa" +
                                                if (correcta)
                                                    " · Correcta"
                                                else
                                                    "",
                                        color = if (correcta)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // CONFIRMACIÓN DE CREACIÓN

    if (confirmar) {

        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = {
                Text("Enviar prueba")
            },
            text = {
                Text(
                    "La prueba quedará pendiente de " +
                            "autorización por UTP."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmar = false

                        ejecutar {

                            repo.crear(
                                NuevaPruebaFinal(
                                    materia,
                                    titulo.trim(),
                                    objetivo.trim(),
                                    limite.toInt(),
                                    preguntas.toList()
                                )
                            )

                            modo = 0

                            lista = repo.listarDocente()

                            mensaje =
                                "Prueba enviada correctamente a UTP."
                        }
                    }
                ) {
                    Text("Enviar")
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

    // CONFIRMACIÓN PARA DESCARTAR BORRADOR

    if (salir) {

        AlertDialog(
            onDismissRequest = { salir = false },
            title = {
                Text("Descartar borrador")
            },
            text = {
                Text("Se perderán los cambios no guardados.")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        salir = false
                        modo = 0
                        cargar()
                    }
                ) {
                    Text("Descartar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { salir = false }
                ) {
                    Text("Continuar editando")
                }
            }
        )
    }
}

@Composable
private fun SelectorPrueba(
    valor: String,
    opciones: List<String>,
    cambiar: (String) -> Unit
) {

    var abierto by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            onClick = { abierto = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(valor)
        }

        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false }
        ) {

            opciones.forEach { opcion ->

                DropdownMenuItem(
                    text = {
                        Text(opcion)
                    },
                    onClick = {

                        cambiar(opcion)

                        abierto = false
                    }
                )
            }
        }
    }
}