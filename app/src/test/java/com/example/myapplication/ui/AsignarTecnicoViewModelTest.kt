package com.example.myapplication.ui

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AsignarTecnicoViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val soporte = UsuarioEntity(id = 1, nombre = "Soporte", clave = "c", rol = Rol.SOPORTE)
    val tecnico = UsuarioEntity(id = 2, nombre = "Tecnico", clave = "c", rol = Rol.TECNICO)
    val solicitud = SolicitudEntity(
        id = 7, codigo = "SOL-7", titulo = "t", descripcion = "d", categoria = "Reclamo"
    )

    fun viewModel(repositorio: SolicitudRepository): SolicitudViewModel {
        val usuarios = mockk<UsuarioRepository> {
            every { usuarios } returns flowOf(listOf(soporte, tecnico))
        }
        return SolicitudViewModel(repositorio, usuarios).apply { usarSesion(soporte) }
    }

    fun repositorio(): SolicitudRepository = mockk {
        every { solicitudes } returns flowOf(listOf(solicitud))
        every { historial } returns flowOf(emptyList())
    }

    "asignar llama al repositorio con el usuario que ingreso y avisa" {
        val repo = repositorio()
        coEvery { repo.asignarTecnico(1, 7, 2) } returns true

        val vm = viewModel(repo)
        vm.asignarTecnico(solicitud, tecnico)

        coVerify { repo.asignarTecnico(1, 7, 2) }
        vm.mensaje.value shouldBe "SOL-7 asignada a Tecnico"
    }

    "si no esta permitido avisa que no hay permiso" {
        val repo = repositorio()
        coEvery { repo.asignarTecnico(any(), any(), any()) } returns false

        val vm = viewModel(repo)
        vm.asignarTecnico(solicitud, tecnico)

        vm.mensaje.value shouldBe "No tienes permiso para asignar esa solicitud"
    }

})
