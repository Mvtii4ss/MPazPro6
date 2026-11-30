package com.example.mpazpro6.viewmodel

import android.app.Application
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpazpro6.api.RetrofitClient
import com.example.mpazpro6.repositorio.MpazRepository
import com.example.mpazpro6.sesion.SesionHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = MpazRepository()
    private val sesionHelper = SesionHelper(application)
    private val roles = setOf("ESTUDIANTE", "DOCENTE", "UTP")

    var rol by mutableStateOf<String?>(null)
        private set
    var usuario by mutableStateOf<String?>(null)
        private set
    var restaurando by mutableStateOf(true)
        private set

    init {
        repositorio.cerrarSesion()
        viewModelScope.launch {
            try {
                val token = sesionHelper.obtenerToken()
                if (token != null) {
                    RetrofitClient.guardarToken(token)
                    // El servidor valida firma, expiración y autorización del JWT.
                    repositorio.obtenerContenidos()
                    val payload = JSONObject(String(Base64.decode(token.split('.')[1],
                        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8))
                    val rolValidado = payload.getJSONArray("rol").getString(0)
                    check(rolValidado in roles)
                    usuario = payload.getString("sub")
                    rol = rolValidado
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                cerrarSesion()
            } finally {
                restaurando = false
            }
        }
    }

    suspend fun iniciarSesion(nombre: String, clave: String, recordar: Boolean) {
        val sesion = repositorio.login(nombre, clave)
        if (sesion.rol !in roles) {
            cerrarSesion()
            throw IllegalStateException("Rol no reconocido")
        }
        try {
            if (recordar) sesionHelper.guardarToken(sesion.token)
            else sesionHelper.cerrarSesion()
        } catch (e: Exception) {
            cerrarSesion()
            throw e
        }
        usuario = sesion.usuario
        rol = sesion.rol
    }

    suspend fun registrar(nombre: String, clave: String) {
        repositorio.registro(nombre, clave)
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
        sesionHelper.cerrarSesion()
        usuario = null
        rol = null
    }
}

fun mensajeDeError(e: Exception): String = when (e) {
    is HttpException -> when (e.code()) {
        400 -> "Revisa los datos ingresados."
        401 -> "Credenciales incorrectas o sesión expirada."
        403 -> "No tienes permisos para esta operación."
        404 -> "El recurso no existe."
        409 -> "El usuario ya existe o se alcanzó el límite de intentos."
        else -> "Error del servidor (${e.code()})."
    }
    is IOException -> "No se pudo conectar al backend. Comprueba que esté funcionando."
    else -> "No se pudo completar la operación."
}
