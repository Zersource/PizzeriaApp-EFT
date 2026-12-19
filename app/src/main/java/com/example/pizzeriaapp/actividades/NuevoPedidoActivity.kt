package com.example.pizzeriaapp.actividades

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.servicios.SeguimientoPedidoService
import com.example.pizzeriaapp.ui.view.PantallaEditarPedido
import com.example.pizzeriaapp.ui.view.PantallaNuevoPedido
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.PedidosUiState
import com.example.pizzeriaapp.ui.viewmodel.PedidosViewModel

// Formulario de un pedido nuevo o, si llega el numero de un pedido, de edicion de ese pedido.
class NuevoPedidoActivity : BaseActivity(Pantalla.NUEVO_PEDIDO) {

    private val viewModel: PedidosViewModel by viewModels { fabrica }
    private val idEdicion: String? by lazy { intent.getStringExtra(EXTRA_EDITAR) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel, if (idEdicion != null) "Editar pedido" else null) { ocupado ->
            val estado by viewModel.estado.observeAsState(PedidosUiState())
            val id = idEdicion
            // Leer estado.total hace que esta pantalla se redibuje cuando terminan de cargarse los pedidos.
            val edicion = id?.let { viewModel.edicion(it) }.takeIf { estado.total >= 0 }
            if (id != null && edicion != null) {
                PantallaEditarPedido(
                    edicion = edicion,
                    habilitado = !ocupado,
                    onGuardar = { direccion, preferencias, tamano, extras ->
                        viewModel.editarPedido(id, direccion, preferencias, tamano, extras)
                    },
                    onCancelar = { volverALista() }
                )
            } else if (id == null) {
                PantallaNuevoPedido(estado.opciones, estado.clientes, !ocupado, viewModel::crearPedido)
            }
        }
        viewModel.creado.observe(this) { id ->
            if (id != null) {
                viewModel.creacionAtendida()
                // Arranca el seguimiento: aviso de recibido y recordatorio si se demora.
                if (idEdicion == null) SeguimientoPedidoService.seguir(this, id)
                volverALista()
            }
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.opciones.isNullOrEmpty()) viewModel.cargar(Pantalla.NUEVO_PEDIDO.mensajeCarga)
        pedirPermisoNotificaciones()
    }

    // Vuelve a la lista de pedidos y cierra esta pantalla.
    private fun volverALista() {
        startActivity(Intent(this, PedidosActivity::class.java))
        finish()
    }

    companion object {
        const val EXTRA_EDITAR = "editar_pedido"
    }
}
