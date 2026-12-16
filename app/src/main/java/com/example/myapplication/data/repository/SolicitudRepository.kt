package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.UsuarioDao
import com.example.myapplication.data.local.SolicitudDao
import com.example.myapplication.data.local.SolicitudEntity
import kotlinx.coroutines.flow.Flow
import com.example.myapplication.data.local.HistorialDao
import com.example.myapplication.data.local.HistorialEntity
import androidx.room.withTransaction
import com.example.myapplication.data.local.AppDatabase

/**
 * Repositorio: unica fuente de datos para el resto de la aplicacion.
 *
 * Su razon de existir es que el ViewModel NO hable directamente con Room.
 * Si manana las solicitudes vinieran de una API en vez de la base local,
 * solo cambiaria esta clase y ni el ViewModel ni las pantallas se tocarian.
 *
 * Esta es la separacion que la pauta llama "MVVM real":
 * View -> ViewModel -> Repository -> DAO -> Room
 */
class SolicitudRepository(
    private val dao: SolicitudDao,
    private val historialDao: HistorialDao,
    private val baseDeDatos: AppDatabase,
    private val usuarioDao: UsuarioDao
) {


    val solicitudes: Flow<List<SolicitudEntity>> = dao.obtenerTodas()
    val historial: Flow<List<HistorialEntity>> = historialDao.obtenerHistorial()

    suspend fun obtenerPorId(id: Long): SolicitudEntity? = dao.obtenerPorId(id)

    suspend fun guardar(solicitud: SolicitudEntity) {
        baseDeDatos.withTransaction {
            // id == 0 significa que la solicitud todavia no existe en la base,
            // por lo tanto se inserta. Si ya tiene id, se actualiza.
            if (solicitud.id == 0L) {
                val nuevoId = dao.insertar(solicitud)
                historialDao.insertar(
                    HistorialEntity(
                        solicitudId = nuevoId,
                        estadoAnterior = "Sin estado",
                        estadoNuevo = solicitud.estado,
                        comentario = "Solicitud creada"
                    )
                )
            } else {
                val solicitudAnterior = dao.obtenerPorId(solicitud.id)
                // Editar no cambia quien la pidio, el tecnico asignado ni el
                // estado: el estado solo cambia con asignarTecnico y cambiarEstado.
                dao.actualizar(
                    solicitud.copy(
                        clienteId = solicitudAnterior?.clienteId,
                        tecnicoId = solicitudAnterior?.tecnicoId,
                        estado = solicitudAnterior?.estado ?: solicitud.estado
                    )
                )
                if (solicitudAnterior != null) {
                    historialDao.insertar(
                        HistorialEntity(
                            solicitudId = solicitud.id,
                            estadoAnterior = solicitudAnterior.estado,
                            estadoNuevo = solicitudAnterior.estado,
                            comentario = "Solicitud modificada"
                        )
                    )
                }
            }
        }
    }//aca

    /**
     * Asigna (o reasigna) un tecnico. Los permisos se comprueban con los datos
     * guardados: solo Soporte o Administrador, y el asignado debe ser Tecnico.
     * Devuelve false si el cambio no esta permitido.
     */
    suspend fun asignarTecnico(actorId: Long, solicitudId: Long, tecnicoId: Long): Boolean =
        baseDeDatos.withTransaction {
            val actor = usuarioDao.obtenerPorId(actorId) ?: return@withTransaction false
            val tecnico = usuarioDao.obtenerPorId(tecnicoId) ?: return@withTransaction false
            val solicitud = dao.obtenerPorId(solicitudId) ?: return@withTransaction false
            if (!puedeAsignar(actor) || tecnico.rol != Rol.TECNICO) {
                return@withTransaction false
            }

            val estadoNuevo =
                if (solicitud.estado == ESTADO_RECIBIDA) ESTADO_ASIGNADA else solicitud.estado
            dao.actualizar(solicitud.copy(tecnicoId = tecnico.id, estado = estadoNuevo))
            historialDao.insertar(
                HistorialEntity(
                    solicitudId = solicitud.id,
                    estadoAnterior = solicitud.estado,
                    estadoNuevo = estadoNuevo,
                    comentario = (if (solicitud.tecnicoId == null) "Asignada" else "Reasignada") +
                        " a ${tecnico.nombre}"
                )
            )
            true
        }

    /**
     * Pasa la solicitud a En proceso o Resuelta (o la reabre). Los permisos se
     * comprueban con los datos guardados: el tecnico a cargo, Soporte o el
     * Administrador. El historial guarda quien hizo el cambio.
     * Devuelve false si el cambio no esta permitido.
     */
    suspend fun cambiarEstado(actorId: Long, solicitudId: Long, estadoNuevo: String): Boolean =
        baseDeDatos.withTransaction {
            val actor = usuarioDao.obtenerPorId(actorId) ?: return@withTransaction false
            val solicitud = dao.obtenerPorId(solicitudId) ?: return@withTransaction false
            if (estadoNuevo !in estadosSiguientes(actor, solicitud)) {
                return@withTransaction false
            }

            val accion = if (solicitud.estado == ESTADO_RESUELTA) "Reabierta" else "Cambio de estado"
            dao.actualizar(solicitud.copy(estado = estadoNuevo))
            historialDao.insertar(
                HistorialEntity(
                    solicitudId = solicitud.id,
                    estadoAnterior = solicitud.estado,
                    estadoNuevo = estadoNuevo,
                    comentario = "$accion por ${actor.nombre}"
                )
            )
            true
        }

    suspend fun eliminar(solicitud: SolicitudEntity) = dao.eliminar(solicitud)
}
