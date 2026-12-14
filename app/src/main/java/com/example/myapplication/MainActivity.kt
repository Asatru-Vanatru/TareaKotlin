package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import com.example.myapplication.ui.navigation.AppNavigation
import com.example.myapplication.ui.theme.LocalSelectorTema
import com.example.myapplication.ui.theme.ModoTema
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.recordarSelectorTema

/**
 * Unica Activity de la aplicacion.
 *
 * Su unica responsabilidad es montar el tema y entregar el control al grafo
 * de navegacion. Toda la interfaz se construye con Compose desde ahi.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val selector = recordarSelectorTema(this)

            // Los iconos de las barras del sistema siguen al tema elegido y no
            // al modo del telefono; si no, podrian quedar invisibles.
            LaunchedEffect(selector.modo) {
                val estilo = if (selector.modo == ModoTema.OSCURO) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            CompositionLocalProvider(LocalSelectorTema provides selector) {
                MyApplicationTheme(modo = selector.modo) {
                    AppNavigation()
                }
            }
        }
    }
}
