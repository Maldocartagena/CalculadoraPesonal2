package com.example.calculadorapersonal.Data

import android.content.Context
import android.content.SharedPreferences

// Este objeto nos sirve para guardar de manera local los IDs de las transacciones
// que queremos ocultar en la UI. Así podemos borrarlas de la UI sin tocar Firebase.
object SharedPreferencesHelper {

    // Nombre del archivo de preferencias
    private const val PREFS_NAME = "calculadora_prefs"

    // Clave para almacenar los IDs ocultos
    private const val KEY_OCULTOS = "transacciones_ocultas"

    // Esta función devuelve las SharedPreferences
    // Usamos "fun" porque es una acción que hace algo: devolver el objeto SharedPreferences
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Función para agregar un ID a la lista de ocultos
    // "fun" porque realiza la acción de agregar
    fun agregarOculto(context: Context, id: String) {
        // "val" porque la variable ocultos no va a cambiar de referencia
        // Obtenemos los IDs ya ocultos y los convertimos a mutableSet para poder agregar
        val ocultos = obtenerOcultos(context).toMutableSet()
        ocultos.add(id) // agregamos el nuevo ID
        // Guardamos de nuevo en SharedPreferences
        getPrefs(context).edit().putStringSet(KEY_OCULTOS, ocultos).apply()
    }

    // Función para obtener todos los IDs ocultos
    // Devuelve un Set de string cadena txt
    fun obtenerOcultos(context: Context): Set<String> {
        // Si no hay nada, devolvemos un Set vacío
        return getPrefs(context).getStringSet(KEY_OCULTOS, emptySet()) ?: emptySet()
    }

    // Función para limpiar todos los IDs ocultos
    // Útil si queremos restaurar todas las transacciones visibles
    fun limpiarOcultos(context: Context) {
        // "edit().remove().apply()" borra la clave de SharedPreferences
        getPrefs(context).edit().remove(KEY_OCULTOS).apply()
    }
}
