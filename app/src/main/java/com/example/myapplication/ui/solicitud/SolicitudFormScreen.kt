
package com.example.myapplication.ui.solicitud

import androidx.compose.foundation.layout.Row
import com.example.myapplication.ui.theme.iconoDeError
import com.example.myapplication.ui.theme.IconoError
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.Crossfade
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.myapplication.util.crearUriImagenTemporal

private val MoradoOscuro = Color(0xFF211044)
private val Morado = Color(0xFF7028E8)
private val Fucsia = Color(0xFFD33CEB)
private val Lavanda = Color(0xFFF7F3FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudFormScreen(
    viewModel: SolicitudViewModel,
    solicitudId: Long,
    onGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(solicitudId) {
        viewModel.cargarSolicitud(solicitudId)
    }

    LaunchedEffect(estado.guardadoExitosamente) {
        if (estado.guardadoExitosamente) {
            viewModel.consumirGuardado()
            onGuardado()
        }
    }

    var uriPendiente by remember {
        mutableStateOf<Uri?>(null)
    }

    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito) {
            uriPendiente?.let {
                viewModel.onEvidenciaCapturada(it.toString())
            }
        }
    }

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(MoradoOscuro, Morado, Fucsia)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (solicitudId == 0L)
                            "Nueva solicitud"
                        else
                            "Editar solicitud",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        BotonTema()
                    }
                }

                if (estado.codigo.isNotBlank()) {
                    Text(
                        text = "Código: ${estado.codigo}  ·  Estado: ${estado.estado}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(
                            start = 56.dp,
                            bottom = 8.dp
                        )
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            Text(
                text = "Completa los datos de tu solicitud",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // TÍTULO
            OutlinedTextField(
                value = estado.titulo,
                onValueChange = viewModel::onTituloChange,
                label = { Text("Título") },
                isError = estado.tituloError != null,
                trailingIcon = iconoDeError(estado.tituloError != null),
                supportingText = {
                    if (estado.tituloError != null) {
                        Text(estado.tituloError ?: "")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Morado,
                    focusedLabelColor = Morado,
                    cursorColor = Morado
                )
            )

            // DESCRIPCIÓN
            OutlinedTextField(
                value = estado.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                label = { Text("Descripción") },
                isError = estado.descripcionError != null,
                trailingIcon = iconoDeError(estado.descripcionError != null),
                supportingText = {
                    if (estado.descripcionError != null) {
                        Text(estado.descripcionError ?: "")
                    }
                },
                minLines = 3,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Morado,
                    focusedLabelColor = Morado,
                    cursorColor = Morado
                )
            )

            // CATEGORÍA
            ExposedDropdownMenuBox(
                expanded = menuAbierto,
                onExpandedChange = {
                    menuAbierto = it
                }
            ) {
                OutlinedTextField(
                    value = estado.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    isError = estado.categoriaError != null,
                    supportingText = {
                        if (estado.categoriaError != null) {
                            Text(estado.categoriaError ?: "")
                        }
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (estado.categoriaError != null) IconoError()
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = menuAbierto
                            )
                        }
                    },
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            MenuAnchorType.PrimaryNotEditable
                        ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Morado,
                        focusedLabelColor = Morado
                    )
                )

                ExposedDropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = {
                        menuAbierto = false
                    }
                ) {
                    CATEGORIAS.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                viewModel.onCategoriaChange(categoria)
                                menuAbierto = false
                            }
                        )
                    }
                }
            }

            // SERVICIO
            OutlinedTextField(
                value = estado.servicio,
                onValueChange = viewModel::onServicioChange,
                label = {
                    Text(
                        if (estado.categoria in CATEGORIAS_CON_SERVICIO)
                            "Servicio relacionado"
                        else
                            "Servicio relacionado (opcional)"
                    )
                },
                isError = estado.servicioError != null,
                trailingIcon = iconoDeError(estado.servicioError != null),
                supportingText = {
                    if (estado.servicioError != null) {
                        Text(estado.servicioError ?: "")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Morado,
                    focusedLabelColor = Morado
                )
            )

            // DIRECCIÓN
            OutlinedTextField(
                value = estado.direccion,
                onValueChange = viewModel::onDireccionChange,
                label = {
                    Text(
                        if (estado.categoria in CATEGORIAS_CON_SERVICIO)
                            "Dirección"
                        else
                            "Dirección (opcional)"
                    )
                },
                isError = estado.direccionError != null,
                trailingIcon = iconoDeError(estado.direccionError != null),
                supportingText = {
                    if (estado.direccionError != null) {
                        Text(estado.direccionError ?: "")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Morado,
                    focusedLabelColor = Morado
                )
            )

            // EVIDENCIA FOTOGRÁFICA
            Text(
                text = "Evidencia fotográfica",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            estado.evidenciaUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Evidencia de la solicitud",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    val uri = crearUriImagenTemporal(context)
                    uriPendiente = uri
                    lanzadorCamara.launch(uri)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Morado
                )
            ) {
                Icon(
                    Icons.Default.PhotoCamera,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    if (estado.evidenciaUri == null)
                        "Tomar fotografía"
                    else
                        "Reemplazar fotografía"
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // GUARDAR
            // El boton se encoge al presionarlo y funde texto e indicador.
            val interaccion = remember { MutableInteractionSource() }
            val presionado by interaccion.collectIsPressedAsState()
            val escala by animateFloatAsState(
                targetValue = if (presionado) 0.95f else 1f,
                label = "escalaGuardar"
            )

            Button(
                onClick = viewModel::guardar,
                enabled = !estado.guardando,
                interactionSource = interaccion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .scale(escala),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Morado,
                    disabledContainerColor = Morado.copy(alpha = 0.5f)
                )
            ) {
                Crossfade(targetState = estado.guardando, label = "guardando") { guardando ->
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Guardar solicitud",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))
        }
    }
}
