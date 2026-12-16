
package com.example.myapplication.ui.login

import com.example.myapplication.ui.theme.iconoDeError
import androidx.compose.foundation.layout.statusBarsPadding
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.example.myapplication.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MoradoOscuro = Color(0xFF211044)
private val Morado = Color(0xFF7028E8)
private val Fucsia = Color(0xFFD33CEB)
private val Naranja = Color(0xFFFF963D)
private val Lavanda = Color(0xFFF7F3FF)

@Composable
fun LoginScreen(
    onIngresar: (usuario: String, clave: String) -> Unit,
    errorIngreso: String? = null,
    ingresando: Boolean = false,
    onEditar: () -> Unit = {}
) {

    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var errorCampos by rememberSaveable { mutableStateOf<String?>(null) }
    val error = errorCampos ?: errorIngreso

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MoradoOscuro,
                        Morado,
                        Fucsia
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Logo provisional de estilo tecnológico
            Image(
                painter = painterResource(id = R.drawable.tareakotlin_logo),
                contentDescription = "Logo TareaKotlin",
                modifier = Modifier.size(110.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "TareaKotlin",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Gestión de Solicitudes",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 10.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "¡Bienvenido!",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Ingresa tus datos para continuar",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    OutlinedTextField(
                        value = usuario,
                        onValueChange = {
                            usuario = it
                            errorCampos = null
                            onEditar()
                        },
                        label = { Text("Usuario") },
                        singleLine = true,
                        isError = error != null,
                        trailingIcon = iconoDeError(error != null),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Morado,
                            focusedLabelColor = Morado,
                            cursorColor = Morado
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = clave,
                        onValueChange = {
                            clave = it
                            errorCampos = null
                            onEditar()
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        isError = error != null,
                        trailingIcon = iconoDeError(error != null),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        supportingText = {
                            if (error != null) {
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Morado,
                            focusedLabelColor = Morado,
                            cursorColor = Morado
                        )
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    Button(
                        onClick = {
                            errorCampos = validarCamposLogin(usuario, clave)

                            if (errorCampos == null) {
                                onIngresar(usuario, clave)
                            }
                        },
                        enabled = !ingresando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Morado,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Ingresar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tecnología que facilita tu gestión",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "TareaKotlin © 2026",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }

        CompositionLocalProvider(LocalContentColor provides Color.White) {
            BotonTema(
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(8.dp)
            )
        }
    }
}

