package com.example.pizzeriaapp.utilidades

import java.util.Calendar

// Fecha simple y comparable. Reemplaza a LocalDate (que exige API 26).
// Al ser Comparable permite usar rangos: desde..hasta.
data class Fecha(val anio: Int, val mes: Int, val dia: Int) : Comparable<Fecha> {

    init {
        require(mes in 1..12) { "Mes invalido: $mes" }
        require(dia in 1..31) { "Dia invalido: $dia" }
    }

    override fun compareTo(other: Fecha): Int =
        compareValuesBy(this, other, Fecha::anio, Fecha::mes, Fecha::dia)

    override fun toString(): String =
        "%04d-%02d-%02d".format(anio, mes, dia)

    companion object {
        // Fecha actual del dispositivo (Calendar funciona desde API 1).
        fun hoy(): Fecha {
            val c = Calendar.getInstance()
            return Fecha(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        }
    }
}
