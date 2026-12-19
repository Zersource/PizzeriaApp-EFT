package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.FiltroPedidos
import com.example.pizzeriaapp.datos.model.OrdenClientes
import com.example.pizzeriaapp.datos.model.OrdenPedidos
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.datos.model.filtrar
import com.example.pizzeriaapp.datos.model.filtrarClientes
import com.example.pizzeriaapp.datos.model.filtrarHistorial
import com.example.pizzeriaapp.datos.model.promocionesVigentes
import com.example.pizzeriaapp.datos.repository.AlmacenMemoria
import com.example.pizzeriaapp.datos.repository.ContenedorDatos
import com.example.pizzeriaapp.datos.repository.ServicioAuth
import com.example.pizzeriaapp.utilidades.Fecha
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.Seguridad
import com.example.pizzeriaapp.utilidades.codificarLinea
import com.example.pizzeriaapp.utilidades.intentar
import com.example.pizzeriaapp.utilidades.decodificarLinea
import com.example.pizzeriaapp.utilidades.validarClave
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// Pruebas de la capa de datos de la EFT: seguridad, autenticacion, CRUD, historial, filtros y persistencia.
class DatosEftTest {

    private var ahora = 1_000_000L
    private val almacen = AlmacenMemoria()

    private fun contenedor(a: AlmacenMemoria = almacen) =
        ContenedorDatos(a, { ahora }, Dispatchers.Unconfined)

    private fun <T> correr(bloque: suspend () -> T): T = runBlocking { bloque() }

    // ---------- seguridad ----------

    @Test
    fun claveSeGuardaConSalYHash() {
        val sal = Seguridad.nuevaSal()
        val h = Seguridad.hash("Pizza2026", sal)
        assertTrue(Seguridad.coincide("Pizza2026", sal, h))
        assertFalse(Seguridad.coincide("pizza2026", sal, h))
        assertNotEquals(h, Seguridad.hash("Pizza2026", Seguridad.nuevaSal()))
        assertFalse(h.contains("Pizza2026"))
    }

    @Test
    fun politicaDeClaves() {
        assertNotNull(validarClave("abc12"))
        assertNotNull(validarClave("sololetras"))
        assertNotNull(validarClave("12345678"))
        assertNull(validarClave("Pizza2026"))
    }

    @Test
    fun lineasConCaracteresEspecialesSeRecuperan() {
        val campos = listOf("a\tb", "linea1\nlinea2", "barra\\", "")
        assertEquals(campos, decodificarLinea(codificarLinea(campos)))
    }

    // ---------- autenticacion ----------

    @Test
    fun inicioDeSesionCorrectoDevuelveElRol() = correr {
        val d = contenedor(); d.prepararDatos()
        val r = d.auth.iniciarSesion(" Admin ", "Pizza2026")
        assertEquals(Rol.PERSONAL, (r as Resultado.Exito).valor.rol)
        assertEquals(Rol.CLIENTE, (d.auth.iniciarSesion("ana", "Ana2026") as Resultado.Exito).valor.rol)
    }

    @Test
    fun errorDeLoginNoRevelaSiElUsuarioExiste() = correr {
        val d = contenedor(); d.prepararDatos()
        val malaClave = (d.auth.iniciarSesion("admin", "otra123") as Resultado.Error).mensaje
        val malUsuario = (d.auth.iniciarSesion("nadie", "otra123") as Resultado.Error).mensaje
        assertEquals(malaClave, malUsuario)
    }

    @Test
    fun tresFallosBloqueanYLuegoSeLibera() = correr {
        val d = contenedor(); d.prepararDatos()
        repeat(2) { assertTrue(d.auth.iniciarSesion("admin", "mala123") is Resultado.Error) }
        val tercero = (d.auth.iniciarSesion("admin", "mala123") as Resultado.Error).mensaje
        assertTrue(tercero.contains("Demasiados intentos"))
        // Con el bloqueo activo ni la clave correcta entra
        assertTrue(d.auth.iniciarSesion("admin", "Pizza2026") is Resultado.Error)
        ahora += ServicioAuth.BLOQUEO_MS + 1
        assertTrue(d.auth.iniciarSesion("admin", "Pizza2026") is Resultado.Exito)
    }

