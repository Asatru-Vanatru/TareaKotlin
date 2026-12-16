package com.example.myapplication.ui.interacciones

import com.example.myapplication.data.repository.sugerirTecnico
import com.example.myapplication.data.repository.cargaDe
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.local.SolicitudEntity
import androidx.compose.ui.Alignment
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.solicitud.BotonesEstado
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteraccionesScreen(
    viewModel: SolicitudViewModel,
    onVolver: () -> Unit
) {
    val interacciones by viewModel.interacciones.collectAsState()
    val nombres by viewModel.nombres.collectAsStateWithLifecycle()
    val historialSoporte by viewModel.historialSoporte.collectAsStateWithLifecycle()
    val tecnicos by viewModel.tecnicos.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val opcionesDeEstado by viewModel.opcionesDeEstado.collectAsStateWithLifecycle()
    var enAsignacion by remember { mutableStateOf<SolicitudEntity?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.consumirMensaje()
        }
    }

    enAsignacion?.let { solicitud ->
        DialogoAsignar(
            solicitud = solicitud,
            tecnicos = tecnicos,
            solicitudes = interacciones,
            onAsignar = { tecnico ->
                viewModel.asignarTecnico(solicitud, tecnico)
                enAsignacion = null
            },
            onCancelar = { enAsignacion = null }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Interacciones") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = { BotonTema() }
            )
        }

    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Text("Supervisión de solicitudes")
            Text("Total solicitudes: ${interacciones.size}")
            LazyColumn {
                items(interacciones) { solicitud ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Código: ${solicitud.codigo}")
                            Text("Titulo ${solicitud.titulo}")
                            Text("Descripcion ${solicitud.descripcion}")
                            Text("Estado actual: ${solicitud.estado}")
                            Text("Cliente: ${nombres[solicitud.clienteId] ?: "Sin registro"}")
                            Text("Técnico: ${nombres[solicitud.tecnicoId] ?: "Sin asignar"}")

                            OutlinedButton(onClick = { enAsignacion = solicitud }) {
                                Text(
                                    if (solicitud.tecnicoId == null) "Asignar técnico"
                                    else "Reasignar técnico"
                                )
                            }
                            BotonesEstado(
                                estadoActual = solicitud.estado,
                                opciones = opcionesDeEstado[solicitud.id].orEmpty(),
                                onCambiar = { viewModel.cambiarEstado(solicitud, it) }
                            )

                            Text("Historial de movimientos")

                            val movimientos = historialSoporte.filter {

                                it.solicitudId == solicitud.id
                            }
                            movimientos.forEach { movimiento ->
                                Text("Comentario ${movimiento.comentario}")
                                Text("Estado Anterior: ${movimiento.estadoAnterior}")
                                Text("Estado Nuevo: ${movimiento.estadoNuevo}")
                                val formato =
                                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                val fechaFormateada = formato.format(Date(movimiento.fecha))

                                Text("Fecha: $fechaFormateada")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Lista los tecnicos con su carga y deja marcado el sugerido (el de menos carga). */
@Composable
private fun DialogoAsignar(
    solicitud: SolicitudEntity,
    tecnicos: List<UsuarioEntity>,
    solicitudes: List<SolicitudEntity>,
    onAsignar: (UsuarioEntity) -> Unit,
    onCancelar: () -> Unit
) {
    val sugerido = sugerirTecnico(tecnicos, solicitudes)
    var elegido by remember { mutableStateOf(sugerido) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Asignar ${solicitud.codigo}") },
        text = {
            if (tecnicos.isEmpty()) {
                Text("No hay técnicos. Asigna ese rol a un usuario en Administrar roles.")
            } else {
                Column {
                    tecnicos.forEach { tecnico ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = elegido == tecnico,
                                    onClick = { elegido = tecnico }
                                )
                        ) {
                            RadioButton(
                                selected = elegido == tecnico,
                                onClick = { elegido = tecnico }
                            )
                            Column {
                                Text(tecnico.nombre)
                                Text(
                                    text = "${cargaDe(tecnico, solicitudes)} abiertas" +
                                        if (tecnico == sugerido) " · sugerido" else "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { elegido?.let(onAsignar) },
                enabled = elegido != null
            ) { Text("Asignar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
