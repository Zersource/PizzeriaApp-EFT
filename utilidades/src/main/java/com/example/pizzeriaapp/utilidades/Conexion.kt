package com.example.pizzeriaapp.utilidades

// Se sincroniza solo al pasar de "sin Wi-Fi" a "con Wi-Fi", no en cada aviso del sistema.
fun debeSincronizar(habiaWifi: Boolean, hayWifi: Boolean): Boolean = !habiaWifi && hayWifi
