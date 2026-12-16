
package com.example.myapplication.ui.screens

import com.example.myapplication.ui.theme.iconoDeError
import com.example.myapplication.ui.theme.BotonTema
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.data.model.Post
import com.example.myapplication.viewmodel.PostUiState
import com.example.myapplication.viewmodel.PostViewModel

private val MoradoOscuro = Color(0xFF211044)
private val Morado = Color(0xFF7028E8)
private val Fucsia = Color(0xFFD33CEB)
private val Naranja = Color(0xFFFF963D)
private val Lavanda = Color(0xFFF7F3FF)

/**
 * Conecta la pantalla con el ViewModel.
 */
@Composable
fun PostScreen(
    viewModel: PostViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    PostContent(
        estado = estado,
        onVolver = onVolver,
        onRecargar = { viewModel.cargarPosts() },
        onCrear = viewModel::crearPost,
        onEditar = viewModel::editarPost,
        onEliminar = { viewModel.eliminarPost(it) }
    )
}

/**
 * Dibuja la pantalla usando el estado recibido.
 */
@Composable
fun PostContent(
    estado: PostUiState,
    onVolver: () -> Unit = {},
    onRecargar: () -> Unit = {},
    onCrear: (String, String) -> Unit = { _, _ -> },
    onEditar: (Post, String, String) -> Unit = { _, _, _ -> },
    onEliminar: (Post) -> Unit = {}
) {
    var creando by rememberSaveable { mutableStateOf(false) }
    var enEdicion by remember { mutableStateOf<Post?>(null) }
    val estadoLista = rememberLazyListState()

    val primerId = estado.posts.firstOrNull()?.id

    LaunchedEffect(primerId) {
        if (estado.mensaje == "Post creado") {
            estadoLista.scrollToItem(0)
        }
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Posts",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Publicaciones desde la API REST",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }

                    TextButton(
                        onClick = onRecargar,
                        enabled = !estado.cargando
                    ) {
                        Text(
                            text = "Recargar",
                            color = Color.White
                        )
                    }

                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        BotonTema()
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { creando = true },
                containerColor = Naranja,
                contentColor = Color.White
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (estado.cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Morado
                )
            }

            estado.mensaje?.let { mensaje ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = mensaje,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                text = "Publicaciones",
                modifier = Modifier.padding(
                    start = 20.dp,
                    top = 16.dp,
                    bottom = 12.dp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            if (estado.posts.isEmpty() && !estado.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📝", fontSize = 42.sp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "No hay publicaciones",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Puedes crear una nueva publicación.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = estadoLista,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 90.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        estado.posts,
                        key = { it.id }
                    ) { post ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "POST #${post.id}",
                                    color = Fucsia,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Titulo: ${post.title}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = post.body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { enEdicion = post },
                                        enabled = !estado.cargando
                                    ) {
                                        Text(
                                            "Editar",
                                            color = Morado
                                        )
                                    }

                                    TextButton(
                                        onClick = { onEliminar(post) },
                                        enabled = !estado.cargando
                                    ) {
                                        Text(
                                            "Eliminar",
                                            color = Color(0xFFD32F2F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (creando) {
        DialogoPost(
            encabezado = "Nueva publicación",
            onCancelar = { creando = false },
            onGuardar = { titulo, contenido ->
                onCrear(titulo, contenido)
                creando = false
            }
        )
    }

    enEdicion?.let { post ->
        DialogoPost(
            encabezado = "Editar publicación",
            tituloInicial = post.title,
            contenidoInicial = post.body,
            onCancelar = { enEdicion = null },
            onGuardar = { titulo, contenido ->
                onEditar(post, titulo, contenido)
                enEdicion = null
            }
        )
    }
}

@Composable
private fun DialogoPost(
    encabezado: String,
    tituloInicial: String = "",
    contenidoInicial: String = "",
    onCancelar: () -> Unit,
    onGuardar: (String, String) -> Unit
) {
    var titulo by rememberSaveable {
        mutableStateOf(tituloInicial)
    }

    var contenido by rememberSaveable {
        mutableStateOf(contenidoInicial)
    }

    // Los errores se muestran despues de intentar guardar. Quien decide si el
    // post es valido sigue siendo el ViewModel.
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }
    val errorTitulo = intentoGuardar && titulo.isBlank()
    val errorContenido = intentoGuardar && contenido.isBlank()

    AlertDialog(
        onDismissRequest = onCancelar,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = encabezado,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    isError = errorTitulo,
                    trailingIcon = iconoDeError(errorTitulo),
                    supportingText = {
                        if (errorTitulo) Text("El título es obligatorio")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Morado,
                        focusedLabelColor = Morado
                    )
                )

                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it },
                    label = { Text("Contenido") },
                    isError = errorContenido,
                    trailingIcon = iconoDeError(errorContenido),
                    supportingText = {
                        if (errorContenido) Text("El contenido es obligatorio")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Morado,
                        focusedLabelColor = Morado
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    intentoGuardar = true
                    if (titulo.isNotBlank() && contenido.isNotBlank()) {
                        onGuardar(titulo, contenido)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Morado
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(
                    "Cancelar",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
