package com.example.pizzeriaapp.utilidades

import java.security.MessageDigest
import java.security.SecureRandom

// Manejo de contrasenas: nunca se guarda la clave, solo una sal aleatoria y su hash (SHA-256 repetido).
object Seguridad {
    private const val ITERACIONES = 5_000

    // Genera una sal aleatoria de 16 bytes en texto.
    fun nuevaSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Calcula el hash SHA-256 repetido 5000 veces de la clave con su sal.
    fun hash(clave: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var actual = (sal + clave).toByteArray(Charsets.UTF_8)
        repeat(ITERACIONES) { actual = digest.digest(actual) }
        return actual.joinToString("") { "%02x".format(it) }
    }

    // Comparacion en tiempo constante, para no filtrar informacion por el tiempo de respuesta.
    fun coincide(clave: String, sal: String, hashGuardado: String): Boolean {
        val calculado = hash(clave, sal)
        if (calculado.length != hashGuardado.length) return false
        var diferencia = 0
        for (i in calculado.indices) diferencia = diferencia or (calculado[i].code xor hashGuardado[i].code)
        return diferencia == 0
    }
}

const val LARGO_MINIMO_CLAVE = 6

// null si la clave cumple: minimo 6 caracteres, con al menos una letra y un numero.
fun validarClave(clave: String): String? = when {
    clave.length < LARGO_MINIMO_CLAVE -> "La contrase\u00F1a debe tener al menos $LARGO_MINIMO_CLAVE caracteres."
    clave.none { it.isLetter() } || clave.none { it.isDigit() } -> "La contrase\u00F1a debe tener letras y n\u00FAmeros."
    else -> null
}
