
package com.example.mpazpro6.validaciones

object ValidacionIntentos {

    fun validar(cantidad: String): String? {
        if (cantidad.isBlank()) {
            return "Debes ingresar la cantidad de intentos"
        }

        val numero = cantidad.toIntOrNull()

        return when {
            numero == null ->
                "Ingresa un número válido"

            numero < 1 ->
                "Debe haber al menos un intento"

            else -> null
        }
    }
}
