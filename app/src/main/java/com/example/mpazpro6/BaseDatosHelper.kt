
package com.example.mpazpro6

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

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

    fun crearUsuariosDemo(){
        val db = writableDatabase
        val usuarios = listOf(
            Triple(
                "estudiante1",
                "UFFJ8zzW2zZwx768NEofhg==:vOl8VYwI3MjtOsPczfK+/IppN3M/pAlSOI5lZHbQLpM=",
                "Estudiante"
            ),
            Triple(
                "profesor1",
                "aEutnBRcFUfzHmP4Qzu+Lg==:5h5p+5eRNfELkZHrM2A+Q/xNexUVHU5i/iI0ww7HhMU=",
                "Docente"
            ),
            Triple(
                "utp1",
                "pIvh9wAEPFm/3KNnwPizbg==:7OIJbv1trJQZIUy3ue5qVV1yVY8HVc6hkhCi0OVYnpI=",
                "UTP"
            )
        )

        for ((usuario, claveHash, rol) in usuarios) {
            val valores = ContentValues()

            valores.put("usuario", usuario)
            valores.put("clave_hash", claveHash)
            valores.put("rol", rol)

            db.insertWithOnConflict(
                "usuarios",
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            db.update(
                "usuarios",
                valores,
                "usuario = ? AND clave_hash = ?",
                arrayOf(usuario, "SIN_CONFIGURAR")
            )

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

