package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity

const val ESTADO_RECIBIDA = "Recibida"
const val ESTADO_ASIGNADA = "Asignada"
const val ESTADO_RESUELTA = "Resuelta"

/** Asignan tecnicos Soporte y el Administrador. */
fun puedeAsignar(actor: UsuarioEntity): Boolean =
    actor.rol == Rol.SOPORTE || actor.rol == Rol.ADMIN

/** Solicitudes que el tecnico tiene a cargo y todavia no resolvio. */
fun cargaDe(tecnico: UsuarioEntity, solicitudes: List<SolicitudEntity>): Int =
    solicitudes.count { it.tecnicoId == tecnico.id && it.estado != ESTADO_RESUELTA }

/**
 * Tecnico sugerido: el que tiene menos solicitudes abiertas. Si hay empate,
 * el primero por nombre, para que la sugerencia sea siempre la misma.
 */
fun sugerirTecnico(
    tecnicos: List<UsuarioEntity>,
    solicitudes: List<SolicitudEntity>
): UsuarioEntity? =
    tecnicos.minWithOrNull(compareBy({ cargaDe(it, solicitudes) }, { it.nombre }))
