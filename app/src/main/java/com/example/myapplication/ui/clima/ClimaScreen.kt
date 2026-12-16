
package com.example.myapplication.ui.clima

import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.content.pm.PackageManager
import android.Manifest
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val MoradoOscuro = Color(0xFF211044)
private val Morado = Color(0xFF7028E8)
private val Fucsia = Color(0xFFD33CEB)
private val Lavanda = Color(0xFFF7F3FF)

@Composable
fun ClimaScreen(
    onVolver: () -> Unit,
    weatherViewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)
) {
    val uiState by weatherViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Recurso nativo: la ubicacion se pide al entrar y al actualizar.
    val permisosUbicacion = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        weatherViewModel.cargarClima(permisoConcedido = resultado.values.any { it })
    }
    val actualizar = {
        val concedido = permisosUbicacion.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (concedido) weatherViewModel.cargarClima() else pedirPermiso.launch(permisosUbicacion)
    }
    LaunchedEffect(Unit) { actualizar() }

    var fechaHora by remember { mutableStateOf("") }

    // La hora corresponde al lugar consultado (Santiago mientras no hay datos).
    val zonaHoraria = uiState.weather?.timezone ?: "America/Santiago"
    LaunchedEffect(zonaHoraria) {
        while (true) {
            val formato = SimpleDateFormat(
                "EEEE d 'de' MMMM yyyy - HH:mm:ss",
                Locale("es", "CL")
            )
            formato.timeZone = TimeZone.getTimeZone(zonaHoraria)

            fechaHora = formato.format(Date())
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // ENCABEZADO CON ESPACIO PARA LA CÁMARA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(MoradoOscuro, Morado, Fucsia)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // BOTÓN VOLVER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onVolver) {
                        Text(
                            text = "‹ Volver",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        BotonTema()
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // TÍTULO CENTRADO
                Text(
                    text = "Clima y hora",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "📍 ${uiState.ubicacion.nombre}",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            uiState.aviso?.let { aviso ->
                Text(
                    text = aviso,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            // FECHA Y HORA
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🕒 Hora local",
                        color = Morado,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = fechaHora,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // CLIMA ACTUAL
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Morado
                ),
                elevation = CardDefaults.cardElevation(5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Morado, Fucsia)
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "CLIMA ACTUAL",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    when {
                        uiState.loading && uiState.weather == null -> {
                            CircularProgressIndicator(
                                color = Color.White
                            )
                            Text(
                                text = "Consultando el clima...",
                                color = Color.White
                            )
                        }

                        uiState.error != null && uiState.weather == null -> {
                            Text(
                                text = "No se pudo consultar el clima",
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = uiState.error ?: "",
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = { actualizar() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Morado
                                )
                            ) {
                                Text("Reintentar")
                            }
                        }

                        uiState.weather != null -> {
                            val clima = uiState.weather!!.current

                            Text(
                                text = iconoClima(clima.weatherCode),
                                fontSize = 58.sp
                            )

                            Text(
                                text = "${clima.temperature} °C",
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = descripcionClima(clima.weatherCode),
                                color = Color.White,
                                fontSize = 19.sp
                            )

                            Text(
                                text = uiState.ubicacion.nombre,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 14.sp
                            )

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.4f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("💧", fontSize = 27.sp)
                                    Text(
                                        "Humedad",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "${clima.humidity}%",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("💨", fontSize = 27.sp)
                                    Text(
                                        "Viento",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "${clima.windSpeed} km/h",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "Actualizado: ${clima.time}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // BOTÓN ACTUALIZAR
            Button(
                onClick = { actualizar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoradoOscuro
                ),
                enabled = !uiState.loading
            ) {
                Text(
                    text = if (uiState.loading) {
                        "Actualizando..."
                    } else {
                        "⟳  Actualizar clima"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Información meteorológica obtenida desde Open-Meteo",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun iconoClima(codigo: Int): String {
    return when (codigo) {
        0 -> "☀️"
        1, 2 -> "🌤️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        in 51..57 -> "🌦️"
        in 61..67 -> "🌧️"
        in 71..77 -> "❄️"
        in 80..82 -> "🌧️"
        in 85..86 -> "🌨️"
        in 95..99 -> "⛈️"
        else -> "🌤️"
    }
}

private fun descripcionClima(codigo: Int): String {
    return when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        in 51..57 -> "Llovizna"
        in 61..67 -> "Lluvia"
        in 71..77 -> "Nieve"
        in 80..82 -> "Chubascos"
        in 85..86 -> "Nevadas"
        in 95..99 -> "Tormenta"
        else -> "Condición desconocida"
    }
}
