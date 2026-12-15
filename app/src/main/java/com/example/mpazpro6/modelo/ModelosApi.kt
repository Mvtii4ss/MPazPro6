package com.example.mpazpro6.modelo

data class Credenciales(
    val usuario: String,
    val clave: String
)

data class SesionApi(
    val token: String,
    val usuario: String,
    val rol: String
)

data class MensajeApi(
    val mensaje: String
)

data class ContenidoApi(
    val id: Long,
    val asignatura: String,
    val objetivo: String,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    val alternativaA: String,
    val alternativaB: String,
    val alternativaC: String,
    val alternativaD: String,
    val estado: String,
    val maxIntentos: Int,
    val unidad: UnidadApi? = null,
    val fechaCreacion: String? = null
)

data class NuevoContenido(
    val asignatura: String,
    val objetivo: String,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    val alternativaA: String,
    val alternativaB: String,
    val alternativaC: String,
    val alternativaD: String,
    val respuestaCorrecta: String,
    val unidadId: Long? = null
)

data class ConfigurarIntentos(
    val maxIntentos: Int
)

data class RespuestaActividad(
    val contenidoId: Long,
    val respuesta: String
)

data class ResultadoActividad(
    val id: Long,
    val correcta: Boolean,
    val correctas: Int,
    val incorrectas: Int,
    val rendimiento: Int,
    val intento: Int,
    val maxIntentos: Int
)

data class ResultadoEstudiante(
    val id: Long,
    val asignatura: String,
    val titulo: String,
    val correctas: Int,
    val incorrectas: Int,
    val rendimiento: Int,
    val intento: Int
)

data class InformeApi(
    val id: Long,
    val estudiante: String,
    val contenidoId: Long,
    val asignatura: String,
    val objetivo: String,
    val titulo: String,
    val respuesta: String,
    val correctas: Int,
    val incorrectas: Int,
    val rendimiento: Int,
    val intento: Int,
    val fortaleza: String,
    val reforzar: String,
    val estado: String,
    val docente: String?,
    val fecha: String
)

data class RevisionContenido(
    val contenido: ContenidoApi,
    val respuestaCorrecta: String
)