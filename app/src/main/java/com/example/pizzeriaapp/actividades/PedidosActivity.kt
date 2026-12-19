package com.example.pizzeriaapp.actividades

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.servicios.SeguimientoPedidoService
import com.example.pizzeriaapp.ui.view.PantallaPedidos
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.PedidosUiState
import com.example.pizzeriaapp.ui.viewmodel.PedidosViewModel
import com.example.pizzeriaapp.utilidades.pedidoDesdeEnlace

// Listado de pedidos. Tambien se abre desde el enlace pizzeria://pedido/P-001.
class PedidosActivity : BaseActivity(Pantalla.PEDIDOS) {

    private val viewModel: PedidosViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirigida) return
        mostrar(viewModel) {
            val estado by viewModel.estado.observeAsState(PedidosUiState())
            PantallaPedidos(
                estado = estado,
                onNuevo = { navegar(Pantalla.NUEVO_PEDIDO) },
                onAvanzar = viewModel::avanzar,
                onCancelar = viewModel::cancelar,
                onCompartir = ::compartir,
                onEditar = ::editar,
                onEliminar = viewModel::eliminar,
                onBuscar = viewModel::buscar,
                onFiltrarEstado = viewModel::filtrarPorEstado,
                onOrdenar = viewModel::ordenar
            )
        }
        viewModel.porSeguir.observe(this) { id ->
            if (id != null) {
                viewModel.seguimientoIniciado()
                SeguimientoPedidoService.seguir(this, id)
            }
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.opciones.isNullOrEmpty()) viewModel.cargar()
        if (savedInstanceState == null) atenderEnlace(intent)
        pedirPermisoNotificaciones()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (!redirigida) atenderEnlace(intent)
    }

    // Atiende el enlace profundo pizzeria://pedido/<id> (por ejemplo, al tocar una notificacion).
    private fun atenderEnlace(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            viewModel.abrirEnlace(pedidoDesdeEnlace(intent.dataString))
        }
    }

    // La edicion usa el mismo formulario que el pedido nuevo, con el numero del pedido.
    private fun editar(id: String) {
        startActivity(Intent(this, NuevoPedidoActivity::class.java).putExtra(NuevoPedidoActivity.EXTRA_EDITAR, id))
    }

    // Intent implicito: el usuario elige la aplicacion (correo, mensajes, etc.).
    private fun compartir(id: String) {
        val texto = viewModel.textoParaCompartir(id) ?: return
        val envio = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, "Pedido $id")
            .putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, "Compartir pedido"))
    }
}
