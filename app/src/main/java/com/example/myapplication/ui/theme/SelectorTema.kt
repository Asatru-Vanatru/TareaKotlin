package com.example.myapplication.ui.theme

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Temas que el usuario puede elegir, cada uno con su icono. */
enum class ModoTema(val etiqueta: String, val icono: ImageVector) {
    NORMAL("Normal", Icons.Filled.LightMode),
    CEREZO("Cerezo", FlorCerezo),
    OSCURO("Oscuro", Icons.Filled.DarkMode)
}

/** Tema actual y la forma de cambiarlo. */
class SelectorTema(
    val modo: ModoTema,
    val cambiar: (ModoTema) -> Unit
)

/**
 * Permite que el boton llegue al tema sin pasar parametros por cada pantalla.
 * El valor por defecto permite mostrar una pantalla aislada (pruebas, vistas
 * previas).
 */
val LocalSelectorTema = compositionLocalOf { SelectorTema(ModoTema.NORMAL) {} }

/**
 * Estado del tema, guardado en el telefono para que se mantenga al cerrar la
 * app. Es una preferencia del dispositivo: no depende del usuario que ingrese.
 */
@Composable
fun recordarSelectorTema(context: Context): SelectorTema {
    val preferencias = remember {
        context.getSharedPreferences("preferencias", Context.MODE_PRIVATE)
    }
    var modo by remember {
        val guardado = preferencias.getString("tema", null)
        mutableStateOf(ModoTema.entries.find { it.name == guardado } ?: ModoTema.NORMAL)
    }
    return SelectorTema(modo) { nuevo ->
        modo = nuevo
        preferencias.edit().putString("tema", nuevo.name).apply()
    }
}

/** Boton pequeno con el icono del tema actual; despliega los tres iconos. */
@Composable
fun BotonTema(modifier: Modifier = Modifier) {
    val selector = LocalSelectorTema.current
    var abierto by remember { mutableStateOf(false) }

    Box(modifier) {
        IconButton(onClick = { abierto = true }) {
            Icon(selector.modo.icono, contentDescription = "Cambiar tema")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Row(Modifier.padding(horizontal = 8.dp)) {
                ModoTema.entries.forEach { opcion ->
                    FilledIconToggleButton(
                        checked = opcion == selector.modo,
                        onCheckedChange = {
                            selector.cambiar(opcion)
                            abierto = false
                        }
                    ) {
                        // La descripcion la leen los lectores de pantalla.
                        Icon(opcion.icono, contentDescription = opcion.etiqueta)
                    }
                }
            }
        }
    }
}
