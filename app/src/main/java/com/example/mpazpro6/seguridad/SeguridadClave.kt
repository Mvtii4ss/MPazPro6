package com.example.mpazpro6.seguridad

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SeguridadClave {

    private const val ITERACIONES = 200000

    fun generarHash(contrasena: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val spec = PBEKeySpec(
            contrasena.toCharArray(),
            salt,
            ITERACIONES,
            256
        )
        val hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA1")
            .generateSecret(spec)
            .encoded

        spec.clearPassword()

        val saltTexto = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashTexto = Base64.encodeToString(hash, Base64.NO_WRAP)

        return "$saltTexto:$hashTexto"
    }


    fun verificar(contrasena: String, valorGuardado: String): Boolean {
        return try {
            val partes = valorGuardado.split(":")
            if (partes.size != 2) return false

            val salt = Base64.decode(partes[0], Base64.NO_WRAP)
            val hashGuardado = Base64.decode(partes[1], Base64.NO_WRAP)

            val spec = PBEKeySpec(
                contrasena.toCharArray(),
                salt,
                ITERACIONES,
                hashGuardado.size * 8
            )

            val hashIngresado = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded

            spec.clearPassword()

            MessageDigest.isEqual(hashGuardado, hashIngresado)
        } catch (e: Exception) {
            false
        }
    }


}