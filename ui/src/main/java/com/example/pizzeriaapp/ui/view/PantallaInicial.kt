package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.viewmodel.InicioUi
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Pantalla principal: logotipo, saludo, promociones, resumen y botones segun el rol.
@Composable
fun PantallaInicial(inicio: InicioUi, resumen: String, onGenerar: () -> Unit, onNavegar: (Pantalla) -> Unit) {
    val personal = inicio.rol == Rol.PERSONAL
    ListaPantalla {
        item {
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logotipo de Mascar Pizza",
                modifier = Modifier.size(112.dp)
            )
        }
        item {
            Text(
                text = "Bienvenidos a Mascar Pizza",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        item {
            Text(
                text = inicio.saludo + if (personal) " (personal)" else " (cliente)",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        if (inicio.promociones.isNotEmpty()) {
            item { TarjetaPromociones(inicio.promociones, anchoContenido) }
        }
        item { TarjetaResumen(resumen, anchoContenido) }
        item {
            Button(onClick = { onNavegar(Pantalla.PEDIDOS) }, modifier = anchoContenido.fillMaxWidth()) {
                Text(if (personal) "Pedidos" else "Mis pedidos")
            }
        }
        if (personal) {
            item {
                Button(onClick = { onNavegar(Pantalla.CLIENTES) }, modifier = anchoContenido.fillMaxWidth()) {
                    Text("Clientes")
                }
            }
            item {
                Button(onClick = { onNavegar(Pantalla.REPARTIDORES) }, modifier = anchoContenido.fillMaxWidth()) {
                    Text("Repartidores")
                }
            }
            item {
                FilledTonalButton(onClick = { onNavegar(Pantalla.NUEVO_PEDIDO) }, modifier = anchoContenido.fillMaxWidth()) {
                    Text("Nuevo pedido")
                }
            }
        }
        item {
            FilledTonalButton(onClick = { onNavegar(Pantalla.HISTORIAL) }, modifier = anchoContenido.fillMaxWidth()) {
                Text("Historial")
            }
        }
        item { OutlinedButton(onClick = onGenerar) { Text("Generar resumen") } }
    }
}

// Promociones vigentes (se calculan con la fecha de hoy).
@Composable
fun TarjetaPromociones(promociones: List<String>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Promociones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            promociones.forEach { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}
