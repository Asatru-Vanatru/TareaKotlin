
package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.myapplication.ui.login.LoginScreen
import com.example.myapplication.ui.menu.MenuScreen
import com.example.myapplication.ui.screens.PostScreen
import com.example.myapplication.viewmodel.PostViewModel
import com.example.myapplication.ui.solicitud.ListaSolicitudesScreen
import com.example.myapplication.ui.solicitud.SolicitudFormScreen
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import com.example.myapplication.ui.historial.HistorialScreen
import com.example.myapplication.ui.clima.ClimaScreen

object Rutas {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val LISTA = "lista"
    const val FORMULARIO = "formulario"
    const val POSTS = "posts"
    const val HISTORIAL = "historial"
    const val CLIMA = "clima"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN
    ) {

        // LOGIN
        composable(Rutas.LOGIN) {
            LoginScreen(
                onIngresar = {
                    navController.navigate(Rutas.MENU) {
                        popUpTo(Rutas.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // MENU PRINCIPAL
        composable(Rutas.MENU) {
            MenuScreen(
                onIrASolicitudes = {
                    navController.navigate(Rutas.LISTA)
                },
                onIrAPosts = {
                    navController.navigate(Rutas.POSTS)
                },
                onIrAHistorial = {
                    navController.navigate(Rutas.HISTORIAL)
                },
                onIrAClima = {
                    navController.navigate(Rutas.CLIMA)
                },
                onCerrarSesion = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.MENU) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // HISTORIAL
        composable(Rutas.HISTORIAL) {
            val viewModel: SolicitudViewModel =
                viewModel(factory = SolicitudViewModel.Factory)

            HistorialScreen(
                viewModel = viewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // POSTS
        composable(Rutas.POSTS) {
            val viewModel: PostViewModel = viewModel()

            PostScreen(
                viewModel = viewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // CLIMA Y HORA

// CLIMA Y HORA
        composable(Rutas.CLIMA) {
            ClimaScreen(
                onVolver = {
                    val regresoCorrecto = navController.popBackStack(
                        Rutas.MENU,
                        false
                    )

                    if (!regresoCorrecto) {
                        navController.navigate(Rutas.MENU) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }


        // LISTA DE SOLICITUDES
        composable(Rutas.LISTA) {
            val viewModel: SolicitudViewModel =
                viewModel(factory = SolicitudViewModel.Factory)

            ListaSolicitudesScreen(
                viewModel = viewModel,
                onNuevaSolicitud = {
                    navController.navigate("${Rutas.FORMULARIO}/0")
                },
                onEditarSolicitud = { id ->
                    navController.navigate("${Rutas.FORMULARIO}/$id")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // FORMULARIO DE SOLICITUD
        composable(
            route = "${Rutas.FORMULARIO}/{solicitudId}",
            arguments = listOf(
                navArgument("solicitudId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val solicitudId =
                backStackEntry.arguments?.getLong("solicitudId") ?: 0L

            val viewModel: SolicitudViewModel =
                viewModel(factory = SolicitudViewModel.Factory)

            SolicitudFormScreen(
                viewModel = viewModel,
                solicitudId = solicitudId,
                onGuardado = {
                    navController.popBackStack()
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
