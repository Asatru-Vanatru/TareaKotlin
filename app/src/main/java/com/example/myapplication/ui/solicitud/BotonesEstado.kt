package com.example.myapplication.ui.solicitud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.repository.ESTADO_RESUELTA

/**
 * Un boton por cada estado al que se puede pasar la solicitud. Que estados
 * aparecen lo decide el ViewModel; si la lista viene vacia no se dibuja nada.
 */
@Composable
fun BotonesEstado(
    estadoActual: String,
    opciones: List<String>,
    onCambiar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (opciones.isEmpty()) return

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { estado ->
            if (estado == ESTADO_RESUELTA) {
                Button(onClick = { onCambiar(estado) }) { Text("Marcar resuelta") }
            } else {
                OutlinedButton(onClick = { onCambiar(estado) }) {
                    Text(if (estadoActual == ESTADO_RESUELTA) "Reabrir" else "Comenzar")
                }
            }
        }
    }
}
