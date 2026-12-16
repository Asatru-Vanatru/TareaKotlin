package com.example.myapplication.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.cargaDe
import com.example.myapplication.data.repository.puedeAsignar
import com.example.myapplication.data.repository.sugerirTecnico
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class AsignacionTest : StringSpec({
    fun usuario(id: Long, nombre: String, rol: Rol) =
        UsuarioEntity(id = id, nombre = nombre, clave = "c", rol = rol)

    fun solicitud(id: Long, tecnicoId: Long?, estado: String = "Asignada") = SolicitudEntity(
        id = id, codigo = "SOL-$id", titulo = "t", descripcion = "d",
        categoria = "Reclamo", estado = estado, tecnicoId = tecnicoId
    )

    val ana = usuario(1, "Ana", Rol.TECNICO)
    val beto = usuario(2, "Beto", Rol.TECNICO)

    "solo soporte y administrador pueden asignar" {
        puedeAsignar(usuario(3, "s", Rol.SOPORTE)) shouldBe true
        puedeAsignar(usuario(4, "a", Rol.ADMIN)) shouldBe true
        puedeAsignar(usuario(5, "t", Rol.TECNICO)) shouldBe false
        puedeAsignar(usuario(6, "c", Rol.CLIENTE)) shouldBe false
    }

    "la carga cuenta solo las solicitudes abiertas del tecnico" {
        val lista = listOf(
            solicitud(1, 1), solicitud(2, 1), solicitud(3, 1, estado = "Resuelta"),
            solicitud(4, 2)
        )
        cargaDe(ana, lista) shouldBe 2
        cargaDe(beto, lista) shouldBe 1
    }

    "se sugiere el tecnico con menos carga" {
        val lista = listOf(solicitud(1, 1), solicitud(2, 1), solicitud(3, 2))
        sugerirTecnico(listOf(ana, beto), lista) shouldBe beto
    }

    "con empate se sugiere el primero por nombre" {
        sugerirTecnico(listOf(beto, ana), emptyList()) shouldBe ana
    }

    "sin tecnicos no hay sugerencia" {
        sugerirTecnico(emptyList(), emptyList()) shouldBe null
    }
})
