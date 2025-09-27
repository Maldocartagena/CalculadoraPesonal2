package com.example.calculadorapersonal.logic

import java.text.SimpleDateFormat
import java.util.*

// Clase para representar una transacción
enum class TipoTransaccion { INGRESO, GASTO }

// Clase para representar una transacción
data class Transaccion(
    val id: String = "",  // ID de Firestore
    val monto: Double = 0.0, // Monto de la transacción
    val descripcion: String = "",
    val tipo: TipoTransaccion = TipoTransaccion.GASTO,
    val fecha: String = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
)

// Función para validar una transacción
fun validarTransaccion(montoTexto: String, descripcion: String): String? {
    val monto = montoTexto.toDoubleOrNull()
    // Si el monto no es válido o es 0 NULL, devuelve un mensaje de error
    return when {
        monto == null || monto <= 0 -> "Ingresa un monto válido mayor a 0"
        descripcion.isBlank() -> "Ingresa una descripción"
        else -> null
    }
}
