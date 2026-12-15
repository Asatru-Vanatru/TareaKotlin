package com.example.myapplication.ui

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.USUARIOS_BASE
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.SolicitudRepository
import com.example.myapplication.data.repository.UsuarioRepository
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    fun solicitud(id: Long, clienteId: Long) = SolicitudEntity(
        id = id, codigo = "SOL-$id", titulo = "t", descripcion = "d",
        categoria = "Reclamo", clienteId = clienteId
    )

    fun viewModel(rol: Rol): SolicitudViewModel {
        val solicitudes = mockk<SolicitudRepository> {
            every { solicitudes } returns flowOf(listOf(solicitud(1, 1), solicitud(2, 2)))
            every { historial } returns flowOf(emptyList())
        }
        val usuarios = mockk<UsuarioRepository> {
            every { usuarios } returns flowOf(emptyList())
        }
        return SolicitudViewModel(solicitudes, usuarios).apply {
            usarSesion(UsuarioEntity(id = 1, nombre = "u", clave = "c", rol = rol))
        }
    }

    "el cliente ve sus solicitudes en la lista" {
        val lista = viewModel(Rol.CLIENTE).solicitudes.first { it.isNotEmpty() }
        lista.map { it.id } shouldBe listOf(1L)
    }

    "soporte supervisa todas las solicitudes" {
        val lista = viewModel(Rol.SOPORTE).interacciones.first { it.isNotEmpty() }
        lista.map { it.id } shouldBe listOf(1L, 2L)
    }

    "el usuario base Soporte tiene el rol Soporte" {
        USUARIOS_BASE.single { it.nombre == "Soporte" }.rol shouldBe Rol.SOPORTE
    }
})
