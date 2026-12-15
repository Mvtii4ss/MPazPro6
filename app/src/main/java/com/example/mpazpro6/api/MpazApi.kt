package com.example.mpazpro6.api

import com.example.mpazpro6.modelo.*
import okhttp3.ResponseBody
import retrofit2.http.*

interface MpazApi : PruebaFinalApi, AcademicoApi {

    // AUTENTICACION

    @POST("api/auth/login")
    suspend fun login(
        @Body datos: Credenciales
    ): SesionApi

    @POST("api/auth/registro")
    suspend fun registro(
        @Body datos: Credenciales
    ): MensajeApi


    // CONTENIDOS

    @GET("api/contenidos")
    suspend fun obtenerContenidos(): List<ContenidoApi>

    @GET("api/contenidos/asignatura")
    suspend fun contenidosPorAsignatura(
        @Query("asignatura") asignatura: String
    ): List<ContenidoApi>


    // DOCENTE

    @POST("api/docente/contenidos")
    suspend fun crearContenido(
        @Body contenido: NuevoContenido
    ): ContenidoApi

    @PUT("api/docente/contenidos/{id}/intentos")
    suspend fun configurarIntentos(
        @Path("id") id: Long,
        @Body datos: ConfigurarIntentos
    ): ContenidoApi

    @GET("api/docente/informes")
    suspend fun consultarInformes(): List<InformeApi>

    @PATCH("api/docente/informes/{id}/validar")
    suspend fun validarInforme(
        @Path("id") id: Long
    ): InformeApi

    @GET("api/docente/informes/{id}/descargar")
    suspend fun descargarInforme(
        @Path("id") id: Long
    ): ResponseBody


    // UTP

    @GET("api/utp/contenidos")
    suspend fun contenidosPendientes(): List<ContenidoApi>

    @GET("api/utp/contenidos/{id}/revision")
    suspend fun revisarContenido(
        @Path("id") id: Long
    ): RevisionContenido

    @PATCH("api/utp/contenidos/{id}/autorizar")
    suspend fun autorizarContenido(
        @Path("id") id: Long
    ): ContenidoApi


    // ESTUDIANTE

    @POST("api/estudiante/actividades")
    suspend fun realizarActividad(
        @Body respuesta: RespuestaActividad
    ): ResultadoActividad

    @GET("api/estudiante/resultados")
    suspend fun consultarResultados():
            List<ResultadoEstudiante>
}