
package com.example.mpazpro6.validaciones

object ValidacionRegistro {

    fun validarUsuario(usuario: String): String? {
        return when {
            usuario.isBlank() ->
                "Debes ingresar un usuario"

            usuario.trim().length < 3 ->
                "El usuario debe tener al menos 3 caracteres"

            else -> null
        }
    }

    fun validarClave(clave: String): String? {
        return when {
            clave.isBlank() ->
                "Debes ingresar una contraseña"

            clave.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres"

            else -> null
        }
    }

    fun validarConfirmacion(
        clave: String,
        confirmacion: String
    ): String? {
        return when {
            confirmacion.isBlank() ->
                "Debes confirmar tu contraseña"

            clave != confirmacion ->
                "Las contraseñas no coinciden"

            else -> null
        }
    }
}
