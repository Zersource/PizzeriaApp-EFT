package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaClientes
import com.example.pizzeriaapp.ui.viewmodel.ClientesUiState
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel

// Gestion de clientes.
class ClientesActivity : BaseActivity(Pantalla.CLIENTES) {

    private val viewModel: RegistroViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) { ocupado ->
            val estado by viewModel.estado.observeAsState(ClientesUiState())
            PantallaClientes(
                estado = estado,
                habilitado = !ocupado,
                onRegistrar = viewModel::registrarCliente,
                onActualizar = viewModel::actualizarCliente,
                onEliminar = viewModel::eliminarCliente,
                onBuscar = viewModel::buscar,
                onOrdenar = viewModel::ordenar
            )
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.total == 0) viewModel.cargar()
    }
}
