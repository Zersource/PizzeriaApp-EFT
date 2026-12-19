package com.example.pizzeriaapp.servicios

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.avisoDemora
import com.example.pizzeriaapp.datos.model.avisoParaCliente
import com.example.pizzeriaapp.datos.model.avisoProximo
import com.example.pizzeriaapp.datos.model.avisoRecibido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Servicio en primer plano: avisa al cliente cuando el pedido sale y cuando llega,
// aunque la aplicacion este en segundo plano. La entrega se simula con una espera.
class SeguimientoPedidoService : Service() {

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val tareas = mutableMapOf<String, Job>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val fija = Notificaciones.seguimiento(this)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID_SEGUIMIENTO, fija, ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE)
        } else {
            startForeground(ID_SEGUIMIENTO, fija)
        }

        val id = intent?.getStringExtra(EXTRA_PEDIDO)
        if (id == null) {
            terminarSiNoHayTareas()
            return START_NOT_STICKY
        }
        // Un cambio nuevo del mismo pedido reemplaza la tarea anterior.
        tareas.remove(id)?.cancel()
        tareas[id] = alcance.launch {
            try {
                seguirPedido(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Un fallo siguiendo un pedido no debe cerrar la app ni dejar el servicio en primer plano.
            }
            tareas.remove(id)
            terminarSiNoHayTareas()
        }
        return START_NOT_STICKY
    }

    // Notificaciones automaticas segun el estado del pedido (la entrega se simula con esperas):
    // - en preparacion: aviso de recibido y, si se demora, un recordatorio al personal;
    // - en camino: aviso de salida, alerta de "proximo a ser entregado" y aviso de entrega.
    private suspend fun seguirPedido(id: String) {
        val pedidos = (application as PizzeriaApplication).contenedor.pedidos
        var pedido = pedidos.buscar(id) ?: return
        when (pedido.estado) {
            EstadoPedido.EN_PREPARACION -> {
                aviso(pedido, "Pedido recibido", avisoRecibido(pedido), 0)
                delay(DEMORA_PREPARACION_MS)
                pedido = pedidos.buscar(id) ?: return
                if (pedido.estado == EstadoPedido.EN_PREPARACION) {
                    aviso(pedido, "Recordatorio: pedido demorado", avisoDemora(pedido), 1)
                }
            }
            EstadoPedido.EN_CAMINO -> {
                avisar(pedido)
                delay(DURACION_REPARTO_MS / 2)
                // Durante la espera pudo cancelarse o marcarse como entregado.
                pedido = pedidos.buscar(id) ?: return
                if (pedido.estado != EstadoPedido.EN_CAMINO) return
                aviso(pedido, "Tu pedido est\u00E1 por llegar", avisoProximo(pedido), 2)
                delay(DURACION_REPARTO_MS / 2)
                pedido = pedidos.buscar(id) ?: return
                if (pedido.estado == EstadoPedido.EN_CAMINO) avisar(pedidos.avanzar(id, automatico = true))
            }
            else -> avisar(pedido)
        }
    }

    // Avisa al cliente el estado actual del pedido (cada estado usa su propio numero de notificacion).
    private fun avisar(pedido: Pedido) {
        val texto = avisoParaCliente(pedido) ?: return
        aviso(pedido, "Pedido ${pedido.estado.etiqueta.lowercase()}", texto, 10 + pedido.estado.ordinal)
    }

    // Cada tipo de aviso (recibido, demora, por llegar y cada estado) tiene su propio numero: asi ninguno reemplaza al anterior.
    private fun aviso(pedido: Pedido, titulo: String, texto: String, tipo: Int) {
        Notificaciones.avisar(this, pedido.id.hashCode() * 100 + tipo, titulo, texto, pedido.id)
    }

    // Cierra el servicio cuando ya no queda ningun pedido en seguimiento.
    private fun terminarSiNoHayTareas() {
        if (tareas.isEmpty()) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    // Android limita la duracion de un servicio corto: al cumplirse hay que detenerlo.
    override fun onTimeout(startId: Int) {
        stopSelf()
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PEDIDO = "pedido"
        private const val ID_SEGUIMIENTO = 1
        const val DURACION_REPARTO_MS = 20_000L

        // Tiempo maximo en preparacion antes del recordatorio (corto para poder verlo en la demostracion).
        const val DEMORA_PREPARACION_MS = 45_000L

        fun seguir(context: Context, id: String) {
            val intent = Intent(context, SeguimientoPedidoService::class.java).putExtra(EXTRA_PEDIDO, id)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
