package com.example.myapplication.data.device

/** Un lugar con sus coordenadas y un nombre para mostrar. */
data class Ubicacion(
    val latitud: Double,
    val longitud: Double,
    val nombre: String
) {
    companion object {
        /** Lugar que se usa cuando no hay permiso o no se puede obtener la ubicacion. */
        val PUENTE_ALTO = Ubicacion(-33.60, -70.58, "Puente Alto, Chile")
    }
}

/** Entrega la ubicacion actual del dispositivo; se puede reemplazar en pruebas. */
interface ProveedorUbicacion {
    /** Devuelve null si no hay permiso, el GPS esta apagado o no hubo senal. */
    suspend fun actual(): Ubicacion?
}
