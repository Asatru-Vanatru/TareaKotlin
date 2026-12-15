package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity

/**
 * El administrador y soporte ven todo. Los demas ven las solicitudes que pidieron y el
 * tecnico, ademas, las que tiene asignadas.
 */
fun puedeVer(usuario: UsuarioEntity, solicitud: SolicitudEntity): Boolean =
    usuario.rol == Rol.ADMIN ||
        usuario.rol == Rol.SOPORTE ||
        solicitud.clienteId == usuario.id ||
        (usuario.rol == Rol.TECNICO && solicitud.tecnicoId == usuario.id)
