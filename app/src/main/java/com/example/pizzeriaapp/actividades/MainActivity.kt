package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.servicios.Notificaciones
import com.example.pizzeriaapp.ui.view.PantallaInicial
import com.example.pizzeriaapp.ui.viewmodel.InicioUi
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Pantalla principal.
class MainActivity : BaseActivity(Pantalla.INICIO) {

    private val viewModel: MainViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) {
            val resumen by viewModel.resumen.observeAsState("")
            val inicio by viewModel.inicio.observeAsState(InicioUi())
            PantallaInicial(inicio, resumen, viewModel::generarResumen, ::navegar)
        }
        // Notificacion de promociones para el cliente que acaba de entrar.
        viewModel.promocionParaAvisar.observe(this) { texto ->
            if (texto != null) {
                viewModel.promocionAtendida()
                Notificaciones.avisar(this, NOTIFICACION_PROMOCION, "Promociones vigentes", texto)
            }
        }
        pedirPermisoNotificaciones()
    }

    // Al volver desde otra actividad el resumen se recalcula.
    override fun onRestart() {
        super.onRestart()
        if (!redirigida) viewModel.generarResumen()
    }

    private companion object {
        const val NOTIFICACION_PROMOCION = 9001
    }
}
