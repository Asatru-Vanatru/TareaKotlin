package com.example.myapplication.ui.interacciones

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

    Scaffold(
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
