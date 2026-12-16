package com.example.myapplication.repository

import com.example.myapplication.data.device.Ubicacion
import com.example.myapplication.data.model.CurrentWeather
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.data.remote.WeatherApi
import com.example.myapplication.data.repository.WeatherRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class WeatherRepositoryTest : StringSpec({
    "pide el clima con las coordenadas del lugar y la zona horaria automatica" {
        val api = mockk<WeatherApi>()
        val clima = WeatherResponse(
            current = CurrentWeather(21.0, 40, 0, 5.0, "2026-12-15T12:00"),
            timezone = "America/Santiago"
        )
        coEvery { api.getWeather(any(), any(), any(), any()) } returns clima

        val respuesta = WeatherRepository(api).getWeather(Ubicacion(-33.5, -70.5, "Lugar"))

        respuesta shouldBe clima
        coVerify { api.getWeather(latitude = -33.5, longitude = -70.5, timezone = "auto") }
    }
})
