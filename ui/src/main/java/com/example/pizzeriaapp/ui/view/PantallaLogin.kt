package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.viewmodel.ModoAcceso

// Campo de contrasena: el texto va oculto y un boton permite verlo un momento.
@Composable
private fun CampoClave(valor: String, etiqueta: String, onCambio: (String) -> Unit) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "Ocultar" else "Ver") } },
        modifier = Modifier.fillMaxWidth()
    )
}

// Acceso del personal y de los clientes, con recuperacion de contrasena en dos pasos.
@Composable
fun PantallaLogin(
    modo: ModoAcceso,
    pregunta: String,
    habilitado: Boolean,
    onIngresar: (String, String) -> Unit,
    onIrARecuperar: () -> Unit,
    onBuscarPregunta: (String) -> Unit,
    onRestablecer: (String, String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var respuesta by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var repetida by rememberSaveable { mutableStateOf("") }
    // Al volver a la pantalla de acceso no quedan claves ni respuestas escritas antes.
    LaunchedEffect(modo) {
        if (modo == ModoAcceso.ENTRAR) {
            clave = ""; respuesta = ""; nueva = ""; repetida = ""
        }
    }

    ListaPantalla {
        item {
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logotipo de Mascar Pizza",
                modifier = Modifier.size(96.dp)
            )
        }
        item {
            Text(
                text = "Mascar Pizza",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        item {
            Text(
                text = when (modo) {
                    ModoAcceso.ENTRAR -> "Inicia sesi\u00F3n"
                    else -> "Recuperar contrase\u00F1a"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        item {
            Card(modifier = anchoContenido.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = usuario,
                        onValueChange = { usuario = it },
                        label = { Text("Usuario") },
                        singleLine = true,
                        enabled = modo != ModoAcceso.NUEVA_CLAVE,
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (modo) {
                        ModoAcceso.ENTRAR -> {
                            CampoClave(clave, "Contrase\u00F1a") { clave = it }
                            Button(onClick = { onIngresar(usuario, clave) }, enabled = habilitado) { Text("Entrar") }
                            TextButton(onClick = onIrARecuperar, enabled = habilitado) {
                                Text("\u00BFOlvidaste tu contrase\u00F1a?")
                            }
                        }
                        ModoAcceso.PREGUNTA -> {
                            Button(onClick = { onBuscarPregunta(usuario) }, enabled = habilitado) { Text("Continuar") }
                            TextButton(onClick = onVolver, enabled = habilitado) { Text("Volver") }
                        }
                        ModoAcceso.NUEVA_CLAVE -> {
                            Text(text = pregunta, style = MaterialTheme.typography.bodyLarge)
                            OutlinedTextField(
                                value = respuesta,
                                onValueChange = { respuesta = it },
                                label = { Text("Respuesta de seguridad") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            CampoClave(nueva, "Contrase\u00F1a nueva") { nueva = it }
                            CampoClave(repetida, "Repite la contrase\u00F1a") { repetida = it }
                            Text(
                                text = "M\u00EDnimo 6 caracteres, con letras y n\u00FAmeros.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = { onRestablecer(usuario, respuesta, nueva, repetida) },
                                enabled = habilitado
                            ) { Text("Cambiar contrase\u00F1a") }
                            TextButton(onClick = onVolver, enabled = habilitado) { Text("Cancelar") }
                        }
                    }
                }
            }
        }
    }
}
