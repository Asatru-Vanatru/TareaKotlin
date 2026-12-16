package com.example.myapplication.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.ESTADO_ASIGNADA
import com.example.myapplication.data.repository.ESTADO_EN_PROCESO
import com.example.myapplication.data.repository.ESTADO_RECIBIDA
import com.example.myapplication.data.repository.ESTADO_RESUELTA
import com.example.myapplication.data.repository.estadosSiguientes
import com.example.myapplication.data.repository.puedeCambiarEstado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

class EstadosTest : StringSpec({
    fun usuario(id: Long, rol: Rol) = UsuarioEntity(id = id, nombre = "u$id", clave = "c", rol = rol)

    val tecnico = usuario(1, Rol.TECNICO)
    val otroTecnico = usuario(2, Rol.TECNICO)
    val cliente = usuario(3, Rol.CLIENTE)
    val soporte = usuario(4, Rol.SOPORTE)
    val admin = usuario(5, Rol.ADMIN)

    fun solicitud(estado: String, tecnicoId: Long? = tecnico.id) = SolicitudEntity(
        id = 10, codigo = "SOL-10", titulo = "t", descripcion = "d",
        categoria = "Reclamo", estado = estado, clienteId = cliente.id, tecnicoId = tecnicoId
    )

    "el tecnico a cargo, soporte y el administrador cambian el estado" {
        val asignada = solicitud(ESTADO_ASIGNADA)
        puedeCambiarEstado(tecnico, asignada) shouldBe true
        puedeCambiarEstado(soporte, asignada) shouldBe true
        puedeCambiarEstado(admin, asignada) shouldBe true
    }

    "otro tecnico y el cliente no cambian el estado" {
        val asignada = solicitud(ESTADO_ASIGNADA)
        puedeCambiarEstado(otroTecnico, asignada) shouldBe false
        puedeCambiarEstado(cliente, asignada) shouldBe false
        estadosSiguientes(cliente, asignada).shouldBeEmpty()
    }

    "sin tecnico asignado nadie cambia el estado" {
        val recibida = solicitud(ESTADO_RECIBIDA, tecnicoId = null)
        puedeCambiarEstado(soporte, recibida) shouldBe false
        estadosSiguientes(admin, recibida).shouldBeEmpty()
    }

    "una asignada puede pasar a en proceso o a resuelta" {
        estadosSiguientes(tecnico, solicitud(ESTADO_ASIGNADA)) shouldBe
            listOf(ESTADO_EN_PROCESO, ESTADO_RESUELTA)
    }

    "una en proceso solo puede pasar a resuelta" {
        estadosSiguientes(tecnico, solicitud(ESTADO_EN_PROCESO)) shouldBe listOf(ESTADO_RESUELTA)
    }

    "una resuelta se reabre volviendo a en proceso" {
        estadosSiguientes(soporte, solicitud(ESTADO_RESUELTA)) shouldBe listOf(ESTADO_EN_PROCESO)
    }
})
