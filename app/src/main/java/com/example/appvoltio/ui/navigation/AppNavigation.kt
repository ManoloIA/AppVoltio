package com.example.appvoltio.ui.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appvoltio.ui.CrearUsuarioScreen
import com.example.appvoltio.ui.FichaEquipoScreen
import com.example.appvoltio.ui.InicioScreen
import com.example.appvoltio.ui.ListaEquiposScreen
import com.example.appvoltio.ui.LoginScreen
import com.example.appvoltio.ui.NuevaPruebaScreen
import com.example.appvoltio.ui.RegistroEquipoScreen
import com.example.appvoltio.ui.ResumenScreen
import com.example.appvoltio.ui.UsuariosScreen
import com.example.appvoltio.viewmodel.CrearUsuarioViewModel
import com.example.appvoltio.viewmodel.CrearUsuarioViewModelFactory
import com.example.appvoltio.viewmodel.FichaEquipoViewModel
import com.example.appvoltio.viewmodel.FichaEquipoViewModelFactory
import com.example.appvoltio.viewmodel.ListaEquiposViewModel
import com.example.appvoltio.viewmodel.LoginViewModel
import com.example.appvoltio.viewmodel.LoginViewModelFactory
import com.example.appvoltio.viewmodel.NuevaPruebaViewModel
import com.example.appvoltio.viewmodel.NuevaPruebaViewModelFactory
import com.example.appvoltio.viewmodel.RegistroEquipoViewModel
import com.example.appvoltio.viewmodel.ResumenViewModel
import com.example.appvoltio.viewmodel.ResumenViewModelFactory
import com.example.appvoltio.viewmodel.UsuariosViewModel
import com.example.appvoltio.viewmodel.UsuariosViewModelFactory

@Composable
fun AppNavigation(
    registroEquipoViewModel: RegistroEquipoViewModel,
    listaEquiposViewModel: ListaEquiposViewModel
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(factory = LoginViewModelFactory())
            LoginScreen(
                viewModel = loginViewModel,
                onIngresoExitoso = { esAdmin ->
                    navController.navigate(Screen.Inicio.createRoute(esAdmin)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Inicio.route,
            arguments = listOf(navArgument("esAdmin") { type = NavType.BoolType })
        ) { backStackEntry ->
            val esAdmin = backStackEntry.arguments?.getBoolean("esAdmin") ?: false
            InicioScreen(
                esAdmin = esAdmin,
                onBuscarEquipo = {
                    navController.navigate(Screen.ListaEquipos.createRoute(false))
                },
                onRegistrarEquipo = {
                    registroEquipoViewModel.iniciarNuevo()
                    navController.navigate(Screen.RegistrarEquipo.route)
                },
                onNuevaPrueba = {
                    navController.navigate(Screen.ListaEquipos.createRoute(true))
                },
                onCrearUsuario = {
                    navController.navigate(Screen.CrearUsuario.route)
                },
                onAdministrarUsuarios = {
                    navController.navigate(Screen.Usuarios.route)
                },
                onCerrarSesion = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Inicio.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CrearUsuario.route) {
            val crearUsuarioViewModel: CrearUsuarioViewModel = viewModel(
                factory = CrearUsuarioViewModelFactory()
            )
            CrearUsuarioScreen(
                viewModel = crearUsuarioViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.Usuarios.route) {
            val usuariosViewModel: UsuariosViewModel = viewModel(
                factory = UsuariosViewModelFactory()
            )
            UsuariosScreen(
                viewModel = usuariosViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Screen.RegistrarEquipo.route) {
            RegistroEquipoScreen(
                viewModel = registroEquipoViewModel,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ListaEquipos.route,
            arguments = listOf(navArgument("seleccionar") { type = NavType.BoolType })
        ) { backStackEntry ->
            val seleccionar = backStackEntry.arguments?.getBoolean("seleccionar") ?: false
            ListaEquiposScreen(
                viewModel = listaEquiposViewModel,
                onEquipoClick = { equipoId ->
                    if (seleccionar) {
                        navController.navigate(Screen.NuevaPrueba.createRoute(equipoId))
                    } else {
                        navController.navigate(Screen.FichaEquipo.createRoute(equipoId))
                    }
                },
                onRegistrarClick = {
                    registroEquipoViewModel.iniciarNuevo()
                    navController.navigate(Screen.RegistrarEquipo.route)
                }
            )
        }

        composable(
            route = Screen.FichaEquipo.route,
            arguments = listOf(navArgument("equipoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val equipoId = backStackEntry.arguments?.getInt("equipoId") ?: 0
            val app = LocalContext.current.applicationContext as Application
            val fichaEquipoViewModel: FichaEquipoViewModel = viewModel(
                factory = FichaEquipoViewModelFactory(app, equipoId)
            )
            FichaEquipoScreen(
                viewModel = fichaEquipoViewModel,
                onNuevaPrueba = {
                    navController.navigate(Screen.NuevaPrueba.createRoute(equipoId))
                },
                onEditarEquipo = {
                    registroEquipoViewModel.cargarParaEditar(equipoId)
                    navController.navigate(Screen.RegistrarEquipo.route)
                },
                onEditarPrueba = { pruebaId ->
                    navController.navigate(Screen.EditarPrueba.createRoute(equipoId, pruebaId))
                },
                onEliminado = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.NuevaPrueba.route,
            arguments = listOf(navArgument("equipoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val equipoId = backStackEntry.arguments?.getInt("equipoId") ?: 0
            val app = LocalContext.current.applicationContext as Application
            val nuevaPruebaViewModel: NuevaPruebaViewModel = viewModel(
                factory = NuevaPruebaViewModelFactory(app, equipoId)
            )
            NuevaPruebaScreen(
                viewModel = nuevaPruebaViewModel,
                onGuardado = { pruebaId ->
                    navController.navigate(Screen.Resumen.createRoute(equipoId, pruebaId)) {
                        popUpTo(Screen.NuevaPrueba.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.EditarPrueba.route,
            arguments = listOf(
                navArgument("equipoId") { type = NavType.IntType },
                navArgument("pruebaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val equipoId = backStackEntry.arguments?.getInt("equipoId") ?: 0
            val pruebaId = backStackEntry.arguments?.getInt("pruebaId") ?: 0
            val app = LocalContext.current.applicationContext as Application
            val editarPruebaViewModel: NuevaPruebaViewModel = viewModel(
                factory = NuevaPruebaViewModelFactory(app, equipoId, pruebaId)
            )
            NuevaPruebaScreen(
                viewModel = editarPruebaViewModel,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Resumen.route,
            arguments = listOf(
                navArgument("equipoId") { type = NavType.IntType },
                navArgument("pruebaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val equipoId = backStackEntry.arguments?.getInt("equipoId") ?: 0
            val pruebaId = backStackEntry.arguments?.getInt("pruebaId") ?: 0
            val app = LocalContext.current.applicationContext as Application
            val resumenViewModel: ResumenViewModel = viewModel(
                factory = ResumenViewModelFactory(app, equipoId, pruebaId)
            )
            ResumenScreen(
                viewModel = resumenViewModel,
                onVolverFicha = {
                    val volvio = navController.popBackStack(Screen.FichaEquipo.route, false)
                    if (!volvio) {
                        navController.navigate(Screen.FichaEquipo.createRoute(equipoId)) {
                            popUpTo(Screen.Resumen.route) { inclusive = true }
                        }
                    }
                },
                onIrLista = {
                    navController.navigate(Screen.ListaEquipos.createRoute(false)) {
                        popUpTo(Screen.Inicio.route)
                    }
                }
            )
        }
    }
}
