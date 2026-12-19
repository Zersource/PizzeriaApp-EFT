package com.example.pizzeriaapp.actividades

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.view.PantallaBase
import com.example.pizzeriaapp.ui.viewmodel.EstadoCarga
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.ViewModelConProgreso
import com.example.pizzeriaapp.ui.viewmodel.fabricaViewModels
import com.example.pizzeriaapp.ui.viewmodel.pantallasPara

// Parte comun de las actividades: sesion, menu segun el rol, navegacion con intents explicitos y permiso de notificaciones.
abstract class BaseActivity(private val pantalla: Pantalla) : ComponentActivity() {

    protected val contenedor get() = (application as PizzeriaApplication).contenedor

    protected val fabrica by lazy { fabricaViewModels(contenedor) }

    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Verdadero si esta pantalla no corresponde (sin sesion o sin permiso por rol) y ya se redirigio.
    // Las actividades no cargan datos cuando es verdadero.
    protected var redirigida = false
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (pantalla == Pantalla.LOGIN) return
        val rol = contenedor.sesion.cuenta?.rol
        if (rol == null) {
            redirigida = true
            irAlLogin()
        } else if (pantalla !in pantallasPara(rol)) {
            redirigida = true
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    // Muestra el contenido Compose dentro de la estructura comun (barra, menu, progreso y avisos); titulo reemplaza al de la pantalla.
    protected fun mostrar(viewModel: ViewModelConProgreso, titulo: String? = null, contenido: @Composable (ocupado: Boolean) -> Unit) {
        setContent {
            val carga by viewModel.carga.observeAsState(EstadoCarga())
            val aviso by viewModel.aviso.observeAsState()
            PizzeriaAppTheme {
                PantallaBase(
                    pantalla, carga, aviso, ::navegar,
                    menu = pantallasPara(contenedor.sesion.cuenta?.rol),
                    onCerrarSesion = if (pantalla == Pantalla.LOGIN) null else ::cerrarSesion,
                    titulo = titulo
                ) { contenido(carga.activa) }
            }
        }
    }

    // El inicio queda siempre abajo en la pila: atras vuelve a el.
    protected fun navegar(destino: Pantalla) {
        if (destino == pantalla) return
        val intent = Intent(this, actividadDe(destino))
        if (destino == Pantalla.INICIO) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        if (pantalla != Pantalla.INICIO) finish()
    }

    // Cierra la sesion y deja el acceso como unica pantalla: atras ya no vuelve a los datos.
    protected fun cerrarSesion() {
        contenedor.sesion.cerrar()
        irAlLogin()
    }

    // Deja el acceso (login) como unica pantalla de la pila.
    private fun irAlLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    // Desde Android 13 las notificaciones necesitan permiso del usuario.
    protected fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Devuelve la actividad que corresponde a cada opcion del menu.
    private fun actividadDe(destino: Pantalla): Class<out BaseActivity> = when (destino) {
        Pantalla.INICIO -> MainActivity::class.java
        Pantalla.PEDIDOS -> PedidosActivity::class.java
        Pantalla.NUEVO_PEDIDO -> NuevoPedidoActivity::class.java
        Pantalla.CLIENTES -> ClientesActivity::class.java
        Pantalla.REPARTIDORES -> RepartidoresActivity::class.java
        Pantalla.PRODUCTOS -> ProductosActivity::class.java
        Pantalla.HISTORIAL -> HistorialActivity::class.java
        Pantalla.LOGIN -> LoginActivity::class.java
    }
}
