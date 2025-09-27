package com.example.calculadorapersonal.data

import com.example.calculadorapersonal.logic.Transaccion
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await


// FirestoreService maneja todo lo relacionado con Firebase
// Se usa "object" porque queremos un único lugar centralizado para estas funciones
object FirestoreService {

    // es nuestra bd de firestore

    private val db = FirebaseFirestore.getInstance()

    //es la colección donde guardamos todas las transacciones
    private val coleccion = db.collection("transacciones")

    // Guardar transacción y asignar automáticamente ID de Firestore

    //Funcion de agregar transaccion
    //usamos "suspend fun" porque es una operación que tarda un poco y se ejecuta segundo plano
    suspend fun agregarTransaccion(transaccion: Transaccion) {
        val docRef = coleccion.document() // Genera ID único.
        // se utiliza para crear una copia del id generado
        val transConId = transaccion.copy(id = docRef.id)
        docRef.set(transConId).await() // Guardamos la transacción en la nube firestore
    }

    // Obtener todas las transacciones en tiempo real con Flow
    fun obtenerTransacciones(): Flow<List<
            Transaccion>> = callbackFlow { //genera el flujo de llamda y oyente
        val listener = coleccion // se utiliza para escuchar cambios en la colección
            .orderBy("fecha") // define el orden que se devolveran los datos
            // es una devolucion de llamada que se utiliza para escuchar cambios en la colección
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)// si se produce un error en el flujo
                    //vuelve esuchar cambios en la coleccion
                    return@addSnapshotListener
                }
                // Convertimos los documentos de Firestore a objetos Transaccion
                val lista = snapshot?.documents
                    //ignora los doc nullos autotomatico
                    ?.mapNotNull { it.toObject(Transaccion::class.java) }
                    ?: emptyList()
                // envia las transaccion al flow que esta esuchando
                trySend(lista)
            }
        //Mantiene activo el oyente de cambios en la colección hasta que nose necesite
        awaitClose { listener.remove() }
    }

    // Esta función "eliminarTransaccion" borra una transacción de Firestore por su ID
    // También usamos "suspend fun" porque tarda un poco y se ejecuta en segundo plano
    suspend fun eliminarTransaccion(id: String) {
        coleccion.document(id).delete().await()
    }
}


