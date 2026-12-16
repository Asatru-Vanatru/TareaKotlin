package com.example.myapplication.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Recurso nativo: ubicacion del telefono (GPS o red).
 * Usa la ultima posicion conocida si es reciente y, si no, pide una nueva.
 */
class UbicacionDispositivo(context: Context) : ProveedorUbicacion {

    private val contexto = context.applicationContext

    private fun tienePermiso() = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ).any {
        ContextCompat.checkSelfPermission(contexto, it) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    override suspend fun actual(): Ubicacion? {
        if (!tienePermiso()) return null
        val manager = contexto.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val proveedores = runCatching { manager.getProviders(true) }.getOrDefault(emptyList())
        if (proveedores.isEmpty()) return null

        val reciente = proveedores
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .filter { System.currentTimeMillis() - it.time < EDAD_MAXIMA_MS }
            .maxByOrNull { it.time }

        val posicion = reciente ?: withTimeoutOrNull(ESPERA_MAXIMA_MS) {
            pedirNueva(manager, proveedores.first())
        } ?: return null

        return Ubicacion(
            latitud = posicion.latitude,
            longitud = posicion.longitude,
            nombre = nombreDelLugar(posicion)
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun pedirNueva(manager: LocationManager, proveedor: String): Location? =
        suspendCancellableCoroutine { continuacion ->
            val senal = CancellationSignal()
            continuacion.invokeOnCancellation { senal.cancel() }
            LocationManagerCompat.getCurrentLocation(
                manager,
                proveedor,
                senal,
                ContextCompat.getMainExecutor(contexto)
            ) { ubicacion -> if (continuacion.isActive) continuacion.resume(ubicacion) }
        }

    /** Pide el nombre a Android; si no esta disponible se muestran las coordenadas. */
    @Suppress("DEPRECATION")
    private suspend fun nombreDelLugar(posicion: Location): String =
        withContext(Dispatchers.IO) {
            val direccion = runCatching {
                if (!Geocoder.isPresent()) return@runCatching null
                Geocoder(contexto, Locale("es", "CL"))
                    .getFromLocation(posicion.latitude, posicion.longitude, 1)
                    ?.firstOrNull()
            }.getOrNull()

            val ciudad = direccion?.locality ?: direccion?.subAdminArea ?: direccion?.adminArea
            val pais = direccion?.countryName
            when {
                ciudad != null && pais != null -> "$ciudad, $pais"
                ciudad != null -> ciudad
                else -> "%.4f, %.4f".format(Locale.US, posicion.latitude, posicion.longitude)
            }
        }

    private companion object {
        const val EDAD_MAXIMA_MS = 10 * 60 * 1000L
        const val ESPERA_MAXIMA_MS = 10_000L
    }
}
