package com.example.myapplication.data.repository

import com.example.myapplication.data.device.Ubicacion
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.data.remote.WeatherApi
import com.example.myapplication.data.remote.WeatherRetrofit

class WeatherRepository(
    private val weatherApi: WeatherApi = WeatherRetrofit.weatherApi
) {

    /** Clima del lugar indicado; la zona horaria la entrega la propia API. */
    suspend fun getWeather(ubicacion: Ubicacion): WeatherResponse =
        weatherApi.getWeather(
            latitude = ubicacion.latitud,
            longitude = ubicacion.longitud,
            timezone = "auto"
        )
}
