package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cuenta
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.validarClave

// Inicio de sesion y recuperacion de contrasena.
// Seguridad: claves con hash y sal, mensaje de error generico y bloqueo temporal tras varios intentos fallidos.
class ServicioAuth(
    private val cuentas: RepositorioCuentas,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) {
    // usuario -> (intentos fallidos, bloqueado hasta)
    private val fallos = mutableMapOf<String, Pair<Int, Long>>()

    // Valida usuario y clave; con 3 fallos seguidos bloquea la cuenta por un tiempo. El mensaje de error no dice cual de los dos datos fallo.
    suspend fun iniciarSesion(usuario: String, clave: String): Resultado<Cuenta> {
        val id = usuario.trim().lowercase()
        if (id.isEmpty() || clave.isEmpty()) return Resultado.Error("Ingresa tu usuario y tu contrase\u00F1a.")
        bloqueo(id)?.let { return it }

        val cuenta = cuentas.buscar(id)
        if (cuenta == null || !com.example.pizzeriaapp.utilidades.Seguridad.coincide(clave, cuenta.sal, cuenta.hash)) {
            return registrarFallo(id) ?: Resultado.Error("Usuario o contrase\u00F1a incorrectos.")
        }
        fallos.remove(id)
        return Resultado.Exito(cuenta)
    }

    // Paso 1 de la recuperacion: mostrar la pregunta de seguridad de la cuenta. Si el usuario no existe se
    // muestra igual la pregunta comun: asi nadie puede descubrir que usuarios existen; el error sale al responder.
    suspend fun preguntaDe(usuario: String): Resultado<String> {
        val cuenta = cuentas.buscar(usuario)
        return Resultado.Exito(cuenta?.pregunta ?: PREGUNTA_COMUN)
    }

    // Paso 2: si la respuesta es correcta y la clave nueva es valida, se cambia la clave.
    suspend fun restablecer(usuario: String, respuesta: String, nuevaClave: String): Resultado<Unit> {
        val id = usuario.trim().lowercase()
        bloqueo(id)?.let { return it }
        val cuenta = cuentas.buscar(id)
        // Mismo mensaje si el usuario no existe o si la respuesta es incorrecta.
        if (cuenta == null || !cuenta.respuestaCorrecta(respuesta)) {
            return registrarFallo(id) ?: Resultado.Error(ERROR_RECUPERACION)
        }
        validarClave(nuevaClave)?.let { return Resultado.Error(it) }
        cuentas.guardar(cuenta.conClave(nuevaClave))
        fallos.remove(id)
        return Resultado.Exito(Unit)
    }

    // Devuelve el error de bloqueo si la cuenta esta bloqueada en este momento; null si no.
    private fun bloqueo(id: String): Resultado.Error? {
        val hasta = fallos[id]?.second ?: return null
        val restante = hasta - reloj()
        if (restante <= 0) return null
        return Resultado.Error("Demasiados intentos. Espera ${(restante + 999) / 1000} segundos.")
    }

    // Devuelve el error de bloqueo si este fallo agota los intentos; null si todavia quedan.
    private fun registrarFallo(id: String): Resultado.Error? {
        val intentos = (fallos[id]?.first ?: 0) + 1
        return if (intentos >= MAX_INTENTOS) {
            fallos[id] = 0 to reloj() + BLOQUEO_MS
            Resultado.Error("Demasiados intentos. Espera ${BLOQUEO_MS / 1000} segundos.")
        } else {
            fallos[id] = intentos to 0L
            null
        }
    }

    companion object {
        const val MAX_INTENTOS = 3
        const val BLOQUEO_MS = 30_000L
        const val PREGUNTA_COMUN = "\u00BFCu\u00E1l es tu pizza favorita?"
        const val ERROR_RECUPERACION = "Usuario o respuesta incorrectos."
    }
}
