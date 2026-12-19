package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.ClienteUi
import com.example.pizzeriaapp.ui.viewmodel.PedidoUi
import com.example.pizzeriaapp.ui.viewmodel.ProductoUi
import com.example.pizzeriaapp.ui.viewmodel.RegistroUi
import com.example.pizzeriaapp.ui.viewmodel.RepartidorUi

// Texto de titulo de una tarjeta de lista.
@Composable
private fun Titulo(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

// Linea de detalle de una tarjeta de lista.
@Composable
private fun Linea(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.bodyMedium)
}

// Dialogo de confirmacion antes de borrar algo.
@Composable
private fun ConfirmarEliminar(titulo: String, texto: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { Button(onClick = onConfirmar) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

// Tarjeta de un cliente, con sus botones de editar y eliminar (con confirmacion).
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilaCliente(
    cliente: ClienteUi,
    onEditar: (ClienteUi) -> Unit,
    onEliminar: (ClienteUi) -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmando by rememberSaveable { mutableStateOf(false) }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Titulo(cliente.nombre)
            Linea(cliente.correo)
            Linea(cliente.telefono)
            if (cliente.direccion.isNotBlank()) Linea(cliente.direccion)
            if (cliente.preferencias.isNotBlank()) Linea("Preferencias: ${cliente.preferencias}")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onEditar(cliente) }) { Text("Editar") }
                TextButton(onClick = { confirmando = true }) { Text("Eliminar") }
            }
        }
    }
    if (confirmando) {
        ConfirmarEliminar(
            titulo = "Eliminar cliente",
            texto = "\u00BFEliminar a ${cliente.nombre}? Esta acci\u00F3n no se puede deshacer.",
            onConfirmar = { confirmando = false; onEliminar(cliente) },
            onCancelar = { confirmando = false }
        )
    }
}

// Titulo: cliente. Descripcion: estado. Botones segun el rol: actualizar, editar, cancelar, eliminar y compartir.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilaPedido(
    pedido: PedidoUi,
    onAvanzar: (String) -> Unit,
    onCancelar: (String) -> Unit,
    onCompartir: (String) -> Unit,
    onEditar: (String) -> Unit,
    onEliminar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmando by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        border = if (pedido.destacado) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Titulo(pedido.cliente)
            Text(
                text = "Estado: ${pedido.estado}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Linea(pedido.detalle)
            Linea(pedido.total)
            // FlowRow pasa los botones a otra linea si la pantalla es angosta.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pedido.accion?.let { accion -> Button(onClick = { onAvanzar(pedido.id) }) { Text(accion) } }
                if (pedido.editable) OutlinedButton(onClick = { onEditar(pedido.id) }) { Text("Editar") }
                if (pedido.cancelable) OutlinedButton(onClick = { onCancelar(pedido.id) }) { Text("Cancelar") }
                if (pedido.eliminable) TextButton(onClick = { confirmando = true }) { Text("Eliminar") }
                TextButton(onClick = { onCompartir(pedido.id) }) { Text("Compartir") }
            }
        }
    }
    if (confirmando) {
        ConfirmarEliminar(
            titulo = "Eliminar pedido",
            texto = "\u00BFEliminar el pedido ${pedido.id}? Esta acci\u00F3n no se puede deshacer.",
            onConfirmar = { confirmando = false; onEliminar(pedido.id) },
            onCancelar = { confirmando = false }
        )
    }
}

// Tarjeta de un repartidor con su estado y los pedidos que lleva.
@Composable
fun FilaRepartidor(repartidor: RepartidorUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo(repartidor.nombre)
            Linea(repartidor.telefono)
            Text(
                text = repartidor.estado,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            repartidor.pedidos.forEach { Linea(it) }
        }
    }
}

// Tarjeta de un producto del catalogo.
@Composable
fun FilaProducto(producto: ProductoUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo(producto.nombre)
            Linea(producto.detalle)
            producto.promocion?.let { promocion ->
                Text(
                    text = promocion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Tarjeta de un registro del historial.
@Composable
fun FilaRegistro(registro: RegistroUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Titulo("${registro.pedidoId} - ${registro.cliente}")
            Text(text = registro.texto, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            Text(text = "${registro.hora} - por ${registro.usuario}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
