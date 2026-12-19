package com.example.pizzeriaapp.datos.model

// Usuario que tiene la sesion abierta. Es unica para toda la app y vive mientras el proceso este vivo.
class Sesion {
    @Volatile
    var cuenta: Cuenta? = null
        private set

    // Para no repetir el aviso de promociones en la misma sesion.
    @Volatile
    var promocionAvisada: Boolean = false

    val usuario: String? get() = cuenta?.usuario
    val esPersonal: Boolean get() = cuenta?.rol == Rol.PERSONAL

    // Abre la sesion con la cuenta que acaba de ingresar.
    fun abrir(nueva: Cuenta) {
        cuenta = nueva
        promocionAvisada = false
    }

    // Cierra la sesion y olvida la cuenta.
    fun cerrar() {
        cuenta = null
        promocionAvisada = false
    }
}
