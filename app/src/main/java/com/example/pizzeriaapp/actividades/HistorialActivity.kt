package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.ui.view.PantallaHistorial
import com.example.pizzeriaapp.ui.viewmodel.HistorialUiState
import com.example.pizzeriaapp.ui.viewmodel.HistorialViewModel
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Historial de actividad de los pedidos.
class HistorialActivity : BaseActivity(Pantalla.HISTORIAL) {

    private val viewModel: HistorialViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) { ocupado ->
            val estado by viewModel.estado.observeAsState(HistorialUiState())
            PantallaHistorial(
                estado = estado,
                puedeAnotar = contenedor.sesion.cuenta?.rol == Rol.PERSONAL,
                habilitado = !ocupado,
                onBuscar = viewModel::buscar,
                onAnotar = viewModel::agregarNota
            )
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.total == 0) viewModel.cargar()
    }
}
