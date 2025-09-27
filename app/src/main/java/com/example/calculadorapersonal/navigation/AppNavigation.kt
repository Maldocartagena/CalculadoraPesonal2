package com.example.calculadorapersonal.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.calculadorapersonal.ui.HistorialScreen
import com.example.calculadorapersonal.ui.Calculadora
import androidx.compose.ui.platform.LocalContext



// Define rutas de navegación
object Destinos {
    const val CALCULADORA = "calculadora"
    const val HISTORIAL = "historial"
}

@Composable
// Esta función "AppNavigation" controla la navegación entre pantallas
fun AppNavigation(navController: NavHostController = rememberNavController()) {
// utiliza contexto para utilizar informacion del entorno de la ui necesaria para la aplicacion
    val context = LocalContext.current // obtenemos el contexto actual

    // Navhost es como el contenedor de todas las pantallas
    NavHost(navController = navController, startDestination = Destinos.CALCULADORA) {

        // Composable para la pantalla Calculadora
        // Aqui le decimos que hacer cuado el usuario quiere navegar al historial
        composable(Destinos.CALCULADORA) {
            Calculadora(
                onNavigateToHistorial = { navController.navigate(Destinos.HISTORIAL) }
            )
        }
        // Composable para la pantalla Historial
        // Pasamos el navController para poder volver a la calculadora atras con la flecha
        composable(Destinos.HISTORIAL) {
            HistorialScreen(navController = navController) // Pasamos navController aquí
        }
    }
}