
package com.example.myapplication.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("current")
    val current: CurrentWeather,

    /** Zona horaria del lugar consultado, por ejemplo "America/Santiago". */
    @SerializedName("timezone")
    val timezone: String? = null
)

data class CurrentWeather(
    @SerializedName("temperature_2m")
    val temperature: Double,

    @SerializedName("relative_humidity_2m")
    val humidity: Int,

    @SerializedName("weather_code")
    val weatherCode: Int,

    @SerializedName("wind_speed_10m")
    val windSpeed: Double,

    @SerializedName("time")
    val time: String
)

