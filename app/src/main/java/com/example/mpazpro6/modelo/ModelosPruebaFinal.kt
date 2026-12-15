package com.example.mpazpro6.modelo

data class NuevaPreguntaPrueba(val pregunta: String, val alternativaA: String, val alternativaB: String, val alternativaC: String, val alternativaD: String, val respuestaCorrecta: String)
data class NuevaPruebaFinal(val asignatura: String, val titulo: String, val objetivo: String, val maxIntentos: Int, val preguntas: List<NuevaPreguntaPrueba>, val unidadId: Long? = null)
data class LimitePrueba(val maxIntentos: Int)
data class SeleccionPrueba(val preguntaId: Long, val respuesta: String)
data class EnvioPrueba(val respuestas: List<SeleccionPrueba>)
data class PreguntaPruebaApi(val id: Long, val orden: Int, val pregunta: String, val alternativaA: String, val alternativaB: String, val alternativaC: String, val alternativaD: String, val respuestaCorrecta: String?)
data class PruebaFinalApiModelo(val id: Long, val asignatura: String, val titulo: String, val objetivo: String, val estado: String, val maxIntentos: Int, val creador: String, val cantidadPreguntas: Int, val intentosUtilizados: Long, val unidadId: Long? = null)
data class DetallePruebaFinal(val prueba: PruebaFinalApiModelo, val preguntas: List<PreguntaPruebaApi>)
data class RespuestaPruebaApi(val preguntaId: Long, val orden: Int, val pregunta: String, val alternativaA: String, val alternativaB: String, val alternativaC: String, val alternativaD: String, val respuesta: String, val correcta: Boolean, val respuestaCorrecta: String?)
data class IntentoPruebaApi(val id: Long, val pruebaId: Long, val estudiante: String, val asignatura: String, val titulo: String, val objetivo: String, val intento: Int, val correctas: Int, val incorrectas: Int, val rendimiento: Int, val estado: String, val docente: String?, val fecha: String, val maxIntentos: Int, val fortaleza: String, val reforzar: String)
data class DetalleIntentoPrueba(val intento: IntentoPruebaApi, val respuestas: List<RespuestaPruebaApi>)