    @Test
    fun recuperarContrasenaConPreguntaDeSeguridad() = correr {
        val d = contenedor(); d.prepararDatos()
        assertEquals("\u00BFCu\u00E1l es tu pizza favorita?", (d.auth.preguntaDe("admin") as Resultado.Exito).valor)
        // respuesta mala y clave debil se rechazan; la vieja clave sigue valiendo
        assertTrue(d.auth.restablecer("admin", "pepperoni", "Nueva2026") is Resultado.Error)
        assertTrue(d.auth.restablecer("admin", " MARGARITA ", "123") is Resultado.Error)
        assertTrue(d.auth.iniciarSesion("admin", "Pizza2026") is Resultado.Exito)
        // correcto: cambia la clave
        assertTrue(d.auth.restablecer("admin", " MARGARITA ", "Nueva2026") is Resultado.Exito)
        assertTrue(d.auth.iniciarSesion("admin", "Pizza2026") is Resultado.Error)
        assertTrue(d.auth.iniciarSesion("admin", "Nueva2026") is Resultado.Exito)
    }

    @Test
    fun recuperacionNoRevelaSiElUsuarioExiste() = correr {
        val d = contenedor(); d.prepararDatos()
        // un usuario inexistente ve la misma pregunta y recibe el mismo error que una respuesta incorrecta
        val inexistente = d.auth.preguntaDe("nadie")
        assertEquals(ServicioAuth.PREGUNTA_COMUN, (inexistente as Resultado.Exito).valor)
        val sinCuenta = d.auth.restablecer("nadie", "margarita", "Nueva2026") as Resultado.Error
        val respuestaMala = d.auth.restablecer("admin", "pepperoni", "Nueva2026") as Resultado.Error
        assertEquals(ServicioAuth.ERROR_RECUPERACION, sinCuenta.mensaje)
        assertEquals(sinCuenta.mensaje, respuestaMala.mensaje)
    }

    @Test
    fun intentarNoDejaEscaparOtrasExcepciones() {
        val error = intentar<Int> { throw IllegalStateException("interno") }
        assertTrue(error is Resultado.Error)
        assertFalse((error as Resultado.Error).mensaje.contains("interno"))
        val conMensaje = intentar<Int> { require(false) { "mensaje claro" }; 1 } as Resultado.Error
        assertEquals("mensaje claro", conMensaje.mensaje)
    }

    // ---------- clientes (CRUD) ----------

    private fun cliente(n: String, c: String) = Cliente(n, c, "+56 (322) 123-4567", "Calle 1", "")

    @Test
    fun clienteSeActualizaYSeElimina() = correr {
        val d = contenedor(); d.prepararDatos()
        val ana = d.clientes.obtenerActuales().first { it.nombre == "Ana Perez" }
        val editada = Cliente("Ana P. Perez", ana.correo, ana.telefono, "Nueva 99", "Sin queso")
        assertTrue(d.clientes.actualizar(ana, editada))
        assertEquals("Nueva 99", d.clientes.obtenerActuales().first { it.correo == ana.correo }.direccion)
        // no se puede dejar igual a otro cliente
        val carlos = d.clientes.obtenerActuales().first { it.nombre == "Carlos Mora" }
        assertFalse(d.clientes.actualizar(carlos, Cliente("Ana P. Perez", ana.correo, "x", "", "")))
        assertTrue(d.clientes.eliminar(carlos))
        assertFalse(d.clientes.eliminar(carlos))
    }

    @Test
    fun editarClienteActualizaSusPedidos() = correr {
        val d = contenedor(); d.prepararDatos()
        val ana = d.clientes.obtenerActuales().first { it.nombre == "Ana Perez" }
        val nueva = Cliente("Ana P\u00E9rez", ana.correo, ana.telefono, ana.direccion, ana.preferencias)
        d.clientes.actualizar(ana, nueva)
        d.pedidos.reemplazarCliente(ana, nueva)
        val propios = d.pedidos.obtenerActuales().filter { it.cliente.correo == ana.correo }
        assertEquals(1, propios.size)
        assertEquals("Ana P\u00E9rez", propios.single().cliente.nombre)
        assertEquals("Carlos Mora", d.pedidos.buscar("P-002")!!.cliente.nombre)
    }

    // ---------- pedidos, historial ----------

    @Test
    fun cadaCambioDePedidoQuedaEnElHistorial() = correr {
        val d = contenedor(); d.prepararDatos()
        val antes = d.historial.obtenerActuales().size
        d.pedidos.actualizar("P-001", "Otra 123", "Timbre malo", TamanoPizza.FAMILIAR, listOf("Queso extra"))
        d.pedidos.avanzar("P-001")
        d.pedidos.cancelar("P-002")
        d.pedidos.eliminar("P-002")
        val nuevos = d.historial.obtenerActuales().drop(antes).map { it.texto }
        assertEquals(4, nuevos.size)
        assertTrue(nuevos[0].startsWith("Pedido editado"))
        assertTrue(nuevos[1].startsWith("Estado: En camino con "))
        assertEquals("Pedido cancelado", nuevos[2])
        assertEquals("Pedido eliminado", nuevos[3])
    }

