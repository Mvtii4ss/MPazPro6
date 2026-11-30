package com.example.mpazpro6.sesion

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SesionHelper(context: Context) {
    private val preferencias = context.getSharedPreferences("sesion_mpaz", Context.MODE_PRIVATE)
    private val alias = "mpaz_token_v1"

    private fun clave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existente = almacen.getKey(alias, null) as? SecretKey
        if (existente != null) return existente
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build())
        }.generateKey()
    }

    fun guardarToken(token: String) {
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.ENCRYPT_MODE, clave())
        val cifrado = cifrador.doFinal(token.toByteArray(Charsets.UTF_8))
        preferencias.edit {
            clear()
            putString("token_cifrado", Base64.encodeToString(cifrado, Base64.NO_WRAP))
            putString("iv", Base64.encodeToString(cifrador.iv, Base64.NO_WRAP))
        }
    }

    fun obtenerToken(): String? {
        val token = preferencias.getString("token_cifrado", null) ?: return null
        val iv = preferencias.getString("iv", null) ?: return null
        val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
        cifrador.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)))
        return cifrador.doFinal(Base64.decode(token, Base64.NO_WRAP)).toString(Charsets.UTF_8)
    }

    fun cerrarSesion() { preferencias.edit { clear() } }
}
