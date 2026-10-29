
package com.example.mpazpro6.validaciones

object ValidacionContenido {

    fun validarObjetivo(objetivo: String): String? {
        return when {
            objetivo.isBlank() ->
                "Debes ingresar un objetivo de aprendizaje"
            else -> null
        }
    }

    fun validarTitulo(titulo: String): String? {
        return when {
            titulo.isBlank() ->
                "Debes ingresar el título del contenido"
            else -> null
        }
    }

    fun validarDescripcion(descripcion: String): String? {
        return when {
            descripcion.isBlank() ->
                "Debes ingresar una descripción"
            else -> null
        }
    }
}
