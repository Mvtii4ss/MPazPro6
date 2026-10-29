
package com.example.mpazpro6.validaciones

object ValidacionLogin {

    fun validarUsuario(usuario: String): String? {
        return when {
            usuario.isBlank() -> "Debes ingresar tu usuario"
            usuario.length < 3 -> "El usuario debe tener al menos 3 caracteres"
            else -> null
        }
    }

    fun validarClave(clave: String): String? {
        return when {
            clave.isBlank() -> "Debes ingresar tu contraseña"
            else -> null
        }
    }
}
