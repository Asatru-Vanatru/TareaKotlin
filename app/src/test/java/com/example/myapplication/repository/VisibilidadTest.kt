package com.example.myapplication.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.puedeVer
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class VisibilidadTest : StringSpec({
    fun usuario(id: Long, rol: Rol) =
        UsuarioEntity(id = id, nombre = "u$id", clave = "c", rol = rol)

    val solicitud = SolicitudEntity(
        codigo = "SOL-1", titulo = "t", descripcion = "d", categoria = "Reclamo",
        clienteId = 1, tecnicoId = 2
    )

    "el cliente ve solo lo que pidio" {
        puedeVer(usuario(1, Rol.CLIENTE), solicitud) shouldBe true
        puedeVer(usuario(3, Rol.CLIENTE), solicitud) shouldBe false
    }

    "el tecnico ve lo que tiene asignado" {
        puedeVer(usuario(2, Rol.TECNICO), solicitud) shouldBe true
        puedeVer(usuario(3, Rol.TECNICO), solicitud) shouldBe false
    }

    "soporte ve todo" {
        puedeVer(usuario(9, Rol.SOPORTE), solicitud) shouldBe true
    }

    "el administrador ve todo" {
        puedeVer(usuario(9, Rol.ADMIN), solicitud) shouldBe true
    }
})
