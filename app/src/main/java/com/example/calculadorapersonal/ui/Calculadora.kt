package com.example.calculadorapersonal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadorapersonal.Data.SharedPreferencesHelper
import com.example.calculadorapersonal.data.FirestoreService
import com.example.calculadorapersonal.logic.TipoTransaccion
import com.example.calculadorapersonal.logic.Transaccion
import com.example.calculadorapersonal.logic.validarTransaccion
import kotlinx.coroutines.launch


// Utiliza context para obtener informacion del entorno de la aplicacion
@Composable
fun Calculadora(onNavigateToHistorial: () -> Unit = {}) {
    val context = LocalContext.current


    // Estados para el input de monto y descripción
    var montoTexto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    // Escuchar las transacciones en tiempo real
    val transacciones by FirestoreService.obtenerTransacciones()
        .collectAsState(initial = emptyList())

    // Filtramos los que fueron ocultos en la UI (SharedPreferences)
    val ocultos = SharedPreferencesHelper.obtenerOcultos(context)
    val transaccionesVisibles = transacciones.filter { it.id !in ocultos }

    // Calculamos el saldo actual solo con los visibles
    val saldoActual = transaccionesVisibles.sumOf { t ->
        if (t.tipo == TipoTransaccion.INGRESO) t.monto else -t.monto
    }

    // Función para agregar transacción a Firestore
    fun agregarTransaccion(tipo: TipoTransaccion) {
        val error = validarTransaccion(montoTexto, descripcion)
        if (error != null) {
            mensajeError = error
            return
        }
        // Convertir monto a Double
        val monto = montoTexto.toDouble()
        // Crear objeto Transaccion
        val nuevaTransaccion = Transaccion(monto = monto, descripcion = descripcion, tipo = tipo)

        // Agregar a Firestore
        scope.launch {
            // Usamos try-catch para manejar errores
            try {
                FirestoreService.agregarTransaccion(nuevaTransaccion)
            } catch (e: Exception) {
                mensajeError = "Error al guardar en la nube: ${e.message}"
            }
        }

        // Limpiar inputs
        montoTexto = ""
        descripcion = ""
        mensajeError = ""
    }
     // Contenido de la pantalla
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título
        Text(
            "Calculadora de Gastos",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4285F4)
        )

        // Tarjeta de saldo
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
        ) {
            // Mostrar saldo actual
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //
                Text("Saldo Disponible", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "$${String.format("%.2f", saldoActual)}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (saldoActual >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
            }
        }

        // Input de monto
        OutlinedTextField(
            value = montoTexto,
            onValueChange = { montoTexto = it; mensajeError = "" },
            label = { Text("Monto") },
            placeholder = { Text("0.00") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input de descripción
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it; mensajeError = "" },
            label = { Text("Descripción") },
            placeholder = { Text("¿Qué compraste o recibiste?") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (mensajeError.isNotEmpty()) {
            Text(text = mensajeError, color = Color.Red, fontSize = 14.sp)
        }

        // Botones de acción ingreso y gastos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { agregarTransaccion(TipoTransaccion.INGRESO) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp)
            ) { Text("INGRESO", fontWeight = FontWeight.Bold) }

            Button(
                onClick = { agregarTransaccion(TipoTransaccion.GASTO) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                shape = RoundedCornerShape(8.dp)
            ) { Text("GASTO", fontWeight = FontWeight.Bold) }

            // LIMPIAR transacciones visibles en UI usando SharedPreferences
            Button(
                onClick = {
                    // Agregamos todos los IDs visibles a SharedPreferences
                    transaccionesVisibles.forEach { SharedPreferencesHelper.agregarOculto(context, it.id) }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                shape = RoundedCornerShape(8.dp)
            ) { Text("LIMPIAR", fontWeight = FontWeight.Bold) }
        }

        // Transacciones recientes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Transacciones Recientes", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            TextButton(
                onClick = onNavigateToHistorial,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF4285F4))
            ) {
                Icon(Icons.Default.List, contentDescription = "Ver historial", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ver Todo")
            }
        }

        // Mostrar solo las 3 más recientes
        transaccionesVisibles.take(3).forEach { trans ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                // Mostrar detalles de la transacción
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mostrar tipo, descripción y monto
                    Column {
                        Text("${trans.tipo} - ${trans.descripcion}")
                        Text(trans.fecha, fontSize = 12.sp, color = Color.Gray)
                    }
                    // Mostrar monto con color según tipo
                    Text(
                        // formato de moneda/Dolar
                        text = "$${String.format("%.2f", trans.monto)}",
                        color = if (trans.tipo == TipoTransaccion.INGRESO) Color(0xFF4CAF50) else Color(0xFFF44336),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
