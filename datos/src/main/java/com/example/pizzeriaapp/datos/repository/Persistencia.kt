package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.Cuenta
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.RegistroActividad
import com.example.pizzeriaapp.datos.model.Repartidor
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.utilidades.codificarLinea
import com.example.pizzeriaapp.utilidades.decodificarLinea
import com.example.pizzeriaapp.utilidades.fechaDesdeTexto
import java.io.File

// Donde se guardan los datos. En el telefono es un archivo; en las pruebas, la memoria.
interface Almacen {
    fun leer(): String?
    fun escribir(texto: String)
}

class AlmacenMemoria(var contenido: String? = null) : Almacen {
    override fun leer(): String? = contenido
    override fun escribir(texto: String) {
        contenido = texto
    }
}

// Archivo de texto en la carpeta privada de la app. Se escribe a un temporal y luego se renombra,
// asi un corte a mitad de escritura no deja el archivo roto.
class AlmacenArchivo(private val archivo: File) : Almacen {
    override fun leer(): String? = if (archivo.exists()) archivo.readText(Charsets.UTF_8) else null

    override fun escribir(texto: String) {
        val temporal = File(archivo.parentFile, archivo.name + ".tmp")
        temporal.writeText(texto, Charsets.UTF_8)
        if (!temporal.renameTo(archivo)) {
            archivo.writeText(texto, Charsets.UTF_8)
            temporal.delete()
        }
    }
}

class DatosGuardados(
    val clientes: List<Cliente>,
    val pedidos: List<Pedido>,
    val historial: List<RegistroActividad>,
    val cuentas: List<Cuenta>
)

// Convierte todos los datos a texto y de vuelta. Los productos y repartidores se buscan por nombre
// en el catalogo, porque no se guardan sus precios.
class Persistencia(private val catalogo: List<Producto>, private val repartidores: List<Repartidor>) {

    fun codificar(datos: DatosGuardados): String {
        val lineas = mutableListOf<String>()
        datos.clientes.forEach { lineas += codificarLinea(listOf("C") + campos(it)) }
        datos.pedidos.forEach { p ->
            lineas += codificarLinea(
                listOf("P", p.id) + campos(p.cliente) + listOf(
                    p.productos.joinToString("|") { it.nombre }, p.fecha.toString(), p.direccion, p.estado.name,
                    p.repartidor?.nombre ?: "", p.tamano.name, p.extras.joinToString("|"), p.preferencias
                )
            )
        }
        datos.historial.forEach {
            lineas += codificarLinea(listOf("H", it.marca.toString(), it.pedidoId, it.cliente, it.usuario, it.texto))
        }
        datos.cuentas.forEach {
            lineas += codificarLinea(
                listOf("U", it.usuario, it.sal, it.hash, it.rol.name, it.cliente, it.pregunta, it.salRespuesta, it.hashRespuesta)
            )
        }
        return lineas.joinToString("\n")
    }

    // Lanza una excepcion si el texto esta danado; el contenedor entonces parte de datos nuevos.
    fun decodificar(texto: String): DatosGuardados {
        val clientes = mutableListOf<Cliente>()
        val pedidos = mutableListOf<Pedido>()
        val historial = mutableListOf<RegistroActividad>()
        val cuentas = mutableListOf<Cuenta>()
        for (linea in texto.lines().filter { it.isNotBlank() }) {
            val f = decodificarLinea(linea)
            when (f[0]) {
                "C" -> clientes += cliente(f, 1)
                "P" -> pedidos += Pedido(
                    id = f[1], cliente = cliente(f, 2),
                    productos = f[7].split("|").filter { it.isNotEmpty() }.map { nombre -> catalogo.first { it.nombre == nombre } },
                    fecha = fechaDesdeTexto(f[8]), direccion = f[9], estado = EstadoPedido.valueOf(f[10]),
                    repartidor = repartidores.find { it.nombre == f[11] }, tamano = TamanoPizza.valueOf(f[12]),
                    extras = f[13].split("|").filter { it.isNotEmpty() }, preferencias = f[14]
                )
                "H" -> historial += RegistroActividad(f[1].toLong(), f[2], f[3], f[4], f[5])
                "U" -> cuentas += Cuenta(f[1], f[2], f[3], Rol.valueOf(f[4]), f[5], f[6], f[7], f[8])
                else -> throw IllegalArgumentException("Registro desconocido: ${f[0]}")
            }
        }
        return DatosGuardados(clientes, pedidos, historial, cuentas)
    }

    private fun campos(c: Cliente) = listOf(c.nombre, c.correo, c.telefono, c.direccion, c.preferencias)

    private fun cliente(f: List<String>, desde: Int) = Cliente(f[desde], f[desde + 1], f[desde + 2], f[desde + 3], f[desde + 4])
}
