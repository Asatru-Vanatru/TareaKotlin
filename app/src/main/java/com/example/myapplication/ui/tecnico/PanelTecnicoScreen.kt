package com.example.myapplication.ui.tecnico

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.solicitud.BotonesEstado

/**
 * Solicitudes que Soporte o el Administrador asignaron al usuario que ingreso.
 * Desde aqui el tecnico las marca En proceso o Resuelta.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelTecnicoScreen(viewModel: SolicitudViewModel, onVolver: () -> Unit) {
    val asignadas by viewModel.asignadasAMi.collectAsStateWithLifecycle()
    val nombres by viewModel.nombres.collectAsStateWithLifecycle()
    val opciones by viewModel.opcionesDeEstado.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.consumirMensaje()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Panel técnico") },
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
                .padding(16.dp)
        ) {
            if (asignadas.isEmpty()) {
                Text("No tienes solicitudes asignadas.")
            } else {
                Text("Solicitudes asignadas: ${asignadas.size}")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(asignadas, key = { it.id }) { solicitud ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("${solicitud.codigo} · ${solicitud.estado}")
                                Text(solicitud.titulo)
                                Text("Categoría: ${solicitud.categoria}")
                                Text("Cliente: ${nombres[solicitud.clienteId] ?: "Sin registro"}")
                                if (solicitud.direccion.isNotBlank()) {
                                    Text("Dirección: ${solicitud.direccion}")
                                }
                                BotonesEstado(
                                    estadoActual = solicitud.estado,
                                    opciones = opciones[solicitud.id].orEmpty(),
                                    onCambiar = { viewModel.cambiarEstado(solicitud, it) },
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
