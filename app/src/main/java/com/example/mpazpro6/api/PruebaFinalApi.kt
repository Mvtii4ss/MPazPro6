package com.example.mpazpro6.api

import com.example.mpazpro6.modelo.*
import retrofit2.http.*
import okhttp3.ResponseBody

interface PruebaFinalApi {
    @POST("api/docente/pruebas") suspend fun crearPrueba(@Body datos: NuevaPruebaFinal): DetallePruebaFinal
    @GET("api/docente/pruebas") suspend fun pruebasDocente(): List<PruebaFinalApiModelo>
    @GET("api/docente/pruebas/{id}") suspend fun detallePruebaDocente(@Path("id") id: Long): DetallePruebaFinal
    @PUT("api/docente/pruebas/{id}/intentos") suspend fun configurarPrueba(@Path("id") id: Long, @Body datos: LimitePrueba): PruebaFinalApiModelo
    @GET("api/utp/pruebas") suspend fun pruebasUtp(): List<PruebaFinalApiModelo>
    @GET("api/utp/pruebas/{id}") suspend fun detallePruebaUtp(@Path("id") id: Long): DetallePruebaFinal
    @PATCH("api/utp/pruebas/{id}/autorizar") suspend fun autorizarPrueba(@Path("id") id: Long): PruebaFinalApiModelo
    @GET("api/estudiante/pruebas") suspend fun pruebasEstudiante(@Query("asignatura") asignatura: String?): List<PruebaFinalApiModelo>
    @GET("api/estudiante/pruebas/{id}") suspend fun detallePruebaEstudiante(@Path("id") id: Long): DetallePruebaFinal
    @POST("api/estudiante/pruebas/{id}/intentos") suspend fun enviarPrueba(@Path("id") id: Long, @Body datos: EnvioPrueba): DetalleIntentoPrueba
    @GET("api/estudiante/pruebas/resultados") suspend fun resultadosPruebas(): List<IntentoPruebaApi>
    @GET("api/estudiante/pruebas/resultados/{id}") suspend fun detalleResultadoPrueba(@Path("id") id: Long): DetalleIntentoPrueba
    @GET("api/docente/pruebas/informes") suspend fun informesPruebas(): List<IntentoPruebaApi>
    @GET("api/docente/pruebas/informes/{id}") suspend fun detalleInformePrueba(@Path("id") id: Long): DetalleIntentoPrueba
    @PATCH("api/docente/pruebas/informes/{id}/validar") suspend fun validarInformePrueba(@Path("id") id: Long): IntentoPruebaApi
    @GET("api/docente/pruebas/informes/{id}/descargar") suspend fun descargarInformePrueba(@Path("id") id: Long): ResponseBody
}
