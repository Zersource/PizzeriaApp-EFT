package com.example.pizzeriaapp.utilidades

// Manejo de errores reutilizable: una operacion termina en Exito (con un valor) o en Error (con un mensaje).
sealed class Resultado<out T> {
    data class Exito<out T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

// Ejecuta el bloque y convierte las IllegalArgumentException (require) en Resultado.Error.
// Es inline para que el bloque pueda llamar funciones suspend desde una corrutina.
inline fun <T> intentar(bloque: () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: IllegalArgumentException) {
        Resultado.Error(e.message ?: "Error desconocido")
    }
