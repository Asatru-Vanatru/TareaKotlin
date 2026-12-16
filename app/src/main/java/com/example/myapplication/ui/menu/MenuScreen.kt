
package com.example.myapplication.ui.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R

private val MoradoOscuro = Color(0xFF211044)
private val Morado = Color(0xFF7028E8)
private val Fucsia = Color(0xFFD33CEB)
private val Naranja = Color(0xFFFF963D)
private val Lavanda = Color(0xFFF7F3FF)

@Composable
fun MenuScreen(
    onIrASolicitudes: () -> Unit,
    onIrAPosts: () -> Unit,
    onIrAHistorial: () -> Unit,
    onIrAClima: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Lavanda)
    ) {

        // ENCABEZADO: un solo logo y bienvenida
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(MoradoOscuro, Morado, Fucsia)
                    ),
                    shape = RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(
                        id = R.drawable.tareakotlin_logo
                    ),
                    contentDescription = "Logo TareaKotlin",
                    modifier = Modifier.size(78.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "¡Bienvenido!",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Selecciona el módulo que deseas utilizar",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // MÓDULOS
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            Text(
                text = "MÓDULOS DISPONIBLES",
                color = MoradoOscuro,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            MenuCard(
                emoji = "📋",
                title = "Solicitudes",
                description = "Gestiona tus solicitudes",
                color = Morado,
                onClick = onIrASolicitudes
            )

            MenuCard(
                emoji = "🌐",
                title = "Posts (API REST)",
                description = "Consulta información desde la API",
                color = Fucsia,
                onClick = onIrAPosts
            )

            MenuCard(
                emoji = "📦",
                title = "Seguimiento",
                description = "Próximamente disponible",
                color = Color.Gray,
                onClick = {},
                enabled = false
            )

            MenuCard(
                emoji = "📚",
                title = "Historial",
                description = "Revisa tus registros anteriores",
                color = Naranja,
                onClick = onIrAHistorial
            )

            MenuCard(
                emoji = "🌤️",
                title = "Clima y hora",
                description = "Consulta el clima y la hora actual",
                color = Morado,
                onClick = onIrAClima
            )
        }

        // CERRAR SESIÓN
        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MoradoOscuro
            )
        ) {
            Text(
                text = "Cerrar sesión",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun MenuCard(
    emoji: String,
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            disabledContainerColor = Color.White.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color.copy(alpha = 0.14f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 23.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = MoradoOscuro,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }

            Text(
                text = "›",
                color = color,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
