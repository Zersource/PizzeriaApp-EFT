package com.example.pizzeriaapp.actividades

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaLogin
import com.example.pizzeriaapp.ui.viewmodel.AuthViewModel
import com.example.pizzeriaapp.ui.viewmodel.ModoAcceso
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Primera pantalla de la app: acceso del personal y de los clientes, y recuperacion de contrasena.
class LoginActivity : BaseActivity(Pantalla.LOGIN) {

    private val viewModel: AuthViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrar(viewModel) { ocupado ->
            val modo by viewModel.modo.observeAsState(ModoAcceso.ENTRAR)
            val pregunta by viewModel.pregunta.observeAsState("")
            PantallaLogin(
                modo = modo,
                pregunta = pregunta,
                habilitado = !ocupado,
                onIngresar = viewModel::iniciarSesion,
                onIrARecuperar = viewModel::irARecuperar,
                onBuscarPregunta = viewModel::buscarPregunta,
                onRestablecer = viewModel::restablecer,
                onVolver = viewModel::volverAEntrar
            )
        }
        viewModel.ingreso.observe(this) { rol ->
            if (rol != null) {
                viewModel.ingresoAtendido()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
        // Si la sesion ya estaba abierta (por ejemplo al volver a la app) se entra directo.
        if (viewModel.hayEmpleadoConSesion()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
