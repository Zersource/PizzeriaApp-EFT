package com.example.pizzeriaapp.utilidades

// Formato de texto simple para guardar registros: un registro por linea, campos separados por tabulador.
// Los caracteres especiales se escapan para que un nombre con tabulador o salto de linea no rompa el archivo.

// Une los campos en una linea separada por tabuladores, escapando los caracteres especiales.
fun codificarLinea(campos: List<String>): String = campos.joinToString("\t") { escapar(it) }

// Separa una linea en sus campos y deshace el escape.
fun decodificarLinea(linea: String): List<String> = linea.split("\t").map { desescapar(it) }

// Reemplaza tabuladores, saltos de linea y la barra invertida por secuencias seguras.
private fun escapar(texto: String): String = buildString {
    for (c in texto) when (c) {
        '\\' -> append("\\\\")
        '\t' -> append("\\t")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        else -> append(c)
    }
}

// Deshace el reemplazo hecho por escapar.
private fun desescapar(texto: String): String = buildString {
    var i = 0
    while (i < texto.length) {
        val c = texto[i]
        if (c == '\\' && i + 1 < texto.length) {
            i++
            append(when (texto[i]) { 't' -> '\t'; 'n' -> '\n'; 'r' -> '\r'; else -> texto[i] })
        } else append(c)
        i++
    }
}

// "2026-11-14" -> Fecha. Lanza IllegalArgumentException si el texto no es una fecha.
fun fechaDesdeTexto(texto: String): Fecha {
    val partes = texto.split("-").map { it.toIntOrNull() ?: throw IllegalArgumentException("Fecha invalida: $texto") }
    require(partes.size == 3) { "Fecha invalida: $texto" }
    return Fecha(partes[0], partes[1], partes[2])
}
