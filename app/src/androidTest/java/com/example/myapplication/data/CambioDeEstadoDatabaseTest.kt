package com.example.myapplication.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.repository.ESTADO_ASIGNADA
import com.example.myapplication.data.repository.ESTADO_EN_PROCESO
import com.example.myapplication.data.repository.ESTADO_RESUELTA
import com.example.myapplication.data.repository.SolicitudRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Cambio de estado contra una base Room real, con permisos e historial. */
class CambioDeEstadoDatabaseTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val nombre = "prueba-estados.db"
    private lateinit var base: AppDatabase
    private lateinit var repositorio: SolicitudRepository

    @Before
    fun abrir() {
        context.deleteDatabase(nombre)
        base = AppDatabase.construir(context, nombre)
        repositorio = SolicitudRepository(
            base.solicitudDao(), base.historialDao(), base, base.usuarioDao()
        )
    }

    @After
    fun cerrar() {
        base.close()
        context.deleteDatabase(nombre)
    }

    private suspend fun idDe(nombreUsuario: String) =
        base.usuarioDao().buscarPorNombre(nombreUsuario)!!.id

    @Test
    fun flujoCompleto_respetaPermisos_yQuedaEnElHistorial() = runBlocking {
        val cliente = idDe("Cliente")
        val tecnico = idDe("Tecnico")
        val soporte = idDe("Soporte")

        repositorio.guardar(
            SolicitudEntity(
                codigo = "SOL-1", titulo = "t", descripcion = "d",
                categoria = "Consulta comercial", clienteId = cliente
            )
        )
        val id = base.solicitudDao().obtenerTodas().first().single().id

        // Sin tecnico asignado nadie cambia el estado.
        assertFalse(repositorio.cambiarEstado(soporte, id, ESTADO_EN_PROCESO))

        assertTrue(repositorio.asignarTecnico(soporte, id, tecnico))
        assertEquals(ESTADO_ASIGNADA, base.solicitudDao().obtenerPorId(id)!!.estado)

        // El cliente no puede; el tecnico a cargo si.
        assertFalse(repositorio.cambiarEstado(cliente, id, ESTADO_RESUELTA))
        assertTrue(repositorio.cambiarEstado(tecnico, id, ESTADO_EN_PROCESO))
        assertTrue(repositorio.cambiarEstado(tecnico, id, ESTADO_RESUELTA))
        assertEquals(ESTADO_RESUELTA, base.solicitudDao().obtenerPorId(id)!!.estado)

        val historial = base.historialDao().obtenerPorSolicitud(id).first()
        assertTrue(historial.any {
            it.estadoNuevo == ESTADO_RESUELTA && it.comentario == "Cambio de estado por Tecnico"
        })
    }

    @Test
    fun editar_noDevuelveLaSolicitudAUnEstadoAnterior() = runBlocking {
        val tecnico = idDe("Tecnico")
        val soporte = idDe("Soporte")

        repositorio.guardar(
            SolicitudEntity(codigo = "SOL-2", titulo = "t", descripcion = "d", categoria = "Reclamo")
        )
        val original = base.solicitudDao().obtenerTodas().first().single()
        repositorio.asignarTecnico(soporte, original.id, tecnico)
        repositorio.cambiarEstado(tecnico, original.id, ESTADO_RESUELTA)

        // El formulario trae el estado que tenia al abrirse ("Recibida").
        repositorio.guardar(original.copy(titulo = "titulo corregido"))

        val guardada = base.solicitudDao().obtenerPorId(original.id)!!
        assertEquals("titulo corregido", guardada.titulo)
        assertEquals(ESTADO_RESUELTA, guardada.estado)
        assertEquals(tecnico, guardada.tecnicoId)
    }
}
