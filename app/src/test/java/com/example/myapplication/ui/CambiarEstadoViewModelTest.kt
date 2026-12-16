package com.example.myapplication.ui

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.ESTADO_EN_PROCESO
import com.example.myapplication.data.repository.ESTADO_RESUELTA
import com.example.myapplication.data.repository.SolicitudRepository
import com.example.myapplication.data.repository.UsuarioRepository
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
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
class CambiarEstadoViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val tecnico = UsuarioEntity(id = 2, nombre = "Tecnico", clave = "c", rol = Rol.TECNICO)
    val solicitud = SolicitudEntity(
        id = 7, codigo = "SOL-7", titulo = "t", descripcion = "d",
        categoria = "Reclamo", estado = "Asignada", tecnicoId = tecnico.id
    )

    fun repositorio(): SolicitudRepository = mockk {
        every { solicitudes } returns flowOf(listOf(solicitud))
        every { historial } returns flowOf(emptyList())
    }

    fun viewModel(repositorio: SolicitudRepository): SolicitudViewModel {
        val usuarios = mockk<UsuarioRepository> {
            every { usuarios } returns flowOf(listOf(tecnico))
        }
        return SolicitudViewModel(repositorio, usuarios).apply { usarSesion(tecnico) }
    }

    "el tecnico a cargo ve los estados a los que puede pasar su solicitud" {
        val opciones = viewModel(repositorio()).opcionesDeEstado.first { it.isNotEmpty() }
        opciones[7L] shouldBe listOf(ESTADO_EN_PROCESO, ESTADO_RESUELTA)
    }

    "cambiar estado llama al repositorio con el usuario que ingreso y avisa" {
        val repo = repositorio()
        coEvery { repo.cambiarEstado(2, 7, ESTADO_RESUELTA) } returns true

        val vm = viewModel(repo)
        vm.cambiarEstado(solicitud, ESTADO_RESUELTA)

        coVerify { repo.cambiarEstado(2, 7, ESTADO_RESUELTA) }
        vm.mensaje.value shouldBe "SOL-7 pasó a Resuelta"
    }

    "si no esta permitido avisa que no hay permiso" {
        val repo = repositorio()
        coEvery { repo.cambiarEstado(any(), any(), any()) } returns false

        val vm = viewModel(repo)
        vm.cambiarEstado(solicitud, ESTADO_EN_PROCESO)

        vm.mensaje.value shouldBe "No tienes permiso para cambiar ese estado"
    }
})
