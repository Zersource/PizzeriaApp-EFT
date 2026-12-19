package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.OrdenClientes
import com.example.pizzeriaapp.datos.model.crearCliente
import com.example.pizzeriaapp.datos.model.filtrarClientes
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.utilidades.Resultado

// Gestion de clientes: registrar, editar, eliminar, buscar y ordenar.
class RegistroViewModel(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    private val prepararDatos: suspend () -> Unit
) : ViewModelConProgreso() {

    private val _estado = MutableLiveData(ClientesUiState())
    val estado: LiveData<ClientesUiState> = _estado

    private var todos: List<Cliente> = emptyList()

    // Carga los clientes con indicador de progreso.
    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.CLIENTES.mensajeCarga, pantallaCompleta = true) {
            prepararDatos()
            todos = clientes.obtenerTodos()
            publicar()
        }
    }

    // Valida los datos y agrega un cliente nuevo; avisa si ya existe uno con el mismo nombre y correo.
    fun registrarCliente(nombre: String, correo: String, telefono: String, direccion: String, preferencias: String) {
        if (cargando) return
        when (val resultado = crearCliente(nombre, correo, telefono, direccion.trim(), preferencias.trim())) {
            is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            is Resultado.Exito -> {
                ocultarAviso()
                ejecutarConProgreso("Registrando cliente...", pantallaCompleta = false) {
                    val registrado = clientes.registrar(resultado.valor)
                    refrescar()
                    if (registrado) {
                        mostrarAviso("Cliente registrado: ${resultado.valor.nombre}", false)
                    } else {
                        mostrarAviso("Ese cliente ya est\u00E1 registrado (mismo nombre y correo).", true)
                    }
                }
            }
        }
    }

    // Cambia los datos de un cliente; sus pedidos pasan a mostrar los datos nuevos.
    fun actualizarCliente(
        original: ClienteUi, nombre: String, correo: String, telefono: String, direccion: String, preferencias: String
    ) {
        if (cargando) return
        val anterior = buscar(original) ?: run {
            mostrarAviso("El cliente ya no existe.", true)
            return
        }
        when (val resultado = crearCliente(nombre, correo, telefono, direccion.trim(), preferencias.trim())) {
            is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            is Resultado.Exito -> {
                ocultarAviso()
                ejecutarConProgreso("Guardando cambios...", pantallaCompleta = false) {
                    if (clientes.actualizar(anterior, resultado.valor)) {
                        pedidos.reemplazarCliente(anterior, resultado.valor)
                        refrescar()
                        mostrarAviso("Cliente actualizado: ${resultado.valor.nombre}", false)
                    } else {
                        mostrarAviso("Ya existe otro cliente con ese nombre y correo.", true)
                    }
                }
            }
        }
    }

    // Un cliente con pedidos no se elimina, para no dejar pedidos huerfanos.
    fun eliminarCliente(cliente: ClienteUi) {
        if (cargando) return
        val objetivo = buscar(cliente) ?: run {
            mostrarAviso("El cliente ya no existe.", true)
            return
        }
        ejecutarConProgreso("Eliminando cliente...", pantallaCompleta = false) {
            if (pedidos.obtenerActuales().any { it.cliente == objetivo }) {
                mostrarAviso("${objetivo.nombre} tiene pedidos y no se puede eliminar.", true)
            } else if (clientes.eliminar(objetivo)) {
                refrescar()
                mostrarAviso("Cliente eliminado: ${objetivo.nombre}", false)
            } else {
                mostrarAviso("El cliente ya no existe.", true)
            }
        }
    }

    // Filtra los clientes por texto, conservando el orden actual.
    fun buscar(texto: String) = cambiarFiltro(texto, _estado.value?.orden ?: OrdenClientes.NOMBRE_AZ)

    // Cambia el orden, conservando el texto de busqueda.
    fun ordenar(orden: OrdenClientes) = cambiarFiltro(_estado.value?.texto ?: "", orden)

    // Aplica el texto y el orden a la lista de clientes.
    private fun cambiarFiltro(texto: String, orden: OrdenClientes) {
        _estado.value = ClientesUiState(emptyList(), todos.size, texto, orden)
        publicar()
    }

    // Busca en la lista completa el cliente que corresponde a la tarjeta mostrada.
    private fun buscar(ui: ClienteUi): Cliente? = todos.find { it.nombre == ui.nombre && it.correo == ui.correo }

    // Vuelve a leer los clientes del repositorio y actualiza la pantalla.
    private suspend fun refrescar() {
        todos = clientes.obtenerActuales()
        publicar()
    }

    // Publica a la vista la lista filtrada y ordenada.
    private fun publicar() {
        val actual = _estado.value ?: ClientesUiState()
        _estado.value = actual.copy(
            clientes = todos.filtrarClientes(actual.texto, actual.orden)
                .map { ClienteUi(it.nombre, it.correo, it.telefono, it.direccion, it.preferencias) },
            total = todos.size
        )
    }
}
