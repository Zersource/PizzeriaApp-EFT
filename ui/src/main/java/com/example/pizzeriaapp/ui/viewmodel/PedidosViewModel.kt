package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.FiltroPedidos
import com.example.pizzeriaapp.datos.model.OrdenPedidos
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.Sesion
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.datos.model.filtrar
import com.example.pizzeriaapp.datos.model.textoCompartir
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.utilidades.Fecha
import com.example.pizzeriaapp.utilidades.LARGO_MINIMO_DIRECCION
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.formatoPesos
import com.example.pizzeriaapp.utilidades.intentar
import com.example.pizzeriaapp.utilidades.validarFormularioPedido
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

// Listado de pedidos (con filtros), formulario de pedido nuevo, edicion y eliminacion.
// El personal ve y gestiona todo; el cliente solo ve sus propios pedidos.
class PedidosViewModel(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    private val productos: RepositorioProductos,
    private val sesion: Sesion,
    private val prepararDatos: suspend () -> Unit,
    private val hoy: () -> Fecha = { Fecha.hoy() }
) : ViewModelConProgreso() {

    private val _estado = MutableLiveData(PedidosUiState())
    val estado: LiveData<PedidosUiState> = _estado

    // Avisos de una sola vez para la Activity: debe iniciar el servicio o cambiar de pantalla.
    private val _porSeguir = MutableLiveData<String?>(null)
    val porSeguir: LiveData<String?> = _porSeguir

    private val _creado = MutableLiveData<String?>(null)
    val creado: LiveData<String?> = _creado

    private var actuales: List<Pedido> = emptyList()
    private var registrados: List<Cliente> = emptyList()
    private var catalogo: List<Producto> = emptyList()
    private var destacado: String? = null
    private var filtro = FiltroPedidos()

    private val esPersonal: Boolean get() = sesion.cuenta?.rol == Rol.PERSONAL

    init {
        // Si el servicio cambia un pedido, la lista abierta se actualiza sola (seguimiento en tiempo real).
        viewModelScope.launch {
            pedidos.cambios.drop(1).collect { publicar(pedidos.obtenerActuales()) }
        }
    }

    // Carga los pedidos con indicador de progreso.
    fun cargar(mensaje: String = Pantalla.PEDIDOS.mensajeCarga) {
        if (cargando) return
        ejecutarConProgreso(mensaje, pantallaCompleta = true) {
            prepararDatos()
            catalogo = productos.obtenerTodos()
            registrados = clientes.obtenerActuales()
            publicar(pedidos.obtenerActuales())
        }
    }

    // Filtra la lista por texto (cliente, numero o producto).
    fun buscar(texto: String) {
        filtro = filtro.copy(texto = texto)
        publicar(actuales)
    }

    // Filtra la lista por estado (null = todos).
    fun filtrarPorEstado(estado: EstadoPedido?) {
        filtro = filtro.copy(estado = estado)
        publicar(actuales)
    }

    // Cambia el orden de la lista.
    fun ordenar(orden: OrdenPedidos) {
        filtro = filtro.copy(orden = orden)
        publicar(actuales)
    }

    // La aplicacion se abrio desde un enlace de confirmacion.
    fun abrirEnlace(id: String?) {
        if (id == null) {
            mostrarAviso("El enlace no corresponde a un pedido v\u00E1lido.", true)
            return
        }
        viewModelScope.launch {
            prepararDatos()
            val pedido = pedidos.buscar(id)?.takeIf { visible(it) }
            if (pedido == null) {
                mostrarAviso("No existe el pedido $id.", true)
            } else {
                destacado = id
                filtro = FiltroPedidos()
                publicar(pedidos.obtenerActuales())
                mostrarAviso("Confirmaci\u00F3n abierta: $id, ${pedido.estado.etiqueta}.", false)
            }
        }
    }

    // cantidad es la cantidad de unidades de cada producto marcado.
    fun crearPedido(
        nombreCliente: String, cantidad: String, direccion: String, seleccion: List<String>,
        tamano: TamanoPizza = TamanoPizza.MEDIANA, extras: List<String> = emptyList(), preferencias: String = ""
    ) {
        if (cargando) return
        if (!esPersonal) {
            mostrarAviso("Solo el personal puede registrar pedidos.", true)
            return
        }
        val errores = validarFormularioPedido(
            nombreCliente, registrados.map { it.nombre }, cantidad, direccion, seleccion.size
        )
        val cliente = registrados.lastOrNull { it.nombre.equals(nombreCliente.trim(), ignoreCase = true) }
        if (!errores.valido || cliente == null) {
            mostrarAviso("Revisa los campos marcados en el formulario.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Guardando pedido...", pantallaCompleta = false) {
            val elegidos = productos.buscarPorNombres(seleccion)
            val unidades = elegidos.flatMap { producto -> List(cantidad.trim().toInt()) { producto } }
            val resultado = intentar {
                pedidos.registrar(cliente, unidades, hoy(), direccion.trim(), tamano, extras, preferencias.trim())
            }
            when (resultado) {
                is Resultado.Exito -> {
                    mostrarAviso("Pedido ${resultado.valor.id} creado para ${cliente.nombre}", false)
                    _creado.value = resultado.valor.id
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Datos de un pedido para precargar el formulario de edicion (solo si se puede editar).
    fun edicion(id: String): EdicionUi? = actuales.find { it.id == id && puedeEditar(it) }?.let {
        EdicionUi(
            it.id, it.cliente.nombre, "${it.productos.size} producto(s) - ${it.fecha}",
            it.direccion, it.preferencias, it.tamano, it.extras
        )
    }

    // Guarda los cambios de un pedido en preparacion, validando la direccion.
    fun editarPedido(id: String, direccion: String, preferencias: String, tamano: TamanoPizza, extras: List<String>) {
        if (cargando) return
        if (!esPersonal) {
            mostrarAviso("Solo el personal puede editar pedidos.", true)
            return
        }
        if (direccion.trim().length < LARGO_MINIMO_DIRECCION) {
            mostrarAviso("La direcci\u00F3n debe tener al menos $LARGO_MINIMO_DIRECCION caracteres.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Guardando cambios...", pantallaCompleta = false) {
            when (val resultado = intentar { pedidos.actualizar(id, direccion.trim(), preferencias.trim(), tamano, extras) }) {
                is Resultado.Exito -> {
                    mostrarAviso("Pedido $id actualizado", false)
                    _creado.value = id
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Elimina un pedido (solo el personal; no si va en camino).
    fun eliminar(id: String) {
        if (cargando) return
        if (!esPersonal) {
            mostrarAviso("Solo el personal puede eliminar pedidos.", true)
            return
        }
        viewModelScope.launch {
            when (val resultado = intentar { pedidos.eliminar(id) }) {
                is Resultado.Exito -> mostrarAviso("Pedido $id eliminado", false)
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Avanza el pedido al siguiente estado y pide iniciar su seguimiento con notificaciones.
    fun avanzar(id: String) {
        if (cargando) return
        if (!esPersonal) {
            mostrarAviso("Solo el personal puede cambiar el estado.", true)
            return
        }
        viewModelScope.launch {
            when (val resultado = intentar { pedidos.avanzar(id) }) {
                is Resultado.Exito -> {
                    mostrarAviso("Pedido $id: ${resultado.valor.estado.etiqueta}", false)
                    _porSeguir.value = id
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Cancela un pedido que aun no se entrego (solo el personal).
    fun cancelar(id: String) {
        if (cargando) return
        if (!esPersonal) {
            mostrarAviso("Solo el personal puede cancelar pedidos.", true)
            return
        }
        viewModelScope.launch {
            when (val resultado = intentar { pedidos.cancelar(id) }) {
                is Resultado.Exito -> mostrarAviso("Pedido $id cancelado", false)
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Texto del pedido listo para compartir con otra aplicacion.
    fun textoParaCompartir(id: String): String? = actuales.find { it.id == id }?.let(::textoCompartir)

    // La actividad ya inicio el seguimiento; se limpia para no repetirlo.
    fun seguimientoIniciado() {
        _porSeguir.value = null
    }

    // La actividad ya atendio el pedido recien creado; se limpia para no repetirlo.
    fun creacionAtendida() {
        _creado.value = null
    }

    // Un pedido es visible para todo el personal y, para un cliente, solo si es suyo.
    private fun visible(pedido: Pedido): Boolean {
        val cuenta = sesion.cuenta
        return when (cuenta?.rol) {
            Rol.PERSONAL -> true
            Rol.CLIENTE -> pedido.cliente.nombre.equals(cuenta.cliente, ignoreCase = true)
            null -> false
        }
    }

    // Solo el personal puede editar y solo mientras el pedido se prepara.
    private fun puedeEditar(pedido: Pedido) = esPersonal && pedido.estado == EstadoPedido.EN_PREPARACION

    // Convierte los objetos del modelo en textos para la vista.
    private fun publicar(lista: List<Pedido>) {
        actuales = lista
        val propios = lista.filter(::visible)
        val mostrados = propios.filtrar(filtro)
        _estado.value = PedidosUiState(
            pedidos = mostrados.map { pedido ->
                PedidoUi(
                    id = pedido.id,
                    cliente = pedido.cliente.nombre,
                    detalle = detalle(pedido),
                    estado = pedido.estado.etiqueta,
                    total = "Total: ${formatoPesos(pedido.total)}",
                    accion = when {
                        !esPersonal -> null
                        pedido.estado == EstadoPedido.EN_PREPARACION -> "Enviar a reparto"
                        pedido.estado == EstadoPedido.EN_CAMINO -> "Marcar entregado"
                        else -> null
                    },
                    cancelable = esPersonal && pedido.estado.puedeCancelarse,
                    destacado = pedido.id == destacado,
                    editable = puedeEditar(pedido),
                    eliminable = esPersonal && pedido.estado != EstadoPedido.EN_CAMINO,
                    repartidor = pedido.repartidor?.nombre
                )
            },
            total = propios.size,
            estado = filtro.estado,
            texto = filtro.texto,
            orden = filtro.orden,
            esPersonal = esPersonal,
            opciones = catalogo.map { OpcionProducto(it.nombre, "$it - ${formatoPesos(it.precio)}") },
            clientes = registrados.map { it.nombre }
        )
    }

    // Texto con tamano, extras, direccion, repartidor y preferencias de un pedido.
    private fun detalle(pedido: Pedido): String {
        val lineas = mutableListOf(
            "${pedido.id} - ${pedido.productos.size} producto(s) - ${pedido.fecha}",
            "Tama\u00F1o: ${pedido.tamano.etiqueta}" +
                if (pedido.extras.isEmpty()) "" else " - Extras: ${pedido.extras.joinToString()}",
            pedido.direccion
        )
        if (pedido.preferencias.isNotBlank()) lineas += "Preferencias: ${pedido.preferencias}"
        pedido.repartidor?.let { lineas += "Repartidor: ${it.nombre}" }
        return lineas.joinToString("\n")
    }
}
