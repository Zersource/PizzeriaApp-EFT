package com.example.pizzeriaapp.utilidades

// Manejo de errores reutilizable: una operacion termina en Exito (con un valor) o en Error (con un mensaje).
sealed class Resultado<out T> {
    // Operacion correcta, con su valor.
    data class Exito<out T>(val valor: T) : Resultado<T>()
    // Operacion fallida, con el mensaje para el usuario.
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

// Ejecuta el bloque y convierte los errores en Resultado.Error: las IllegalArgumentException (require) traen un
// mensaje pensado para el usuario; cualquier otra excepcion se informa con un mensaje general y no cierra la app.
// Es inline para que el bloque pueda llamar funciones suspend desde una corrutina.
inline fun <T> intentar(bloque: () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: IllegalArgumentException) {
        Resultado.Error(e.message ?: "Error desconocido")
    } catch (e: java.util.concurrent.CancellationException) {
        throw e
    } catch (e: Exception) {
        Resultado.Error("Ocurri\u00F3 un error inesperado. Intenta de nuevo.")
    }
