package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Ancho maximo del contenido: en telefonos ocupa todo y en pantallas anchas queda centrado.
val anchoContenido: Modifier = Modifier.widthIn(max = 600.dp)

// Lista desplazable comun a todas las pantallas.
@Composable
fun ListaPantalla(contenido: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = contenido
    )
}

// Texto de subtitulo dentro de una pantalla.
@Composable
fun Subtitulo(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.titleLarge, modifier = anchoContenido.fillMaxWidth())
}
