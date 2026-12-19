package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.Repartidor
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.utilidades.Fecha
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Guarda los pedidos en una lista local. Para saber si el cliente existe consulta la interfaz de clientes.
// Cada cambio queda anotado en el historial con el nombre de quien lo hizo.
class PedidosEnMemoria(
    private val clientes: RepositorioClientes,
    private val repartidores: RepositorioRepartidores,
    private val historial: RepositorioHistorial,
    private val usuario: () -> String = { "Sistema" },
    private val alCambiar: suspend () -> Unit = {}
) : RepositorioPedidos {
    private val mutex = Mutex()
    private val pedidos = mutableListOf<Pedido>()
    private var contador = 0
    private val _cambios = MutableStateFlow(0)
    override val cambios: StateFlow<Int> = _cambios.asStateFlow()

    override suspend fun registrar(
        cliente: Cliente, productos: List<Producto>, fecha: Fecha, direccion: String,
        tamano: TamanoPizza, extras: List<String>, preferencias: String
    ): Pedido {
        require(clientes.estaRegistrado(cliente)) { "El cliente ${cliente.nombre} no esta registrado." }
        val pedido = mutex.withLock {
            // Contador propio: al eliminar pedidos los numeros no se repiten.
            contador += 1
            Pedido("P-%03d".format(contador), cliente, productos, fecha, direccion, tamano = tamano,
                extras = extras, preferencias = preferencias).also { pedidos.add(it) }
        }
        anotar(pedido, "Pedido creado: ${productos.size} producto(s), tama\u00F1o ${tamano.etiqueta}")
        avisarCambio()
        return pedido
    }

    override suspend fun obtenerTodos(): List<Pedido> {
        delay(TIEMPO_CARGA_MS)
        return obtenerActuales()
    }

    override suspend fun obtenerActuales(): List<Pedido> = mutex.withLock { pedidos.toList() }

    override suspend fun buscar(id: String): Pedido? = mutex.withLock { pedidos.find { it.id == id } }

    override suspend fun avanzar(id: String, automatico: Boolean): Pedido {
        val disponibles = repartidores.obtenerTodos()
        val nuevo = cambiar(id) { pedido ->
            if (pedido.estado == EstadoPedido.EN_PREPARACION) pedido.avanzar(menosOcupado(disponibles)) else pedido.avanzar()
        }
        val quien = nuevo.repartidor?.let { " con ${it.nombre}" } ?: ""
        anotar(nuevo, "Estado: ${nuevo.estado.etiqueta}$quien", automatico)
        avisarCambio()
        return nuevo
    }

    override suspend fun cancelar(id: String): Pedido {
        val nuevo = cambiar(id) { it.cancelar() }
        anotar(nuevo, "Pedido cancelado")
        avisarCambio()
        return nuevo
    }

    override suspend fun actualizar(
        id: String, direccion: String, preferencias: String, tamano: TamanoPizza, extras: List<String>
    ): Pedido {
        val nuevo = cambiar(id) { it.editar(direccion, preferencias, tamano, extras) }
        anotar(nuevo, "Pedido editado: tama\u00F1o ${tamano.etiqueta}, ${extras.size} extra(s)")
        avisarCambio()
        return nuevo
    }

    override suspend fun eliminar(id: String): Pedido {
        val quitado = mutex.withLock {
            val pedido = pedidos.find { it.id == id }
            requireNotNull(pedido) { "No existe el pedido $id." }
            require(pedido.estado != EstadoPedido.EN_CAMINO) { "El pedido $id va en camino y no se puede eliminar." }
            pedidos.remove(pedido)
            pedido
        }
        anotar(quitado, "Pedido eliminado")
        avisarCambio()
        return quitado
    }

    override suspend fun reemplazarCliente(anterior: Cliente, nuevo: Cliente) {
        val hubo = mutex.withLock {
            var cambio = false
            for (i in pedidos.indices) if (pedidos[i].cliente == anterior) {
                pedidos[i] = pedidos[i].conCliente(nuevo)
                cambio = true
            }
            cambio
        }
        if (hubo) avisarCambio()
    }

    override suspend fun restaurar(lista: List<Pedido>) = mutex.withLock {
        pedidos.clear()
        pedidos.addAll(lista)
        contador = lista.maxOfOrNull { it.id.removePrefix("P-").toIntOrNull() ?: 0 } ?: 0
        Unit
    }

    // El que tiene menos pedidos en camino. Se llama dentro del mutex.
    private fun menosOcupado(disponibles: List<Repartidor>): Repartidor? =
        disponibles.minByOrNull { repartidor ->
            pedidos.count { it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.nombre == repartidor.nombre }
        }

    // Aplica un cambio a un pedido de forma exclusiva (mutex) y deja el resultado en la lista; falla si no existe.
    private suspend fun cambiar(id: String, transformar: (Pedido) -> Pedido): Pedido = mutex.withLock {
        val posicion = pedidos.indexOfFirst { it.id == id }
        require(posicion >= 0) { "No existe el pedido $id." }
        transformar(pedidos[posicion]).also { pedidos[posicion] = it }
    }

    // Registra en el historial una accion hecha sobre el pedido.
    private suspend fun anotar(pedido: Pedido, texto: String, automatico: Boolean = false) =
        historial.anotar(pedido.id, pedido.cliente.nombre, if (automatico) "Sistema" else usuario(), texto)

    // Notifica a quien observa los pedidos y a la persistencia que hubo un cambio.
    private suspend fun avisarCambio() {
        _cambios.update { it + 1 }
        alCambiar()
    }
}
