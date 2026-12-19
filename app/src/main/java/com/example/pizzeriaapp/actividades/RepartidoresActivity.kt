package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaRepartidores
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.RepartidoresViewModel

// Seguimiento de repartidores.
class RepartidoresActivity : BaseActivity(Pantalla.REPARTIDORES) {

    private val viewModel: RepartidoresViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) {
            val lista by viewModel.lista.observeAsState(emptyList())
            PantallaRepartidores(lista)
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.lista.value.isNullOrEmpty()) viewModel.cargar()
    }
}
