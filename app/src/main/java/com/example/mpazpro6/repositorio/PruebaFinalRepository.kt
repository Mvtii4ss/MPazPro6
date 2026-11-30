package com.example.mpazpro6.repositorio

import com.example.mpazpro6.api.RetrofitClient
import com.example.mpazpro6.modelo.*

class PruebaFinalRepository {
    private val api = RetrofitClient.api
    suspend fun crear(datos: NuevaPruebaFinal) = api.crearPrueba(datos)
    suspend fun listarDocente() = api.pruebasDocente()
    suspend fun detalleDocente(id: Long) = api.detallePruebaDocente(id)
    suspend fun configurarIntentos(id: Long, maxIntentos: Int) = api.configurarPrueba(id, LimitePrueba(maxIntentos))
    suspend fun listarUtp() = api.pruebasUtp()
    suspend fun detalleUtp(id: Long) = api.detallePruebaUtp(id)
    suspend fun autorizar(id: Long) = api.autorizarPrueba(id)
    suspend fun listarEstudiante(asignatura: String? = null) = api.pruebasEstudiante(asignatura)
    suspend fun detalleEstudiante(id: Long) = api.detallePruebaEstudiante(id)
    suspend fun enviar(id: Long, respuestas: List<SeleccionPrueba>) = api.enviarPrueba(id, EnvioPrueba(respuestas))
    suspend fun resultados() = api.resultadosPruebas()
    suspend fun detalleResultado(id: Long) = api.detalleResultadoPrueba(id)
    suspend fun informes() = api.informesPruebas()
    suspend fun detalleInforme(id: Long) = api.detalleInformePrueba(id)
    suspend fun validarInforme(id: Long) = api.validarInformePrueba(id)
    suspend fun descargarInforme(id: Long): ByteArray = api.descargarInformePrueba(id).use { it.bytes() }
}
