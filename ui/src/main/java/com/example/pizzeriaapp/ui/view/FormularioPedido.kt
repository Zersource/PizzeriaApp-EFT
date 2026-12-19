package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.model.EXTRAS_DISPONIBLES
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.ui.viewmodel.EdicionUi
import com.example.pizzeriaapp.ui.viewmodel.OpcionProducto
import com.example.pizzeriaapp.utilidades.LARGO_MINIMO_DIRECCION
import com.example.pizzeriaapp.utilidades.validarFormularioPedido

// Formulario de pedido con validacion en tiempo real: los errores aparecen mientras se escribe
// y el boton solo se habilita cuando todo esta correcto.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaNuevoPedido(
    opciones: List<OpcionProducto>,
    clientes: List<String>,
    habilitado: Boolean,
    onConfirmar: (String, String, String, List<String>, TamanoPizza, List<String>, String) -> Unit
) {
    var cliente by rememberSaveable { mutableStateOf("") }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var preferencias by rememberSaveable { mutableStateOf("") }
    var tamano by rememberSaveable { mutableStateOf(TamanoPizza.MEDIANA) }
    var extras by rememberSaveable { mutableStateOf(listOf<String>()) }
    var marcados by rememberSaveable { mutableStateOf(listOf<String>()) }
    val errores = validarFormularioPedido(cliente, clientes, cantidad, direccion, marcados.size)

    ListaPantalla {
        item {
            Card(modifier = anchoContenido.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Campo(
                        valor = cliente,
                        etiqueta = "Cliente registrado",
                        ayuda = "Registrados: ${clientes.joinToString()}",
                        error = errores.cliente.takeIf { cliente.isNotEmpty() },
                        onCambio = { cliente = it }
                    )
                    Campo(
                        valor = cantidad,
                        etiqueta = "Cantidad de cada producto",
                        ayuda = "De 1 a 100",
                        error = errores.cantidad,
                        teclado = KeyboardType.Number,
                        onCambio = { cantidad = it }
                    )
                    Campo(
                        valor = direccion,
                        etiqueta = "Direcci\u00F3n de entrega",
                        ayuda = "Calle y n\u00FAmero",
                        error = errores.direccion.takeIf { direccion.isNotEmpty() },
                        onCambio = { direccion = it }
                    )
                    SeccionPizza(tamano, { tamano = it }, extras, { extras = it }, preferencias) { preferencias = it }
                    Text("Productos", style = MaterialTheme.typography.titleSmall)
                    opciones.forEach { producto ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = producto.nombre in marcados,
                                onCheckedChange = { marcado ->
                                    marcados = if (marcado) marcados + producto.nombre else marcados - producto.nombre
                                }
                            )
                            Text(text = producto.etiqueta)
                        }
                    }
                    errores.productos?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { onConfirmar(cliente, cantidad, direccion, marcados, tamano, extras, preferencias) },
                        enabled = habilitado && errores.valido
                    ) {
                        Text("Confirmar pedido")
                    }
                }
            }
        }
    }
}

// Edicion de un pedido que todavia se prepara: direccion, tamano, ingredientes extra y preferencias.
// Los productos no se cambian (para eso se crea un pedido nuevo).
@Composable
fun PantallaEditarPedido(
    edicion: EdicionUi,
    habilitado: Boolean,
    onGuardar: (String, String, TamanoPizza, List<String>) -> Unit,
    onCancelar: () -> Unit
) {
    var direccion by rememberSaveable(edicion.id) { mutableStateOf(edicion.direccion) }
    var preferencias by rememberSaveable(edicion.id) { mutableStateOf(edicion.preferencias) }
    var tamano by rememberSaveable(edicion.id) { mutableStateOf(edicion.tamano) }
    var extras by rememberSaveable(edicion.id) { mutableStateOf(edicion.extras) }
    val errorDireccion = if (direccion.trim().length < LARGO_MINIMO_DIRECCION) {
        "La direcci\u00F3n debe tener al menos $LARGO_MINIMO_DIRECCION caracteres."
    } else null

    ListaPantalla {
        item {
            Card(modifier = anchoContenido.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Editar pedido ${edicion.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("${edicion.cliente} - ${edicion.resumen}")
                    Campo(
                        valor = direccion, etiqueta = "Direcci\u00F3n de entrega", ayuda = "Calle y n\u00FAmero",
                        error = errorDireccion, onCambio = { direccion = it }
                    )
                    SeccionPizza(tamano, { tamano = it }, extras, { extras = it }, preferencias) { preferencias = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onGuardar(direccion, preferencias, tamano, extras) },
                            enabled = habilitado && errorDireccion == null
                        ) { Text("Guardar cambios") }
                        OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

// Tamano, ingredientes extra y preferencias: comun al pedido nuevo y a la edicion.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionPizza(
    tamano: TamanoPizza,
    onTamano: (TamanoPizza) -> Unit,
    extras: List<String>,
    onExtras: (List<String>) -> Unit,
    preferencias: String,
    onPreferencias: (String) -> Unit
) {
    Text("Tama\u00F1o de las pizzas", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TamanoPizza.entries.forEach { opcion ->
            FilterChip(selected = tamano == opcion, onClick = { onTamano(opcion) }, label = { Text(opcion.etiqueta) })
        }
    }
    Text("Ingredientes extra (+\$700 c/u por pizza)", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EXTRAS_DISPONIBLES.forEach { extra ->
            FilterChip(
                selected = extra in extras,
                onClick = { onExtras(if (extra in extras) extras - extra else extras + extra) },
                label = { Text(extra) }
            )
        }
    }
    Campo(
        valor = preferencias, etiqueta = "Preferencias de entrega", ayuda = "Ej. sin cebolla, tocar el timbre",
        error = null, onCambio = onPreferencias
    )
}

// Campo de texto del formulario con ayuda y mensaje de error.
@Composable
private fun Campo(
    valor: String,
    etiqueta: String,
    ayuda: String,
    error: String?,
    onCambio: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { Text(error ?: ayuda) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}
