package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box

// Campo de busqueda: filtra mientras se escribe.
@Composable
fun CampoBusqueda(texto: String, ayuda: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = texto,
        onValueChange = onCambio,
        label = { Text("Buscar") },
        supportingText = { Text(ayuda) },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

// Fila de chips de filtro: "Todos" mas una opcion por cada valor.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipsFiltro(opciones: List<T>, elegido: T?, etiqueta: (T) -> String, onElegir: (T?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = elegido == null, onClick = { onElegir(null) }, label = { Text("Todos") })
        opciones.forEach { opcion ->
            FilterChip(selected = elegido == opcion, onClick = { onElegir(opcion) }, label = { Text(etiqueta(opcion)) })
        }
    }
}

// Boton que abre un menu para elegir como ordenar.
@Composable
fun <T> SelectorOrden(opciones: List<T>, actual: T, etiqueta: (T) -> String, onElegir: (T) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { abierto = true }) { Text("Orden: ${etiqueta(actual)}") }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(text = { Text(etiqueta(opcion)) }, onClick = { abierto = false; onElegir(opcion) })
            }
        }
    }
}
