package com.example.myapplication.ui.clima

import com.example.myapplication.data.device.ProveedorUbicacion
import com.example.myapplication.data.device.Ubicacion
import com.example.myapplication.data.model.CurrentWeather
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.data.repository.WeatherRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val rancagua = Ubicacion(-34.17, -70.74, "Rancagua, Chile")
    val clima = WeatherResponse(
        current = CurrentWeather(21.0, 40, 0, 5.0, "2026-12-15T12:00"),
        timezone = "America/Santiago"
    )

    fun viewModel(ubicacion: Ubicacion?, repositorio: WeatherRepository): WeatherViewModel {
        val proveedor = mockk<ProveedorUbicacion>()
        coEvery { proveedor.actual() } returns ubicacion
        return WeatherViewModel(repositorio, proveedor)
    }

    "con ubicacion consulta el clima de ese lugar" {
        val repositorio = mockk<WeatherRepository>()
        coEvery { repositorio.getWeather(rancagua) } returns clima

        val vm = viewModel(rancagua, repositorio)
        vm.cargarClima()

        vm.uiState.value.ubicacion shouldBe rancagua
        vm.uiState.value.weather shouldBe clima
        vm.uiState.value.aviso shouldBe null
        coVerify { repositorio.getWeather(rancagua) }
    }

    "sin permiso usa Puente Alto y avisa" {
        val repositorio = mockk<WeatherRepository>()
        coEvery { repositorio.getWeather(Ubicacion.PUENTE_ALTO) } returns clima

        val vm = viewModel(rancagua, repositorio)
        vm.cargarClima(permisoConcedido = false)

        vm.uiState.value.ubicacion shouldBe Ubicacion.PUENTE_ALTO
        vm.uiState.value.aviso shouldNotBe null
    }

    "sin senal de GPS usa Puente Alto y avisa" {
        val repositorio = mockk<WeatherRepository>()
        coEvery { repositorio.getWeather(Ubicacion.PUENTE_ALTO) } returns clima

        val vm = viewModel(null, repositorio)
        vm.cargarClima()

        vm.uiState.value.ubicacion shouldBe Ubicacion.PUENTE_ALTO
        vm.uiState.value.aviso shouldNotBe null
    }

    "si falla la red muestra el error y deja de cargar" {
        val repositorio = mockk<WeatherRepository>()
        coEvery { repositorio.getWeather(any()) } throws RuntimeException("sin red")

        val vm = viewModel(rancagua, repositorio)
        vm.cargarClima()

        vm.uiState.value.error shouldNotBe null
        vm.uiState.value.loading shouldBe false
    }
})
