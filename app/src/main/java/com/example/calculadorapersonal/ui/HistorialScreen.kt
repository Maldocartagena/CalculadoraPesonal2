package com.example.calculadorapersonal.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.calculadorapersonal.data.FirestoreService
import com.example.calculadorapersonal.logic.Transaccion
import kotlinx.coroutines.flow.collectLatest

// Helper de SharedPreferences para almacenar IDs ocultos
object SharedPreferencesHelper {
    private const val PREFS_NAME = "calculadora_prefs"
    private const val KEY_OCULTOS = "transacciones_ocultas"

    //funcion para agregar ID a la lista de ocultos
    fun agregarOculto(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val actuales = prefs.getStringSet(KEY_OCULTOS, mutableSetOf()) ?: mutableSetOf()
        actuales.add(id)
        prefs.edit().putStringSet(KEY_OCULTOS, actuales).apply()
    }
    // funcion para obtener lista de ocultos
    fun obtenerOcultos(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_OCULTOS, mutableSetOf()) ?: emptySet()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(navController: NavHostController) {

    val context = LocalContext.current

    // Lista de transacciones obtenidas de Firestore
    var transacciones by remember { mutableStateOf(listOf<Transaccion>()) }

    // Mapa para controlar qué transacciones están seleccionadas con checkbox
    val seleccionMap = remember { mutableStateMapOf<String, Boolean>() }

    // Se lanza al iniciar la pantalla, obtiene las transacciones en tiempo real
    LaunchedEffect(Unit) {
        FirestoreService.obtenerTransacciones().collectLatest { lista ->
            val ocultos = SharedPreferencesHelper.obtenerOcultos(context)
            // Filtrar las transacciones ocultas
            transacciones = lista.reversed().filter { it.id !in ocultos }
            // Inicializar el estado de selección
            transacciones.forEach { seleccionMap.putIfAbsent(it.id, false) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // Barra superior con título y flecha para volver a  ui Calculadora
        TopAppBar(
            title = { Text("Historial") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            }
        )

        // Botón para "borrar" transacciones seleccionadas (solo de UI)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = {
                // Guardar en SharedPreferences los IDs seleccionados
                transacciones.filter { seleccionMap[it.id] == true }.forEach { trans ->
                    SharedPreferencesHelper.agregarOculto(context, trans.id)
                }
                // Eliminar de la UI
                transacciones = transacciones.filter { seleccionMap[it.id] != true }
                // Reiniciamos el estado de los checkboxes
                seleccionMap.keys.forEach { seleccionMap[it] = false }
            }) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar seleccionadas", tint = Color.Red)
            }
        }

        // Lista de transacciones con LazyColumn
        LazyColumn(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {
            // Si no hay transacciones, mostramos mensaje
            if (transacciones.isEmpty()) {
                item {
                    Text("No hay transacciones aún", color = Color.Gray)
                }
                // Si no Iteramos por cada transacción
            } else {
                // se utiliza items par iterar sobre cada transaccion
                // que crea un bloque para cada transaccion que se representa una trans en la ui
                items(transacciones) { trans ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(Color(0xFFF5F5F5))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // fila Checkbox y detalles de la transacción
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = seleccionMap[trans.id] ?: false,
                                onCheckedChange = { checked ->
                                    // Actualizamos el estado del checkbox
                                    seleccionMap[trans.id] = checked
                                }
                            )
                            //agrega espacio entre el checkbox y el texto.
                            Spacer(modifier = Modifier.width(8.dp))
                            //columna que muestra tipo + transaccion y debajo de flecha
                            Column {
                                Text("${trans.tipo} - ${trans.descripcion}")
                                Text(trans.fecha, color = Color.Gray)
                            }
                        }

                        // Monto con color según tipo
                        Text(
                            // formato de moneda
                            text = "$${String.format("%.2f", trans.monto)}",
                            color = if (trans.tipo.name == "INGRESO") Color(0xFF4CAF50) else Color(0xFFF44336),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

