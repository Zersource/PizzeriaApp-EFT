package com.example.pizzeriaapp.utilidades

// Validaciones con Regex y rangos (logica de la semana 3).

private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

// Acepta 12 digitos (2 de pais + 10) con espacios, guiones, puntos, parentesis o "+" entre medio.
private val REGEX_TELEFONO = Regex("""^\+?(\d{2})[\s.-]*\(?(\d{3})\)?[\s.-]*(\d{3})[\s.-]*(\d{4})$""")

val CANTIDAD_PERMITIDA: IntRange = 1..100

// Indica si el correo tiene un formato valido.
fun esCorreoValido(correo: String): Boolean = REGEX_CORREO.matches(correo.trim())

// Devuelve el telefono en formato uniforme +XX (XXX) XXX-XXXX, o null si no calza con el patron.
fun formatearTelefono(telefono: String): String? {
    val m = REGEX_TELEFONO.matchEntire(telefono.trim()) ?: return null
    val (pais, area, bloque1, bloque2) = m.destructured
    return "+$pais ($area) $bloque1-$bloque2"
}

// Indica si la cantidad esta dentro del rango permitido.
fun cantidadValida(cantidad: Int): Boolean = cantidad in CANTIDAD_PERMITIDA

// Datos de un cliente ya validados (telefono en formato uniforme).
data class DatosCliente(val nombre: String, val correo: String, val telefono: String)

// Valida los tres campos del formulario y junta todos los errores en un solo mensaje.
fun validarDatosCliente(nombre: String, correo: String, telefono: String): Resultado<DatosCliente> {
    val errores = mutableListOf<String>()
    if (nombre.isBlank()) errores.add("El nombre no puede estar vac\u00EDo.")
    if (!esCorreoValido(correo)) errores.add("El correo no es v\u00E1lido (ej. ana@correo.cl).")
    val telefonoFormateado = formatearTelefono(telefono)
    if (telefonoFormateado == null) errores.add("El tel\u00E9fono no es v\u00E1lido (12 d\u00EDgitos, ej. 56 322 123 4567).")

    return if (errores.isEmpty() && telefonoFormateado != null) {
        Resultado.Exito(DatosCliente(nombre.trim(), correo.trim(), telefonoFormateado))
    } else {
        Resultado.Error(errores.joinToString("\n"))
    }
}

// Errores del formulario de pedido: null significa que el campo esta correcto.
data class ErroresPedido(
    val cliente: String?,
    val cantidad: String?,
    val direccion: String?,
    val productos: String?
) {
    val valido: Boolean get() = cliente == null && cantidad == null && direccion == null && productos == null
}

const val LARGO_MINIMO_DIRECCION = 5

// Se llama con cada tecla, para validar en tiempo real.
fun validarFormularioPedido(
    cliente: String,
    clientesRegistrados: Collection<String>,
    cantidad: String,
    direccion: String,
    productosElegidos: Int
): ErroresPedido {
    val numero = cantidad.trim().toIntOrNull()
    return ErroresPedido(
        cliente = when {
            cliente.isBlank() -> "Escribe el nombre del cliente."
            clientesRegistrados.none { it.equals(cliente.trim(), ignoreCase = true) } -> "Ese cliente no est\u00E1 registrado."
            else -> null
        },
        cantidad = if (numero == null || !cantidadValida(numero)) {
            "Ingresa un n\u00FAmero entre ${CANTIDAD_PERMITIDA.first} y ${CANTIDAD_PERMITIDA.last}."
        } else null,
        direccion = if (direccion.trim().length < LARGO_MINIMO_DIRECCION) {
            "La direcci\u00F3n debe tener al menos $LARGO_MINIMO_DIRECCION caracteres."
        } else null,
        productos = if (productosElegidos == 0) "Marca al menos un producto." else null
    )
}
