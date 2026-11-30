package com.example.mpazpro6.repositorio

import com.example.mpazpro6.api.RetrofitClient
import com.example.mpazpro6.modelo.*

class MpazRepository {

    private val api = RetrofitClient.api

    suspend fun login(
        usuario: String,
        clave: String
    ): SesionApi {

        val sesion = api.login(
            Credenciales(usuario, clave)
        )

        RetrofitClient.guardarToken(sesion.token)

        return sesion
    }

    suspend fun registro(
        usuario: String,
        clave: String
    ) = api.registro(
        Credenciales(usuario, clave)
    )

    fun cerrarSesion() {
        RetrofitClient.eliminarToken()
    }

    suspend fun obtenerContenidos() =
        api.obtenerContenidos()

    suspend fun contenidosPorAsignatura(
        asignatura: String
    ) = api.contenidosPorAsignatura(asignatura)

    suspend fun crearContenido(
        contenido: NuevoContenido
    ) = api.crearContenido(contenido)

    suspend fun configurarIntentos(
        id: Long,
        maxIntentos: Int
    ) = api.configurarIntentos(
        id,
        ConfigurarIntentos(maxIntentos)
    )

    suspend fun contenidosPendientes() =
        api.contenidosPendientes()

    suspend fun revisarContenido(id: Long) =
        api.revisarContenido(id)

    suspend fun autorizarContenido(id: Long) =
        api.autorizarContenido(id)

    suspend fun realizarActividad(
        contenidoId: Long,
        respuesta: String
    ) = api.realizarActividad(
        RespuestaActividad(
            contenidoId,
            respuesta
        )
    )

    suspend fun consultarResultados() =
        api.consultarResultados()

    suspend fun consultarInformes() =
        api.consultarInformes()

    suspend fun validarInforme(id: Long) =
        api.validarInforme(id)

    suspend fun descargarInforme(
        id: Long
    ): ByteArray {

        return api.descargarInforme(id).use {
            it.bytes()
        }
    }
}