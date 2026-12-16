package com.example.myapplication.ui.roles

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RolesViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val tester = UsuarioEntity(id = 5, nombre = "Tester", clave = "c")

    fun repositorio(lista: List<UsuarioEntity> = listOf(tester)) = mockk<UsuarioRepository> {
        every { usuarios } returns flowOf(lista)
    }

    "expone la lista de usuarios del repositorio" {
        val vm = RolesViewModel(repositorio())
        vm.usuarios.first { it.isNotEmpty() } shouldBe listOf(tester)
    }

    "un cambio permitido avisa el nuevo rol" {
        val repo = repositorio()
        coEvery { repo.cambiarRol(1, 5, Rol.TECNICO) } returns true
        val vm = RolesViewModel(repo)

        vm.cambiarRol(1, tester, Rol.TECNICO)

        vm.mensaje.value shouldBe "Tester ahora es ${Rol.TECNICO.etiqueta}"
    }

    "un cambio rechazado avisa que no hay permiso" {
        val repo = repositorio()
        coEvery { repo.cambiarRol(any(), any(), any()) } returns false
        val vm = RolesViewModel(repo)

        vm.cambiarRol(3, tester, Rol.SOPORTE)

        vm.mensaje.value shouldBe "No tienes permiso para cambiar ese rol"
    }
})
