package com.example.myapplication.repository

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.local.USUARIOS_BASE
import com.example.myapplication.data.local.sembrarUsuarios
import io.mockk.mockk
import io.mockk.verify
import io.kotest.core.spec.style.StringSpec

class UsuariosBaseTest : StringSpec({
    "sembrar inserta cada usuario base sin pisar los existentes" {
        val db = mockk<SupportSQLiteDatabase>(relaxed = true)

        sembrarUsuarios(db)

        verify(exactly = USUARIOS_BASE.size) {
            db.execSQL(match { it.startsWith("INSERT OR IGNORE INTO usuarios") }, any())
        }
    }
})
