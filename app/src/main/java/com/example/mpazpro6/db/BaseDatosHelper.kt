package com.example.mpazpro6.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.mpazpro6.seguridad.SeguridadClave

class BaseDatosHelper(context: Context) :
    SQLiteOpenHelper(context, "mpazpro6.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        val crearTablaUsuarios = """
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario TEXT NOT NULL UNIQUE,
                clave_hash TEXT NOT NULL,
                rol TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(crearTablaUsuarios)
    }


    fun crearUsuariosDemo() {

        val db = writableDatabase

        val usuarios = listOf(
            Triple("estudiante1", "Alumno2026!", "Estudiante"),
            Triple("profesor1", "Profe2026!", "Docente"),
            Triple("utp1", "Utp2026!", "UTP")
        )

        for ((usuario, contrasena, rol) in usuarios) {

            val valores = ContentValues()

            valores.put("usuario", usuario)
            valores.put(
                "clave_hash",
                SeguridadClave.generarHash(contrasena)
            )
            valores.put("rol", rol)

            db.insertWithOnConflict(
                "usuarios",
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )
        }
    }



    fun registrarUsuario(
        usuario: String,
        contrasena: String
    ): Boolean {
        val nombreUsuario = usuario.trim()
        if(nombreUsuario.isBlank() || contrasena.isBlank()){
            return false
        }
        val valores = ContentValues()

        valores.put("usuario", nombreUsuario)
        valores.put("clave_hash", SeguridadClave.generarHash(contrasena))
        valores.put("rol", "Estudiante")

        val db = writableDatabase

        val resultado = db.insertWithOnConflict(
            "usuarios",
            null,
            valores,
            SQLiteDatabase.CONFLICT_IGNORE
        )

        return resultado != -1L
    }


    fun autenticarUsuario(
        usuario: String,
        contrasena: String
    ): String? {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT clave_hash, rol FROM usuarios WHERE usuario = ?",
            arrayOf(usuario.trim())
        )

        cursor.use {
            if (it.moveToFirst()) {

                val hashGuardado = it.getString(0)
                val rol = it.getString(1)

                if (SeguridadClave.verificar(contrasena, hashGuardado)) {
                    return rol
                }
            }
        }

        return null
    }


    fun obtenerRolUsuario(usuario: String): String? {
        val db = readableDatabase

        db.rawQuery(
            "SELECT rol FROM usuarios WHERE usuario = ?",
            arrayOf(usuario.trim())
        ).use { cursor ->
            return if (cursor.moveToFirst()) {
                cursor.getString(0)
            } else {
                null
            }
        }
    }




    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Aquí gestionaremos futuras actualizaciones
        // de la estructura de la base de datos.
    }
}