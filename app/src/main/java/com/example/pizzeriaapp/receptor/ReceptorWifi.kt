package com.example.pizzeriaapp.receptor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.widget.Toast
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.servicios.Notificaciones
import com.example.pizzeriaapp.utilidades.debeSincronizar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Avisa cuando el dispositivo se conecta a Wi-Fi y simula la sincronizacion de pedidos.
// Se registra desde el codigo: desde Android 7 el sistema no entrega los cambios de red
// a los receptores declarados en el manifest.
class ReceptorWifi(private var habiaWifi: Boolean) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val hayWifi = hayWifi(context)
        Log.d("ReceptorWifi", "Cambio de red. Wi-Fi: $hayWifi")
        val sincronizar = debeSincronizar(habiaWifi, hayWifi)
        habiaWifi = hayWifi
        if (!sincronizar) return

        Toast.makeText(context, "Wi-Fi conectado: sincronizando pedidos", Toast.LENGTH_SHORT).show()
        val app = context.applicationContext as PizzeriaApplication
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                app.contenedor.prepararDatos()
                val total = app.contenedor.pedidos.obtenerActuales().size
                Notificaciones.avisar(app, ID_AVISO, "Wi-Fi conectado", "Pedidos sincronizados: $total")
            } finally {
                pendiente.finish()
            }
        }
    }

    companion object {
        private const val ID_AVISO = 2

        fun hayWifi(context: Context): Boolean {
            val gestor = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val red = gestor.activeNetwork ?: return false
            return gestor.getNetworkCapabilities(red)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }
}
