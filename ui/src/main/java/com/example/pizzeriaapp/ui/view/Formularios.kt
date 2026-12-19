package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.ClienteUi

// Formulario de cliente, para crear uno nuevo o editar uno existente (editando != null).
// Los campos se vacian cuando cambia la clave (se registro o se guardo un cliente).
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaCliente(
    clave: Any,
    editando: ClienteUi?,
    habilitado: Boolean,
    onGuardar: (String, String, String, String, String) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by rememberSaveable(clave, editando) { mutableStateOf(editando?.nombre ?: "") }
    var correo by rememberSaveable(clave, editando) { mutableStateOf(editando?.correo ?: "") }
    var telefono by rememberSaveable(clave, editando) { mutableStateOf(editando?.telefono ?: "") }
    var direccion by rememberSaveable(clave, editando) { mutableStateOf(editando?.direccion ?: "") }
    var preferencias by rememberSaveable(clave, editando) { mutableStateOf(editando?.preferencias ?: "") }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (editando == null) "Nuevo cliente" else "Editar cliente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = correo, onValueChange = { correo = it }, label = { Text("Correo") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono, onValueChange = { telefono = it }, label = { Text("Tel\u00E9fono") },
                supportingText = { Text("12 d\u00EDgitos, ej. 56 322 123 4567") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = direccion, onValueChange = { direccion = it }, label = { Text("Direcci\u00F3n") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = preferencias, onValueChange = { preferencias = it }, label = { Text("Preferencias de entrega") },
                supportingText = { Text("Ej. sin cebolla, tocar el timbre") },
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onGuardar(nombre, correo, telefono, direccion, preferencias) },
                    enabled = habilitado
                ) { Text(if (editando == null) "Registrar cliente" else "Guardar cambios") }
                if (editando != null) {
                    OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
                }
            }
        }
    }
}