    @Test
    fun usuarioDeLaSesionQuedaEnElHistorial() = correr {
        val d = contenedor(); d.prepararDatos()
        d.sesion.abrir((d.auth.iniciarSesion("admin", "Pizza2026") as Resultado.Exito).valor)
        d.pedidos.cancelar("P-001")
        assertEquals("admin", d.historial.obtenerActuales().last().usuario)
    }

    @Test
    fun editarSoloSiSeEstaPreparando() = correr {
        val d = contenedor(); d.prepararDatos()
        d.pedidos.avanzar("P-001")
        try {
            d.pedidos.actualizar("P-001", "x", "", TamanoPizza.MEDIANA, emptyList()); fail()
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("no se puede editar"))
        }
    }

    @Test
    fun noSeEliminaUnPedidoEnCaminoYLosNumerosNoSeRepiten() = correr {
        val d = contenedor(); d.prepararDatos()
        d.pedidos.avanzar("P-002")
        try { d.pedidos.eliminar("P-002"); fail() } catch (e: IllegalArgumentException) { }
        d.pedidos.eliminar("P-001")
        val ana = d.clientes.obtenerActuales().first()
        val nuevo = d.pedidos.registrar(ana, d.productos.buscarPorNombres(listOf("Margarita")), Fecha(2026, 12, 20))
        assertEquals("P-003", nuevo.id)
    }

    @Test
    fun tamanoYExtrasCambianElTotal() = correr {
        val d = contenedor(); d.prepararDatos()
        val ana = d.clientes.obtenerActuales().first()
        val margarita = d.productos.buscarPorNombres(listOf("Margarita"))
        val base = d.pedidos.registrar(ana, margarita, Fecha(2026, 12, 1))
        val grande = d.pedidos.registrar(ana, margarita, Fecha(2026, 12, 1), tamano = TamanoPizza.FAMILIAR, extras = listOf("Queso extra", "Jam\u00F3n"))
        assertEquals(8500.0 * 1.19, base.total, 0.01)
        assertEquals((8500.0 * 1.4 + 2 * 700.0) * 1.19, grande.total, 0.01)
    }

    // ---------- filtros y orden ----------

    @Test
    fun pedidosSeFiltranYSeOrdenan() = correr {
        val d = contenedor(); d.prepararDatos()
        d.pedidos.avanzar("P-001")
        val todos = d.pedidos.obtenerActuales()
        assertEquals(listOf("P-001"), todos.filtrar(FiltroPedidos(estado = EstadoPedido.EN_CAMINO)).map { it.id })
        assertEquals(listOf("P-002"), todos.filtrar(FiltroPedidos(texto = "hawaiana")).map { it.id })
        assertEquals(listOf("P-002", "P-001"), todos.filtrar(FiltroPedidos(orden = OrdenPedidos.RECIENTES)).map { it.id })
        assertEquals(listOf("P-001", "P-002"), todos.filtrar(FiltroPedidos(orden = OrdenPedidos.ANTIGUOS)).map { it.id })
        assertEquals("P-002", todos.filtrar(FiltroPedidos(orden = OrdenPedidos.MAYOR_TOTAL)).first().id)
        assertTrue(todos.filtrar(FiltroPedidos(texto = "zzz")).isEmpty())
    }

    @Test
    fun clientesSeBuscanYSeOrdenan() {
        val lista = listOf(cliente("Bea", "b@x.cl"), cliente("Ana", "a@x.cl"), cliente("Carlos", "c@x.cl"))
        assertEquals(listOf("Ana", "Bea", "Carlos"), lista.filtrarClientes("", OrdenClientes.NOMBRE_AZ).map { it.nombre })
        assertEquals(listOf("Carlos", "Bea", "Ana"), lista.filtrarClientes("", OrdenClientes.NOMBRE_ZA).map { it.nombre })
        assertEquals(listOf("Bea"), lista.filtrarClientes("b@x", OrdenClientes.NOMBRE_AZ).map { it.nombre })
    }

    @Test
    fun historialMuestraLoNuevoPrimeroYSeFiltra() = correr {
        val d = contenedor(); d.prepararDatos()
        d.historial.anotar("P-001", "Ana Perez", "admin", "Nota: llamar antes")
        val h = d.historial.obtenerActuales().filtrarHistorial("")
        assertEquals("Nota: llamar antes", h.first().texto)
        assertTrue(d.historial.obtenerActuales().filtrarHistorial("P-002").all { it.pedidoId == "P-002" })
    }

    @Test
    fun promocionesSegunLaFecha() {
        assertEquals(1, promocionesVigentes(Fecha(2026, 12, 20)).size)
        assertTrue(promocionesVigentes(Fecha(2026, 12, 1)).isEmpty())
    }

    // ---------- persistencia ----------

    @Test
    fun losDatosSobrevivenAlReiniciarLaApp() = correr {
        val primera = contenedor(); primera.prepararDatos()
        val ana = primera.clientes.obtenerActuales().first()
        primera.pedidos.registrar(ana, primera.productos.buscarPorNombres(listOf("Pepperoni")), Fecha(2026, 12, 18),
            "Calle Nueva 5", TamanoPizza.PERSONAL, listOf("Aceitunas"), "Sin timbre")
        primera.pedidos.avanzar("P-001")
        primera.auth.restablecer("admin", "margarita", "Cambiada1")

        val segunda = contenedor(); segunda.prepararDatos()
        val p3 = segunda.pedidos.buscar("P-003")!!
        assertEquals("Calle Nueva 5", p3.direccion)
        assertEquals(TamanoPizza.PERSONAL, p3.tamano)
        assertEquals(listOf("Aceitunas"), p3.extras)
        assertEquals("Sin timbre", p3.preferencias)
        assertEquals(EstadoPedido.EN_CAMINO, segunda.pedidos.buscar("P-001")!!.estado)
        assertEquals(primera.historial.obtenerActuales(), segunda.historial.obtenerActuales())
        assertTrue(segunda.auth.iniciarSesion("admin", "Cambiada1") is Resultado.Exito)
        // y el numero siguiente continua
        val otro = segunda.pedidos.registrar(ana, segunda.productos.buscarPorNombres(listOf("Margarita")), Fecha(2026, 12, 19))
        assertEquals("P-004", otro.id)
    }

    @Test
    fun archivoDanadoNoCierraLaAppYParteDeCero() = correr {
        val danado = AlmacenMemoria("P\tP-001\tbasura")
        val d = contenedor(danado); d.prepararDatos()
        assertEquals(2, d.pedidos.obtenerActuales().size)
        assertTrue(d.auth.iniciarSesion("admin", "Pizza2026") is Resultado.Exito)
    }

    @Test
    fun archivoDanadoSeConservaComoCopia() = correr {
        val danado = AlmacenMemoria("P\tP-001\tbasura")
        val d = contenedor(danado); d.prepararDatos()
        assertEquals("P\tP-001\tbasura", danado.copiaDanada)
        // un archivo sano no genera copia
        val sano = AlmacenMemoria(); contenedor(sano).prepararDatos()
        val otra = AlmacenMemoria(sano.contenido); contenedor(otra).prepararDatos()
        assertNull(otra.copiaDanada)
    }

    @Test
    fun entregaAutomaticaQuedaComoSistema() = correr {
        val d = contenedor(); d.prepararDatos()
        d.sesion.abrir(d.cuentas.buscar("admin")!!)
        d.pedidos.avanzar("P-001")
        d.pedidos.avanzar("P-001", automatico = true)
        val registros = d.historial.obtenerActuales().filter { it.pedidoId == "P-001" }
        assertTrue(registros.any { it.texto.startsWith("Estado: En camino") && it.usuario == "admin" })
        assertTrue(registros.any { it.texto.startsWith("Estado: Entregado") && it.usuario == "Sistema" })
    }

    @Test
    fun datosDeEjemploNoSeDuplican() = correr {
        val d = contenedor(); d.prepararDatos(); d.prepararDatos()
        assertEquals(2, d.pedidos.obtenerActuales().size)
        assertEquals(2, d.clientes.obtenerActuales().size)
    }

    @Test
    fun fallaDeDiscoNoCierraLaApp() = correr {
        val roto = object : com.example.pizzeriaapp.datos.repository.Almacen {
            override fun leer(): String? = null
            override fun escribir(texto: String) = throw java.io.IOException("Disco lleno")
        }
        val d = ContenedorDatos(roto, { ahora }, Dispatchers.Unconfined)
        d.prepararDatos()
        d.pedidos.cancelar("P-001")
        assertEquals(EstadoPedido.CANCELADO, d.pedidos.buscar("P-001")!!.estado)
        assertEquals("Disco lleno", d.errorDeGuardado)
    }
}
