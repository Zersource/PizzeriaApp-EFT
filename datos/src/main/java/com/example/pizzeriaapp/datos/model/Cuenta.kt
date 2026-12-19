package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Seguridad

// Cuenta de acceso. Guarda sal y hash de la clave y de la respuesta de seguridad, nunca el texto original.
// "cliente" es el nombre del cliente asociado (solo para el rol CLIENTE).
data class Cuenta(
    val usuario: String,
    val sal: String,
    val hash: String,
    val rol: Rol,
    val cliente: String,
    val pregunta: String,
    val salRespuesta: String,
    val hashRespuesta: String
) {
    // Devuelve la cuenta con una clave nueva (con sal nueva y hash).
    fun conClave(nuevaClave: String): Cuenta {
        val nuevaSal = Seguridad.nuevaSal()
        return copy(sal = nuevaSal, hash = Seguridad.hash(nuevaClave, nuevaSal))
    }

    // Compara la respuesta de seguridad (sin distinguir mayusculas) con su hash guardado.
    fun respuestaCorrecta(respuesta: String): Boolean =
        Seguridad.coincide(normalizar(respuesta), salRespuesta, hashRespuesta)

    companion object {
        fun normalizar(respuesta: String): String = respuesta.trim().lowercase()

        fun crear(
            usuario: String, clave: String, rol: Rol, cliente: String, pregunta: String, respuesta: String
        ): Cuenta {
            val sal = Seguridad.nuevaSal()
            val salRespuesta = Seguridad.nuevaSal()
            return Cuenta(
                usuario.trim().lowercase(), sal, Seguridad.hash(clave, sal), rol, cliente, pregunta,
                salRespuesta, Seguridad.hash(normalizar(respuesta), salRespuesta)
            )
        }
    }
}
