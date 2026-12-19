package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.validarDatosCliente

// Cliente de la pizzeria: un Usuario con desestructuracion e igualdad por nombre y correo.

// Cliente de la pizzeria: nombre, correo, telefono, direccion y preferencias de compra.
class Cliente(
    nombre: String,
    correo: String,
    telefono: String,
    val direccion: String = "",
    val preferencias: String = ""
) : Usuario(nombre, correo, telefono) {

    // Permite  val (nombre, correo, telefono) = cliente
    operator fun component1(): String = nombre
    operator fun component2(): String = correo
    operator fun component3(): String = telefono

    // Dos clientes son el mismo si coinciden nombre y correo (el telefono puede cambiar).
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Cliente) return false
        return nombre.trim().equals(other.nombre.trim(), ignoreCase = true) &&
            correo.trim().equals(other.correo.trim(), ignoreCase = true)
    }

    override fun hashCode(): Int = 31 * nombre.trim().lowercase().hashCode() + correo.trim().lowercase().hashCode()

    override fun toString(): String = "Cliente $nombre <$correo>"
}

// Unica puerta para crear un cliente desde un formulario: valida los campos y arma el objeto.
fun crearCliente(
    nombre: String, correo: String, telefono: String, direccion: String = "", preferencias: String = ""
): Resultado<Cliente> =
    when (val datos = validarDatosCliente(nombre, correo, telefono)) {
        is Resultado.Error -> datos
        is Resultado.Exito -> Resultado.Exito(
            Cliente(datos.valor.nombre, datos.valor.correo, datos.valor.telefono, direccion.trim(), preferencias.trim())
        )
    }
