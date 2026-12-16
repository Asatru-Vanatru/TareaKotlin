package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity

/*
 * Ciclo de vida de una solicitud:
 * Recibida -> Asignada (al asignar tecnico) -> En proceso -> Resuelta.
 * Una solicitud Resuelta se puede reabrir: vuelve a En proceso.
 */
const val ESTADO_RECIBIDA = "Recibida"
const val ESTADO_ASIGNADA = "Asignada"
const val ESTADO_EN_PROCESO = "En proceso"
const val ESTADO_RESUELTA = "Resuelta"

/**
 * Cambian el estado el tecnico a cargo, Soporte y el Administrador, y solo
 * cuando la solicitud ya tiene tecnico: sin tecnico nadie la esta atendiendo.
 */
fun puedeCambiarEstado(actor: UsuarioEntity, solicitud: SolicitudEntity): Boolean =
    solicitud.tecnicoId != null &&
        (puedeAsignar(actor) || (actor.rol == Rol.TECNICO && solicitud.tecnicoId == actor.id))

/**
 * Estados a los que el usuario puede pasar la solicitud: En proceso o
 * Resuelta, menos el que ya tiene. Vacio si no tiene permiso.
 */
fun estadosSiguientes(actor: UsuarioEntity, solicitud: SolicitudEntity): List<String> =
    if (!puedeCambiarEstado(actor, solicitud)) {
        emptyList()
    } else {
        listOf(ESTADO_EN_PROCESO, ESTADO_RESUELTA).filter { it != solicitud.estado }
    }
