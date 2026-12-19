package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaProductos
import com.example.pizzeriaapp.ui.viewmodel.CatalogoUiState
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Catalogo de productos.
class ProductosActivity : BaseActivity(Pantalla.PRODUCTOS) {

    private val viewModel: ConsultaViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) {
            val estado by viewModel.estado.observeAsState(CatalogoUiState())
            PantallaProductos(estado, viewModel::filtrarPorCategoria)
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.total == 0) viewModel.cargar()
    }
}
