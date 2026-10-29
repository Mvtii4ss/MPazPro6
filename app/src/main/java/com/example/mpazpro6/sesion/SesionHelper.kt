package com.example.mpazpro6.sesion

import android.content.Context
import androidx.core.content.edit

class SesionHelper(context: Context) {

    private val preferencias = context.getSharedPreferences(
        "sesion_mpaz",
        Context.MODE_PRIVATE
    )

    fun guardarSesion(usuario: String, rol: String) {
        preferencias.edit {
            putString("usuario", usuario)
            putString("rol", rol)
        }
    }

    fun obtenerUsuario(): String? {
        return preferencias.getString("usuario", null)
    }

    fun obtenerRol(): String? {
        return preferencias.getString("rol", null)
    }

    fun cerrarSesion() {
        preferencias.edit {
            clear()
        }
    }
}
