package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.OrdenClientes
import com.example.pizzeriaapp.datos.model.OrdenPedidos
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.TamanoPizza

// Estados que los ViewModel publican y las vistas dibujan. Son datos simples, sin nada de Compose.

// Pantallas de la app. Cada una define su titulo, su opcion de menu y el mensaje que se muestra al cargarla.
enum class Pantalla(val titulo: String, val opcionMenu: String, val mensajeCarga: String) {
    INICIO("Mascar Pizza", "Inicio", "Generando resumen..."),
    PEDIDOS("Pedidos", "Gesti\u00F3n de pedidos", "Cargando pedidos..."),
    NUEVO_PEDIDO("Nuevo pedido", "Nuevo pedido", "Cargando formulario..."),
    CLIENTES("Clientes", "Gesti\u00F3n de clientes", "Cargando clientes..."),
    REPARTIDORES("Repartidores", "Seguimiento de repartidores", "Cargando repartidores..."),
    PRODUCTOS("Productos", "Gesti\u00F3n de productos", "Cargando productos..."),
    HISTORIAL("Historial", "Historial de actividad", "Cargando historial..."),
    LOGIN("Iniciar sesi\u00F3n", "Iniciar sesi\u00F3n", "Verificando...")
}

// Pantallas del menu segun el rol: el personal ve todo; el cliente solo consulta lo suyo y el catalogo.
// LOGIN no es parte del menu. Sin sesion no hay opciones.
fun pantallasPara(rol: Rol?): List<Pantalla> = when (rol) {
    Rol.PERSONAL -> listOf(
        Pantalla.INICIO, Pantalla.PEDIDOS, Pantalla.NUEVO_PEDIDO, Pantalla.CLIENTES,
        Pantalla.REPARTIDORES, Pantalla.PRODUCTOS, Pantalla.HISTORIAL
    )
    Rol.CLIENTE -> listOf(Pantalla.INICIO, Pantalla.PEDIDOS, Pantalla.PRODUCTOS, Pantalla.HISTORIAL)
    null -> emptyList()
}

// Estado de la notificacion de progreso.
// pantallaCompleta = true usa el indicador circular; false usa la barra lineal y deja visible el formulario.
data class EstadoCarga(
    val activa: Boolean = false,
    val mensaje: String = "",
    val pantallaCompleta: Boolean = false
)

// Mensaje corto para mostrar en pantalla (exito o error).
// Para ocultarlo se cambia visible a false: el texto se conserva mientras dura el Fade Out.
data class Aviso(val texto: String, val esError: Boolean, val visible: Boolean = true)

// Textos listos para mostrar: las vistas no necesitan conocer las clases del modelo.
data class ClienteUi(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val direccion: String = "",
    val preferencias: String = ""
)

// Lista de clientes ya filtrada, con cuantos hay en total (para "mostrando X de Y").
data class ClientesUiState(
    val clientes: List<ClienteUi> = emptyList(),
    val total: Int = 0,
    val texto: String = "",
    val orden: OrdenClientes = OrdenClientes.NOMBRE_AZ
)

// Datos de un pedido listos para precargar el formulario de edicion.
data class EdicionUi(
    val id: String,
    val cliente: String,
    val resumen: String,
    val direccion: String,
    val preferencias: String,
    val tamano: TamanoPizza,
    val extras: List<String>
)

// Una linea del historial para mostrar.
data class RegistroUi(val pedidoId: String, val cliente: String, val usuario: String, val texto: String, val hora: String)

// Estado de la pantalla de historial: registros mostrados, total y texto de busqueda.
data class HistorialUiState(val registros: List<RegistroUi> = emptyList(), val total: Int = 0, val texto: String = "")

// Textos de la pantalla de inicio. rol permite mostrar los botones que corresponden.
data class InicioUi(
    val saludo: String = "",
    val rol: Rol? = null,
    val promociones: List<String> = emptyList()
)

// Pasos de la pantalla de acceso: entrar, pedir la pregunta de seguridad, o poner la clave nueva.
enum class ModoAcceso { ENTRAR, PREGUNTA, NUEVA_CLAVE }

// Opcion de producto para elegir en el formulario de pedido.
data class OpcionProducto(val nombre: String, val etiqueta: String)

// Producto listo para mostrar: nombre, detalle, promocion y categoria.
data class ProductoUi(val nombre: String, val detalle: String, val promocion: String?, val categoria: String = "")

// Catalogo con filtro por categoria (categoria null = todas).
data class CatalogoUiState(
    val productos: List<ProductoUi> = emptyList(),
    val categorias: List<String> = emptyList(),
    val categoria: String? = null,
    val total: Int = 0
)

// accion es el texto del boton que avanza el pedido; null si ya no puede avanzar.
data class PedidoUi(
    val id: String,
    val cliente: String,
    val detalle: String,
    val estado: String,
    val total: String,
    val accion: String?,
    val cancelable: Boolean,
    val destacado: Boolean = false,
    val editable: Boolean = false,
    val eliminable: Boolean = false,
    val repartidor: String? = null
)

// Estado de la pantalla de pedidos: lista visible, total, filtro de estado, texto y orden.
data class PedidosUiState(
    val pedidos: List<PedidoUi> = emptyList(),
    val total: Int = 0,
    val estado: EstadoPedido? = null,
    val texto: String = "",
    val orden: OrdenPedidos = OrdenPedidos.RECIENTES,
    val esPersonal: Boolean = false,
    val opciones: List<OpcionProducto> = emptyList(),
    val clientes: List<String> = emptyList()
)

// Repartidor listo para mostrar, con su estado y los pedidos que lleva.
data class RepartidorUi(val nombre: String, val telefono: String, val estado: String, val pedidos: List<String>)
