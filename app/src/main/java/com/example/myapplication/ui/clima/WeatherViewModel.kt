package com.example.myapplication.ui.clima

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.device.ProveedorUbicacion
import com.example.myapplication.data.device.Ubicacion
import com.example.myapplication.data.device.UbicacionDispositivo
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.data.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val weather: WeatherResponse? = null,
    val ubicacion: Ubicacion = Ubicacion.PUENTE_ALTO,
    /** Explica por que no se uso la ubicacion del telefono; null si se uso. */
    val aviso: String? = null,
    val loading: Boolean = false,
    val error: String? = null
)

/**
 * Une la ubicacion del telefono con el clima: primero se obtiene el lugar y
 * luego se consulta el clima de ese lugar. Sin permiso o sin senal, se usa
 * Puente Alto y se avisa en pantalla.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val ubicaciones: ProveedorUbicacion
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    /** [permisoConcedido] lo informa la pantalla despues de pedir el permiso. */
    fun cargarClima(permisoConcedido: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }

            try {
                val real = if (permisoConcedido) ubicaciones.actual() else null
                val lugar = real ?: Ubicacion.PUENTE_ALTO
                val aviso = when {
                    !permisoConcedido ->
                        "Sin permiso de ubicación: se muestra Puente Alto."
                    real == null ->
                        "No se pudo obtener tu ubicación (revisa el GPS): se muestra Puente Alto."
                    else -> null
                }

                val respuesta = repository.getWeather(lugar)

                _uiState.value = WeatherUiState(
                    weather = respuesta,
                    ubicacion = lugar,
                    aviso = aviso
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = "No se pudo obtener el clima. Revisa tu conexión."
                    )
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                WeatherViewModel(WeatherRepository(), UbicacionDispositivo(app))
            }
        }
    }
}
