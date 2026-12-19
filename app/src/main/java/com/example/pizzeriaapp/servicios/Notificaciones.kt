package com.example.pizzeriaapp.servicios

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.actividades.PedidosActivity
import com.example.pizzeriaapp.utilidades.crearEnlacePedido

// Canales y creacion de notificaciones.
object Notificaciones {
    private const val CANAL_AVISOS = "avisos_pedidos"
    private const val CANAL_SEGUIMIENTO = "seguimiento"

    // Crea los dos canales de notificacion (avisos y seguimiento); es seguro llamarlo varias veces.
    fun crearCanales(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val gestor = context.getSystemService(NotificationManager::class.java)
        gestor.createNotificationChannel(
            NotificationChannel(CANAL_AVISOS, "Avisos de pedidos", NotificationManager.IMPORTANCE_HIGH)
        )
        gestor.createNotificationChannel(
            NotificationChannel(CANAL_SEGUIMIENTO, "Seguimiento en curso", NotificationManager.IMPORTANCE_LOW)
        )
    }

    // Notificacion fija mientras el servicio trabaja.
    fun seguimiento(context: Context): Notification =
        NotificationCompat.Builder(context, CANAL_SEGUIMIENTO)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle("Siguiendo pedidos en reparto")
            .setOngoing(true)
            .build()

    // Aviso visible. Si se toca y es de un pedido, abre su confirmacion.
    fun avisar(context: Context, numero: Int, titulo: String, texto: String, pedido: String? = null) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val aviso = NotificationCompat.Builder(context, CANAL_AVISOS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        if (pedido != null) {
            val abrir = Intent(Intent.ACTION_VIEW, Uri.parse(crearEnlacePedido(pedido)), context, PedidosActivity::class.java)
            aviso.setContentIntent(
                PendingIntent.getActivity(
                    context, numero, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        }
        context.getSystemService(NotificationManager::class.java).notify(numero, aviso.build())
    }
}
