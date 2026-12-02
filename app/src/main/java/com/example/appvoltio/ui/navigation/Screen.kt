package com.example.appvoltio.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")

    object Inicio : Screen("inicio/{esAdmin}") {
        fun createRoute(esAdmin: Boolean) = "inicio/$esAdmin"
    }

    object CrearUsuario : Screen("crear_usuario")

    object Usuarios : Screen("usuarios")

    object RegistrarEquipo : Screen("registrar_equipo")

    object ListaEquipos : Screen("lista_equipos/{seleccionar}") {
        fun createRoute(seleccionar: Boolean) = "lista_equipos/$seleccionar"
    }

    object FichaEquipo : Screen("ficha_equipo/{equipoId}") {
        fun createRoute(equipoId: Int) = "ficha_equipo/$equipoId"
    }

    object NuevaPrueba : Screen("nueva_prueba/{equipoId}") {
        fun createRoute(equipoId: Int) = "nueva_prueba/$equipoId"
    }

    object EditarPrueba : Screen("editar_prueba/{equipoId}/{pruebaId}") {
        fun createRoute(equipoId: Int, pruebaId: Int) = "editar_prueba/$equipoId/$pruebaId"
    }

    object Resumen : Screen("resumen/{equipoId}/{pruebaId}") {
        fun createRoute(equipoId: Int, pruebaId: Int) = "resumen/$equipoId/$pruebaId"
    }
}
