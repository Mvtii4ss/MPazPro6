package com.example.mpazpro6.api

import com.example.mpazpro6.modelo.*
import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.*

interface AcademicoApi {
    @GET("api/{rol}/asignaturas") suspend fun asignaturas(@Path("rol") rol: String): List<AsignaturaApi>
    @GET("api/{rol}/asignaturas/{id}/unidades") suspend fun unidades(@Path("rol") rol: String, @Path("id") id: Long): List<UnidadApi>
    @GET("api/{rol}/unidades/{id}") suspend fun unidad(@Path("rol") rol: String, @Path("id") id: Long): UnidadApi
    @GET("api/{rol}/unidades/{id}/recursos") suspend fun recursos(@Path("rol") rol: String, @Path("id") id: Long): List<RecursoApi>
    @POST("api/docente/unidades") suspend fun crearUnidad(@Body datos: NuevaUnidadApi): UnidadApi
    @POST("api/docente/unidades/{id}/editar") suspend fun editarUnidad(@Path("id") id: Long, @Body datos: CambioUnidadApi): SolicitudCambioApi
    @GET("api/utp/unidades") suspend fun unidadesUtp(@Query("estado") estado: String? = null): List<UnidadApi>
    @PATCH("api/utp/unidades/{id}/autorizar") suspend fun aprobarUnidad(@Path("id") id: Long): UnidadApi
    @PATCH("api/utp/unidades/{id}/rechazar") suspend fun rechazarUnidad(@Path("id") id: Long, @Body datos: RevisionApi): UnidadApi
    @Multipart @POST("api/docente/unidades/{id}/materiales") suspend fun crearMaterial(@Path("id") id: Long, @Part("titulo") titulo: RequestBody, @Part("descripcion") descripcion: RequestBody, @Part archivo: MultipartBody.Part?): RecursoApi
    @Multipart @POST("api/docente/materiales/{id}/editar") suspend fun editarMaterial(@Path("id") id: Long, @Part("titulo") titulo: RequestBody, @Part("descripcion") descripcion: RequestBody, @Part archivo: MultipartBody.Part?): SolicitudCambioApi
    @GET("api/{rol}/materiales/{id}") suspend fun material(@Path("rol") rol: String, @Path("id") id: Long): RecursoApi
    @Streaming @GET("api/{rol}/materiales/{id}/descargar") suspend fun descargarMaterial(@Path("rol") rol: String, @Path("id") id: Long): ResponseBody
    @POST("api/estudiante/materiales/{id}/revisar") suspend fun marcarRevisado(@Path("id") id: Long): AvanceUnidadApi
    @POST("api/docente/actividades/{id}/editar") suspend fun editarActividad(@Path("id") id: Long, @Body datos: NuevoContenido): SolicitudCambioApi
    @POST("api/docente/pruebas/{id}/editar") suspend fun editarPrueba(@Path("id") id: Long, @Body datos: NuevaPruebaFinal): SolicitudCambioApi
    @POST("api/docente/recursos/{tipo}/{id}/eliminar") suspend fun solicitarEliminar(@Path("tipo") tipo: String, @Path("id") id: Long): SolicitudCambioApi
    @GET("api/utp/recursos") suspend fun recursosUtp(@Query("tipo") tipo: String? = null, @Query("estado") estado: String? = null): List<RecursoApi>
    @PATCH("api/utp/recursos/{tipo}/{id}/autorizar") suspend fun aprobarRecurso(@Path("tipo") tipo: String, @Path("id") id: Long): RecursoApi
    @PATCH("api/utp/recursos/{tipo}/{id}/rechazar") suspend fun rechazarRecurso(@Path("tipo") tipo: String, @Path("id") id: Long, @Body datos: RevisionApi): RecursoApi
    @GET("api/{rol}/solicitudes") suspend fun solicitudes(@Path("rol") rol: String): List<SolicitudCambioApi>
    @GET("api/utp/solicitudes/{id}") suspend fun detalleSolicitud(@Path("id") id: Long): JsonObject
    @PATCH("api/utp/solicitudes/{id}/autorizar") suspend fun aprobarSolicitud(@Path("id") id: Long): SolicitudCambioApi
    @PATCH("api/utp/solicitudes/{id}/rechazar") suspend fun rechazarSolicitud(@Path("id") id: Long, @Body datos: RevisionApi): SolicitudCambioApi
    @GET("api/estudiante/progreso") suspend fun miProgreso(): List<AvanceAsignaturaApi>
    @GET("api/estudiante/unidades/{id}/progreso") suspend fun progresoUnidad(@Path("id") id: Long): AvanceUnidadApi
    @GET("api/docente/estudiantes") suspend fun estudiantes(): List<EstudianteApi>
    @GET("api/docente/estudiantes/{id}/progreso") suspend fun progresoEstudiante(@Path("id") id: Long): List<AvanceAsignaturaApi>
    @GET("api/docente/recursos/{tipo}/{id}/estudiantes") suspend fun seguimiento(@Path("tipo") tipo: String, @Path("id") id: Long): List<SeguimientoApi>
}
