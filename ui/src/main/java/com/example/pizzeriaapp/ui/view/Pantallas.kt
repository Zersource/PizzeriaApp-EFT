package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.OrdenClientes
import com.example.pizzeriaapp.datos.model.OrdenPedidos
import com.example.pizzeriaapp.ui.viewmodel.CatalogoUiState
import com.example.pizzeriaapp.ui.viewmodel.ClienteUi
import com.example.pizzeriaapp.ui.viewmodel.ClientesUiState
import com.example.pizzeriaapp.ui.viewmodel.HistorialUiState
import com.example.pizzeriaapp.ui.viewmodel.PedidosUiState
import com.example.pizzeriaapp.ui.viewmodel.ProductoUi
import com.example.pizzeriaapp.ui.viewmodel.RepartidorUi

// Gestion de clientes: formulario (nuevo o edicion), busqueda, orden y listado dinamico.
@Composable
fun PantallaClientes(
    estado: ClientesUiState,
    habilitado: Boolean,
    onRegistrar: (String, String, String, String, String) -> Unit,
    onActualizar: (ClienteUi, String, String, String, String, String) -> Unit,
    onEliminar: (ClienteUi) -> Unit,
    onBuscar: (String) -> Unit,
    onOrdenar: (OrdenClientes) -> Unit
) {
    // El cliente que se esta editando; null significa formulario de cliente nuevo.
    var editando by remember { mutableStateOf<ClienteUi?>(null) }
    ListaPantalla {
        item {
            TarjetaCliente(
                clave = estado.total,
                editando = editando,
                habilitado = habilitado,
                onGuardar = { nombre, correo, telefono, direccion, preferencias ->
                    val actual = editando
                    if (actual == null) onRegistrar(nombre, correo, telefono, direccion, preferencias)
                    else {
                        onActualizar(actual, nombre, correo, telefono, direccion, preferencias)
                        editando = null
                    }
                },
                onCancelar = { editando = null },
                modifier = anchoContenido
            )
        }
        item {
            Column(modifier = anchoContenido.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CampoBusqueda(estado.texto, "Nombre, correo o tel\u00E9fono", onBuscar)
                SelectorOrden(OrdenClientes.entries, estado.orden, { it.etiqueta }, onOrdenar)
            }
        }
        item { Subtitulo("Clientes (${estado.clientes.size} de ${estado.total})") }
        if (estado.clientes.isEmpty()) item { TextoVacio("No hay clientes que coincidan.") }
        items(estado.clientes, key = { it.nombre + "|" + it.correo }) { cliente ->
            Fila { FilaCliente(cliente, { editando = it }, onEliminar, anchoContenido) }
        }
    }
}

// Texto que se muestra cuando una lista no tiene elementos.
@Composable
private fun TextoVacio(texto: String) {
    Text(text = texto, modifier = anchoContenido.fillMaxWidth().padding(8.dp))
}

// Anima cuando un elemento aparece, desaparece o cambia de lugar al filtrar u ordenar (Fade).
@Composable
private fun LazyItemScope.Fila(contenido: @Composable () -> Unit) {
    Column(modifier = Modifier.animateItem()) { contenido() }
}

// Gestion de productos: catalogo de la pizzeria, organizado por categorias.
@Composable
fun PantallaProductos(estado: CatalogoUiState, onCategoria: (String?) -> Unit) {
    ListaPantalla {
        item {
            Column(modifier = anchoContenido.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChipsFiltro(estado.categorias, estado.categoria, { it }, onCategoria)
            }
        }
        item { Subtitulo("Cat\u00E1logo (${estado.productos.size} de ${estado.total})") }
        items(estado.productos, key = { it.nombre }) { producto -> Fila { FilaProducto(producto, anchoContenido) } }
    }
}

// Listado de pedidos con filtros: busqueda, estado y orden.
@Composable
fun PantallaPedidos(
    estado: PedidosUiState,
    onNuevo: () -> Unit,
    onAvanzar: (String) -> Unit,
    onCancelar: (String) -> Unit,
    onCompartir: (String) -> Unit,
    onEditar: (String) -> Unit,
    onEliminar: (String) -> Unit,
    onBuscar: (String) -> Unit,
    onFiltrarEstado: (EstadoPedido?) -> Unit,
    onOrdenar: (OrdenPedidos) -> Unit
) {
    ListaPantalla {
        if (estado.esPersonal) item { Button(onClick = onNuevo) { Text("Nuevo pedido") } }
        item {
            Column(modifier = anchoContenido.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CampoBusqueda(estado.texto, "Cliente, n\u00FAmero de pedido o producto", onBuscar)
                ChipsFiltro(EstadoPedido.entries, estado.estado, { it.etiqueta }, onFiltrarEstado)
                SelectorOrden(OrdenPedidos.entries, estado.orden, { it.etiqueta }, onOrdenar)
            }
        }
        item { Subtitulo("Pedidos (${estado.pedidos.size} de ${estado.total})") }
        if (estado.pedidos.isEmpty()) item { TextoVacio("No hay pedidos que coincidan.") }
        items(estado.pedidos, key = { it.id }) { pedido ->
            Fila { FilaPedido(pedido, onAvanzar, onCancelar, onCompartir, onEditar, onEliminar, anchoContenido) }
        }
    }
}

// Seguimiento de repartidores.
@Composable
fun PantallaRepartidores(repartidores: List<RepartidorUi>) {
    ListaPantalla {
        item { Subtitulo("Seguimiento de repartidores") }
        items(repartidores, key = { it.nombre }) { repartidor -> FilaRepartidor(repartidor, anchoContenido) }
    }
}

// Historial de actividad: busqueda y, para el personal, notas sobre un pedido.
@Composable
fun PantallaHistorial(
    estado: HistorialUiState,
    puedeAnotar: Boolean,
    habilitado: Boolean,
    onBuscar: (String) -> Unit,
    onAnotar: (String, String) -> Unit
) {
    var pedido by rememberSaveable { mutableStateOf("") }
    var nota by rememberSaveable { mutableStateOf("") }
    ListaPantalla {
        if (puedeAnotar) {
            item {
                Card(modifier = anchoContenido.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Agregar nota a un pedido")
                        OutlinedTextField(
                            value = pedido, onValueChange = { pedido = it }, label = { Text("N\u00FAmero de pedido") },
                            supportingText = { Text("Ej. P-001") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nota, onValueChange = { nota = it }, label = { Text("Nota") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onAnotar(pedido, nota); nota = "" },
                            enabled = habilitado
                        ) { Text("Guardar nota") }
                    }
                }
            }
        }
        item { CampoBusqueda(estado.texto, "Pedido, cliente, usuario o texto", onBuscar, anchoContenido) }
        item { Subtitulo("Actividad (${estado.registros.size} de ${estado.total})") }
        if (estado.registros.isEmpty()) item { TextoVacio("Todav\u00EDa no hay actividad.") }
        items(estado.registros) { registro -> FilaRegistro(registro, anchoContenido) }
    }
}
