package com.example.myapplication.repository

import androidx.room.withTransaction
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.HistorialDao
import com.example.myapplication.data.local.HistorialEntity
import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudDao
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioDao
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.SolicitudRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf

class SolicitudRepositoryTest : StringSpec({

    val soporte = UsuarioEntity(id = 1, nombre = "Soporte", clave = "c", rol = Rol.SOPORTE)
    val admin = UsuarioEntity(id = 2, nombre = "Amanda", clave = "c", rol = Rol.ADMIN, protegido = true)
    val cliente = UsuarioEntity(id = 3, nombre = "Cliente", clave = "c")
    val tecnico = UsuarioEntity(id = 4, nombre = "Tecnico", clave = "c", rol = Rol.TECNICO)
    val otroCliente = UsuarioEntity(id = 5, nombre = "Tester", clave = "c")

    fun nueva(estado: String = "Recibida", tecnicoId: Long? = null) = SolicitudEntity(
        id = 7, codigo = "SOL-7", titulo = "t", descripcion = "d", categoria = "Reclamo",
        estado = estado, clienteId = 3, tecnicoId = tecnicoId
    )

    class Contexto {
        val dao = mockk<SolicitudDao>(relaxed = true)
        val historialDao = mockk<HistorialDao>(relaxed = true)
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        val bd = mockk<AppDatabase>(relaxed = true)
        val repo: SolicitudRepository

        init {
            mockkStatic("androidx.room.RoomDatabaseKt")
            // withTransaction ejecuta el bloque tal cual, como si la transaccion saliera bien.
            coEvery { bd.withTransaction(any<suspend () -> Any>()) } coAnswers {
                secondArg<suspend () -> Any>().invoke()
            }
            usuarios(soporte, admin, cliente, tecnico, otroCliente)
            every { dao.obtenerTodas() } returns flowOf(emptyList())
            every { historialDao.obtenerHistorial() } returns flowOf(emptyList())
            repo = SolicitudRepository(dao, historialDao, bd, usuarioDao)
        }

        fun usuarios(vararg lista: UsuarioEntity) {
            lista.forEach { coEvery { usuarioDao.obtenerPorId(it.id) } returns it }
        }
    }

    afterSpec {
        unmockkStatic("androidx.room.RoomDatabaseKt")
        clearAllMocks()
    }


    "obtenerPorId y eliminar delegan en el DAO" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva()
        c.repo.obtenerPorId(7)?.codigo shouldBe "SOL-7"
        val solicitud = nueva()
        c.repo.eliminar(solicitud)
        coVerify { c.dao.eliminar(solicitud) }
    }

    "guardar una solicitud nueva la inserta y deja el primer movimiento" {
        val c = Contexto()
        coEvery { c.dao.insertar(any()) } returns 9L
        val historial = slot<HistorialEntity>()
        coEvery { c.historialDao.insertar(capture(historial)) } returns Unit

        c.repo.guardar(nueva().copy(id = 0))

        coVerify { c.dao.insertar(any()) }
        historial.captured.solicitudId shouldBe 9L
        historial.captured.estadoAnterior shouldBe "Sin estado"
        historial.captured.estadoNuevo shouldBe "Recibida"
        historial.captured.comentario shouldBe "Solicitud creada"
    }

    "editar conserva el cliente y el tecnico originales y anota el cambio" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva(estado = "Asignada", tecnicoId = 4)
        val guardada = slot<SolicitudEntity>()
        val historial = slot<HistorialEntity>()
        coEvery { c.dao.actualizar(capture(guardada)) } returns Unit
        coEvery { c.historialDao.insertar(capture(historial)) } returns Unit

        c.repo.guardar(nueva(estado = "Resuelta").copy(clienteId = 99, tecnicoId = null))

        guardada.captured.clienteId shouldBe 3L
        guardada.captured.tecnicoId shouldBe 4L
        historial.captured.estadoAnterior shouldBe "Asignada"
        historial.captured.estadoNuevo shouldBe "Resuelta"
        historial.captured.comentario shouldBe "Solicitud modificada"
    }

    "editar una solicitud que ya no existe actualiza sin dejar historial" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns null

        c.repo.guardar(nueva())

        coVerify { c.dao.actualizar(any()) }
        coVerify(exactly = 0) { c.historialDao.insertar(any()) }
    }

    "soporte asigna un tecnico: pasa a Asignada y queda en el historial" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva()
        val guardada = slot<SolicitudEntity>()
        val historial = slot<HistorialEntity>()
        coEvery { c.dao.actualizar(capture(guardada)) } returns Unit
        coEvery { c.historialDao.insertar(capture(historial)) } returns Unit

        c.repo.asignarTecnico(soporte.id, 7, tecnico.id) shouldBe true

        guardada.captured.tecnicoId shouldBe 4L
        guardada.captured.estado shouldBe "Asignada"
        historial.captured.estadoAnterior shouldBe "Recibida"
        historial.captured.estadoNuevo shouldBe "Asignada"
        historial.captured.comentario shouldBe "Asignada a Tecnico"
    }

    "reasignar no cambia el estado y lo anota como Reasignada" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva(estado = "En proceso", tecnicoId = 8)
        val guardada = slot<SolicitudEntity>()
        val historial = slot<HistorialEntity>()
        coEvery { c.dao.actualizar(capture(guardada)) } returns Unit
        coEvery { c.historialDao.insertar(capture(historial)) } returns Unit

        c.repo.asignarTecnico(admin.id, 7, tecnico.id) shouldBe true

        guardada.captured.estado shouldBe "En proceso"
        historial.captured.comentario shouldBe "Reasignada a Tecnico"
    }

    "un cliente no puede asignar" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva()

        c.repo.asignarTecnico(cliente.id, 7, tecnico.id) shouldBe false

        coVerify(exactly = 0) { c.dao.actualizar(any()) }
    }

    "solo se asigna a usuarios con rol Tecnico" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva()

        c.repo.asignarTecnico(soporte.id, 7, otroCliente.id) shouldBe false
    }

    "si el actor, el tecnico o la solicitud no existen no se asigna" {
        val c = Contexto()
        coEvery { c.dao.obtenerPorId(7) } returns nueva()
        coEvery { c.usuarioDao.obtenerPorId(100) } returns null

        c.repo.asignarTecnico(100, 7, tecnico.id) shouldBe false
        c.repo.asignarTecnico(soporte.id, 7, 100) shouldBe false

        coEvery { c.dao.obtenerPorId(8) } returns null
        c.repo.asignarTecnico(soporte.id, 8, tecnico.id) shouldBe false
        coVerify(exactly = 0) { c.dao.actualizar(any()) }
    }
})
