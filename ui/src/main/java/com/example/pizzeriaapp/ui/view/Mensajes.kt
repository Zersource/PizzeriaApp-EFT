package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.Aviso

// Tarjeta destacada con el mensaje de resumen.
@Composable
fun TarjetaResumen(resumen: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Resumen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = resumen, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// Muestra un aviso: en el color de error si fallo y en el color principal si salio bien.
@Composable
fun TextoAviso(aviso: Aviso, modifier: Modifier = Modifier) {
    val color = if (aviso.esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Text(text = aviso.texto, color = color, style = MaterialTheme.typography.bodyMedium, modifier = modifier)
}
