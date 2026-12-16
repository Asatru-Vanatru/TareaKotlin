package com.example.myapplication.ui.sesion

import androidx.lifecycle.SavedStateHandle
import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val cliente = UsuarioEntity(id = 3, nombre = "Cliente", clave = "Cliente")

    fun repositorio(): UsuarioRepository = mockk {
        coEvery { autenticar("Cliente", "Cliente") } returns cliente
        coEvery { autenticar(any(), neq("Cliente")) } returns null
        every { observarUsuario(3) } returns MutableStateFlow(cliente)
    }

    "al inicio no hay usuario ni error" {
        val vm = SesionViewModel(repositorio(), SavedStateHandle())
        vm.uiState.value shouldBe SesionUiState()
    }

    "con credenciales correctas ingresa y recuerda al usuario" {
        val estado = SavedStateHandle()
        val vm = SesionViewModel(repositorio(), estado)

        vm.iniciarSesion("Cliente", "Cliente")

        vm.uiState.value.usuario shouldBe cliente
        vm.uiState.value.error shouldBe null
        estado.get<Long>("usuarioId") shouldBe 3L
    }

    "con credenciales incorrectas muestra el error y no recuerda a nadie" {
        val estado = SavedStateHandle()
        val vm = SesionViewModel(repositorio(), estado)

        vm.iniciarSesion("Cliente", "mala")

        vm.uiState.value.usuario shouldBe null
        vm.uiState.value.error shouldBe "Usuario o contraseña incorrectos"
        estado.get<Long>("usuarioId") shouldBe null
    }

    "limpiarError quita el mensaje" {
        val vm = SesionViewModel(repositorio(), SavedStateHandle())
        vm.iniciarSesion("Cliente", "mala")

        vm.limpiarError()

        vm.uiState.value.error shouldBe null
    }

    "cerrar sesion vuelve al estado inicial y olvida al usuario" {
        val estado = SavedStateHandle()
        val vm = SesionViewModel(repositorio(), estado)
        vm.iniciarSesion("Cliente", "Cliente")

        vm.cerrarSesion()

        vm.uiState.value shouldBe SesionUiState()
        estado.get<Long>("usuarioId") shouldBe null
    }

    "si Android recrea el proceso, la sesion guardada se recupera" {
        val estado = SavedStateHandle(mapOf("usuarioId" to 3L))

        val vm = SesionViewModel(repositorio(), estado)

        vm.uiState.value.usuario shouldBe cliente
    }

    "un cambio de rol en la base se refleja en la sesion" {
        val promovido = cliente.copy(rol = Rol.TECNICO)
        val repo = mockk<UsuarioRepository> {
            coEvery { autenticar("Cliente", "Cliente") } returns cliente
            every { observarUsuario(3) } returns flowOf(cliente, promovido)
        }
        val vm = SesionViewModel(repo, SavedStateHandle())

        vm.iniciarSesion("Cliente", "Cliente")

        vm.uiState.value.usuario?.rol shouldBe Rol.TECNICO
    }
})
