
package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.WeatherRetrofit

class WeatherRepository {

    private val weatherApi = WeatherRetrofit.weatherApi

    suspend fun getWeather() = weatherApi.getWeather()
}
