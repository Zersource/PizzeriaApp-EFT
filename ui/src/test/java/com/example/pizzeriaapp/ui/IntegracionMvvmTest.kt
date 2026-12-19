package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.OrdenClientes
import com.example.pizzeriaapp.datos.model.OrdenPedidos
import com.example.pizzeriaapp.datos.model.Pizza
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.datos.repository.AlmacenMemoria
import com.example.pizzeriaapp.datos.repository.ContenedorDatos
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.ui.viewmodel.AuthViewModel
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.HistorialViewModel
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.ModoAcceso
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.PedidosViewModel
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel
import com.example.pizzeriaapp.ui.viewmodel.RepartidoresViewModel
import com.example.pizzeriaapp.ui.viewmodel.pantallasPara
import com.example.pizzeriaapp.utilidades.Fecha
import com.example.pizzeriaapp.utilidades.debeSincronizar
import com.example.pizzeriaapp.utilidades.pedidoDesdeEnlace
import com.example.pizzeriaapp.utilidades.validarFormularioPedido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas de integracion: repositorios reales y ViewModel reales trabajando juntos.
@OptIn(ExperimentalCoroutinesApi::class)
class IntegracionMvvmTest {

    @get:Rule
    val liveDataInmediato = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var datos: ContenedorDatos

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        datos = ContenedorDatos(AlmacenMemoria(), { 1_000L }, Dispatchers.Unconfined)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearMain(hoy: Fecha = Fecha(2026, 12, 20)) =
        MainViewModel(datos.clientes, datos.pedidos, datos.sesion, { datos.prepararDatos() }, { hoy })

    private fun crearRegistro() = RegistroViewModel(datos.clientes, datos.pedidos) { datos.prepararDatos() }

    private fun crearPedidos() =
        PedidosViewModel(datos.clientes, datos.pedidos, datos.productos, datos.sesion, { datos.prepararDatos() })

    private fun crearHistorial() =
        HistorialViewModel(datos.historial, datos.pedidos, datos.sesion, { datos.prepararDatos() }, { "hora" })

    private fun crearAuth() = AuthViewModel(datos.auth, datos.sesion) { datos.prepararDatos() }

    // Abre la sesion de una cuenta de ejemplo, como lo hace la pantalla de acceso.
    private suspend fun entrarComo(usuario: String, clave: String) {
        datos.prepararDatos()
        datos.sesion.abrir((datos.auth.iniciarSesion(usuario, clave) as com.example.pizzeriaapp.utilidades.Resultado.Exito).valor)
    }

    private suspend fun entrarPersonal() = entrarComo("admin", "Pizza2026")

    private fun crearRepartidores() =
        RepartidoresViewModel(datos.repartidores, datos.pedidos) { datos.prepararDatos() }

    @Test
    fun cargaInicialMuestraProgresoYResumen() = runTest(dispatcher) {
        entrarPersonal()
        val main = crearMain()
        assertTrue(main.carga.value!!.activa)

        advanceUntilIdle()

        assertFalse(main.carga.value!!.activa)
        assertTrue(main.resumen.value!!.contains("clientes registrados: 2"))
        assertTrue(main.resumen.value!!.contains("pedidos realizados: 2"))
    }

    @Test
    fun clienteRegistradoSeReflejaEnElResumen() = runTest(dispatcher) {
        entrarPersonal()
        val registro = crearRegistro()
        registro.cargar()
        advanceUntilIdle()

        registro.registrarCliente("Luis Soto", "luis@correo.cl", "56 322 111 2222", "Calle 5 100", "")
        advanceUntilIdle()
        val main = crearMain()
        advanceUntilIdle()

        assertEquals(3, registro.estado.value!!.clientes.size)
        assertTrue(main.resumen.value!!.contains("Luis Soto"))
    }

    @Test
    fun datosInvalidosYDuplicadosNoSeGuardan() = runTest(dispatcher) {
        entrarPersonal()
        val registro = crearRegistro()
        registro.cargar()
        advanceUntilIdle()

        registro.registrarCliente("", "correo-malo", "123", "", "")
        assertTrue(registro.aviso.value!!.esError)
        registro.registrarCliente("Ana Perez", "ana.perez@correo.cl", "56 322 111 2222", "", "")
        advanceUntilIdle()

        assertTrue(registro.aviso.value!!.esError)
        assertEquals(2, registro.estado.value!!.clientes.size)
    }

    @Test
    fun formularioValidaCadaCampo() {
        val malo = validarFormularioPedido("Nadie", listOf("Ana Perez"), "0", "ab", 0)
        assertFalse(malo.valido)
        assertTrue(malo.cliente != null && malo.cantidad != null && malo.direccion != null && malo.productos != null)

        assertTrue(validarFormularioPedido("ana perez", listOf("Ana Perez"), "100", "Calle 1", 1).valido)
        assertFalse(validarFormularioPedido("Ana Perez", listOf("Ana Perez"), "101", "Calle 1", 1).valido)
    }

    @Test
    fun pedidoNuevoUsaCantidadYDireccion() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.crearPedido("Carlos Mora", "2", "Calle Uno 100", listOf("Margarita"))
        advanceUntilIdle()

        val nuevo = pedidos.estado.value!!.pedidos.single { it.id == "P-003" }
        assertEquals("P-003", nuevo.id)
        assertEquals("P-003", pedidos.creado.value)
        assertEquals("En preparaci\u00F3n", nuevo.estado)
        assertTrue(nuevo.detalle.contains("2 producto(s)"))
        assertTrue(nuevo.detalle.contains("Calle Uno 100"))
    }

    @Test
    fun pedidoInvalidoNoSeGuarda() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.crearPedido("Nadie", "1", "Calle Uno 100", listOf("Margarita"))
        advanceUntilIdle()

        assertTrue(pedidos.aviso.value!!.esError)
        assertEquals(2, pedidos.estado.value!!.pedidos.size)
    }

    @Test
    fun pedidoAvanzaHastaEntregadoYAsignaRepartidor() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        val repartidores = crearRepartidores()
        pedidos.cargar()
        repartidores.cargar()
        advanceUntilIdle()

        pedidos.avanzar("P-001")
        pedidos.avanzar("P-002")
        advanceUntilIdle()

        assertEquals("En camino", pedidos.estado.value!!.pedidos.single { it.id == "P-001" }.estado)
        // Cada repartidor queda con uno: se reparte la carga.
        assertEquals(listOf("En ruta (1)", "En ruta (1)"), repartidores.lista.value!!.map { it.estado })

        pedidos.avanzar("P-001")
        advanceUntilIdle()

        val entregado = pedidos.estado.value!!.pedidos.single { it.id == "P-001" }
        assertEquals("Entregado", entregado.estado)
        assertNull(entregado.accion)
        assertFalse(entregado.cancelable)
        assertTrue(repartidores.lista.value!!.any { it.estado == "Disponible" })
    }

    @Test
    fun pedidoCanceladoNoPuedeAvanzar() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.cancelar("P-001")
        advanceUntilIdle()
        pedidos.avanzar("P-001")
        advanceUntilIdle()

        assertTrue(pedidos.aviso.value!!.esError)
        assertEquals("Cancelado", pedidos.estado.value!!.pedidos.single { it.id == "P-001" }.estado)
    }

    @Test
    fun textoParaCompartirIncluyeEstadoYEnlace() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        val texto = pedidos.textoParaCompartir("P-001")!!

        assertTrue(texto.contains("Ana Perez"))
        assertTrue(texto.contains("En preparaci\u00F3n"))
        assertTrue(texto.contains("pizzeria://pedido/P-001"))
    }

    @Test
    fun enlaceExternoDestacaElPedido() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        pedidos.abrirEnlace(pedidoDesdeEnlace("pizzeria://pedido/P-002"))
        advanceUntilIdle()

        assertTrue(pedidos.estado.value!!.pedidos.single { it.destacado }.id == "P-002")
    }

    @Test
    fun enlaceMalFormadoSeRechaza() {
        assertNull(pedidoDesdeEnlace("pizzeria://pedido/otro"))
        assertNull(pedidoDesdeEnlace("https://pedido/P-001"))
    }

    @Test
    fun sincronizaSoloAlConectarWifi() {
        assertTrue(debeSincronizar(habiaWifi = false, hayWifi = true))
        assertFalse(debeSincronizar(habiaWifi = true, hayWifi = true))
        assertFalse(debeSincronizar(habiaWifi = true, hayWifi = false))
    }

    @Test
    fun datosInicialesNoSeDuplicanAlRepetirLaCarga() = runTest(dispatcher) {
        datos.prepararDatos()
        datos.prepararDatos()

        assertEquals(2, datos.pedidos.obtenerActuales().size)
    }

    @Test
    fun catalogoMuestraProductosYPromociones() = runTest(dispatcher) {
        val consulta = ConsultaViewModel(datos.productos)

        consulta.cargar()
        advanceUntilIdle()

        assertEquals(5, consulta.estado.value!!.productos.size)
        assertEquals(4, consulta.estado.value!!.productos.count { it.promocion != null })
        assertEquals(3, consulta.estado.value!!.categorias.size)

        consulta.filtrarPorCategoria(consulta.estado.value!!.categorias.first())
        assertEquals(3, consulta.estado.value!!.productos.size)
        consulta.filtrarPorCategoria(null)
        assertEquals(5, consulta.estado.value!!.productos.size)
    }

    // Si el repositorio falla, el ViewModel avisa y apaga el progreso en vez de cerrar la app.
    @Test
    fun errorInesperadoSeInformaYApagaElProgreso() = runTest(dispatcher) {
        val roto = object : RepositorioProductos {
            override suspend fun obtenerTodos(): List<Producto> = throw IllegalStateException("Fallo de prueba")
            override suspend fun buscarPorNombres(nombres: Collection<String>): List<Producto> = listOf(Pizza("X", 1.0))
        }
        val consulta = ConsultaViewModel(roto)

        consulta.cargar()
        advanceUntilIdle()

        assertFalse(consulta.carga.value!!.activa)
        assertEquals("Fallo de prueba", consulta.aviso.value!!.texto)
    }

    // ---------- EFT: acceso, roles, filtros, edicion, historial ----------

    @Test
    fun loginCorrectoAbreLaSesionYElMenuDependeDelRol() = runTest(dispatcher) {
        val auth = crearAuth()
        auth.iniciarSesion("admin", "Pizza2026")
        advanceUntilIdle()

        assertEquals(Rol.PERSONAL, auth.ingreso.value)
        assertEquals("admin", datos.sesion.usuario)
        assertTrue(Pantalla.CLIENTES in pantallasPara(Rol.PERSONAL))
        assertFalse(Pantalla.CLIENTES in pantallasPara(Rol.CLIENTE))
        assertFalse(Pantalla.NUEVO_PEDIDO in pantallasPara(Rol.CLIENTE))
        assertTrue(pantallasPara(null).isEmpty())
    }

    @Test
    fun loginIncorrectoYCamposVaciosMuestranError() = runTest(dispatcher) {
        val auth = crearAuth()
        auth.iniciarSesion("", "")
        assertTrue(auth.aviso.value!!.esError)

        auth.iniciarSesion("admin", "mala123")
        advanceUntilIdle()

        assertTrue(auth.aviso.value!!.esError)
        assertEquals("Usuario o contrase\u00F1a incorrectos.", auth.aviso.value!!.texto)
        assertNull(auth.ingreso.value)
        assertNull(datos.sesion.cuenta)
    }

    @Test
    fun recuperarContrasenaPasoAPaso() = runTest(dispatcher) {
        val auth = crearAuth()
        auth.irARecuperar()
        assertEquals(ModoAcceso.PREGUNTA, auth.modo.value)

        // un usuario inexistente ve la misma pantalla; el error aparece recien al responder (sin revelar si existe)
        auth.buscarPregunta("nadie")
        advanceUntilIdle()
        assertEquals(ModoAcceso.NUEVA_CLAVE, auth.modo.value)
        auth.restablecer("nadie", "margarita", "Nueva2026", "Nueva2026")
        advanceUntilIdle()
        assertTrue(auth.aviso.value!!.esError)
        auth.irARecuperar()

        auth.buscarPregunta("admin")
        advanceUntilIdle()
        assertEquals(ModoAcceso.NUEVA_CLAVE, auth.modo.value)
        assertTrue(auth.pregunta.value!!.contains("pizza favorita"))

        auth.restablecer("admin", "margarita", "Nueva2026", "Otra2026")
        assertEquals("Las contrase\u00F1as nuevas no coinciden.", auth.aviso.value!!.texto)
        auth.restablecer("admin", "pepperoni", "Nueva2026", "Nueva2026")
        advanceUntilIdle()
        assertTrue(auth.aviso.value!!.esError)

        auth.restablecer("admin", "margarita", "Nueva2026", "Nueva2026")
        advanceUntilIdle()
        assertEquals(ModoAcceso.ENTRAR, auth.modo.value)
        assertFalse(auth.aviso.value!!.esError)

        auth.iniciarSesion("admin", "Nueva2026")
        advanceUntilIdle()
        assertEquals(Rol.PERSONAL, auth.ingreso.value)
    }

    @Test
    fun clienteSoloVeSusPedidosYNoPuedeGestionar() = runTest(dispatcher) {
        entrarComo("ana", "Ana2026")
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        assertEquals(listOf("P-001"), pedidos.estado.value!!.pedidos.map { it.id })
        assertFalse(pedidos.estado.value!!.esPersonal)
        val fila = pedidos.estado.value!!.pedidos.single()
        assertNull(fila.accion)
        assertFalse(fila.cancelable || fila.editable || fila.eliminable)

        pedidos.avanzar("P-001")
        advanceUntilIdle()
        assertTrue(pedidos.aviso.value!!.esError)
        pedidos.eliminar("P-001")
        pedidos.crearPedido("Ana Perez", "1", "Calle Uno 100", listOf("Margarita"))
        advanceUntilIdle()
        assertEquals(2, datos.pedidos.obtenerActuales().size)
        assertEquals(EstadoPedido.EN_PREPARACION, datos.pedidos.buscar("P-001")!!.estado)
    }

    @Test
    fun sinSesionNoSeMuestraNada() = runTest(dispatcher) {
        datos.prepararDatos()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        assertTrue(pedidos.estado.value!!.pedidos.isEmpty())
    }

    @Test
    fun pedidosSeFiltranBuscanYOrdenan() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()
        pedidos.avanzar("P-001")
        advanceUntilIdle()

        pedidos.filtrarPorEstado(EstadoPedido.EN_CAMINO)
        assertEquals(listOf("P-001"), pedidos.estado.value!!.pedidos.map { it.id })
        assertEquals(2, pedidos.estado.value!!.total)

        pedidos.filtrarPorEstado(null)
        pedidos.buscar("carlos")
        assertEquals(listOf("P-002"), pedidos.estado.value!!.pedidos.map { it.id })

        pedidos.buscar("")
        pedidos.ordenar(OrdenPedidos.ANTIGUOS)
        assertEquals(listOf("P-001", "P-002"), pedidos.estado.value!!.pedidos.map { it.id })
        pedidos.ordenar(OrdenPedidos.RECIENTES)
        assertEquals(listOf("P-002", "P-001"), pedidos.estado.value!!.pedidos.map { it.id })
    }

    @Test
    fun pedidoConTamanoExtrasYPreferenciasSeEditaSoloMientrasSePrepara() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.crearPedido(
            "Ana Perez", "1", "Calle Uno 100", listOf("Margarita"),
            TamanoPizza.FAMILIAR, listOf("Queso extra"), "Sin cebolla"
        )
        advanceUntilIdle()
        val creado = pedidos.estado.value!!.pedidos.single { it.id == "P-003" }
        assertTrue(creado.detalle.contains("Familiar"))
        assertTrue(creado.detalle.contains("Queso extra"))
        assertTrue(creado.detalle.contains("Sin cebolla"))
        assertTrue(creado.editable)

        pedidos.editarPedido("P-003", "Otra Calle 55", "Timbre roto", TamanoPizza.PERSONAL, emptyList())
        advanceUntilIdle()
        val editado = pedidos.estado.value!!.pedidos.single { it.id == "P-003" }
        assertTrue(editado.detalle.contains("Otra Calle 55"))
        assertTrue(editado.detalle.contains("Personal"))

        pedidos.editarPedido("P-003", "abc", "", TamanoPizza.MEDIANA, emptyList())
        assertTrue(pedidos.aviso.value!!.esError)

        pedidos.avanzar("P-003")
        advanceUntilIdle()
        assertNull(pedidos.edicion("P-003"))
        pedidos.editarPedido("P-003", "Calle Nueva 77", "", TamanoPizza.MEDIANA, emptyList())
        advanceUntilIdle()
        assertTrue(pedidos.aviso.value!!.esError)
    }

    @Test
    fun pedidoSeEliminaPeroNoSiVaEnCamino() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()
        pedidos.avanzar("P-001")
        advanceUntilIdle()

        assertFalse(pedidos.estado.value!!.pedidos.single { it.id == "P-001" }.eliminable)
        pedidos.eliminar("P-001")
        advanceUntilIdle()
        assertTrue(pedidos.aviso.value!!.esError)

        pedidos.eliminar("P-002")
        advanceUntilIdle()
        assertEquals(listOf("P-001"), pedidos.estado.value!!.pedidos.map { it.id })
    }

    @Test
    fun clienteSeEditaSeOrdenaYNoSeEliminaConPedidos() = runTest(dispatcher) {
        entrarPersonal()
        val registro = crearRegistro()
        registro.cargar()
        advanceUntilIdle()
        registro.registrarCliente("Zoe Gil", "zoe@correo.cl", "56 322 111 2222", "Calle Z 1", "")
        advanceUntilIdle()

        registro.ordenar(OrdenClientes.NOMBRE_ZA)
        assertEquals("Zoe Gil", registro.estado.value!!.clientes.first().nombre)
        registro.buscar("carlos")
        assertEquals(listOf("Carlos Mora"), registro.estado.value!!.clientes.map { it.nombre })
        registro.buscar("")

        val zoe = registro.estado.value!!.clientes.first { it.nombre == "Zoe Gil" }
        registro.actualizarCliente(zoe, "Zoe Gil Mora", "zoe@correo.cl", "56 322 111 2222", "Calle Z 2", "Sin picante")
        advanceUntilIdle()
        val editado = registro.estado.value!!.clientes.first { it.correo == "zoe@correo.cl" }
        assertEquals("Zoe Gil Mora", editado.nombre)
        assertEquals("Sin picante", editado.preferencias)

        // Ana tiene el pedido P-001: no se puede eliminar; Zoe, sin pedidos, si.
        val ana = registro.estado.value!!.clientes.first { it.nombre == "Ana Perez" }
        registro.eliminarCliente(ana)
        advanceUntilIdle()
        assertTrue(registro.aviso.value!!.esError)
        assertEquals(3, registro.estado.value!!.total)
        registro.eliminarCliente(editado)
        advanceUntilIdle()
        assertEquals(2, registro.estado.value!!.total)
    }

    @Test
    fun editarClienteActualizaElNombreEnSusPedidos() = runTest(dispatcher) {
        entrarPersonal()
        val registro = crearRegistro()
        val pedidos = crearPedidos()
        registro.cargar()
        pedidos.cargar()
        advanceUntilIdle()

        val carlos = registro.estado.value!!.clientes.first { it.nombre == "Carlos Mora" }
        registro.actualizarCliente(carlos, "Carlos M. Mora", carlos.correo, carlos.telefono, carlos.direccion, "")
        advanceUntilIdle()
        pedidos.cargar()
        advanceUntilIdle()

        assertTrue(pedidos.estado.value!!.pedidos.any { it.cliente == "Carlos M. Mora" })
    }

    @Test
    fun historialRegistraCambiosYSeFiltra() = runTest(dispatcher) {
        entrarPersonal()
        val pedidos = crearPedidos()
        val historial = crearHistorial()
        pedidos.cargar()
        historial.cargar()
        advanceUntilIdle()

        pedidos.avanzar("P-001")
        advanceUntilIdle()
        historial.agregarNota("p-001", "Llamar antes de llegar")
        advanceUntilIdle()

        val registros = historial.estado.value!!.registros
        assertEquals("Nota: Llamar antes de llegar", registros.first().texto)
        assertEquals("admin", registros.first().usuario)
        assertTrue(registros.any { it.texto.startsWith("Estado: En camino") })

        historial.buscar("llamar")
        advanceUntilIdle()
        assertEquals(1, historial.estado.value!!.registros.size)
        historial.agregarNota("P-999", "x")
        advanceUntilIdle()
        assertTrue(historial.aviso.value!!.esError)
        historial.agregarNota("P-001", "  ")
        assertTrue(historial.aviso.value!!.esError)
    }

    @Test
    fun clienteVeSoloSuHistorialYNoAgregaNotas() = runTest(dispatcher) {
        entrarComo("ana", "Ana2026")
        val historial = crearHistorial()
        historial.cargar()
        advanceUntilIdle()

        assertTrue(historial.estado.value!!.registros.isNotEmpty())
        assertTrue(historial.estado.value!!.registros.all { it.cliente == "Ana Perez" })

        historial.agregarNota("P-001", "intento")
        advanceUntilIdle()
        assertTrue(historial.aviso.value!!.esError)
    }

    @Test
    fun clienteRecibeAvisoDePromocionUnaSolaVezPorSesion() = runTest(dispatcher) {
        entrarComo("ana", "Ana2026")
        val main = crearMain(Fecha(2026, 12, 20))
        advanceUntilIdle()

        assertTrue(main.promocionParaAvisar.value!!.contains("Promo Navidad"))
        assertEquals(1, main.inicio.value!!.promociones.size)
        assertTrue(main.resumen.value!!.contains("Tus pedidos: 1"))
        main.promocionAtendida()
        main.generarResumen()
        advanceUntilIdle()
        assertNull(main.promocionParaAvisar.value)
    }

    @Test
    fun personalNoRecibeAvisoDePromocionYSinPromocionNoHayAviso() = runTest(dispatcher) {
        entrarPersonal()
        val personal = crearMain(Fecha(2026, 12, 20))
        advanceUntilIdle()
        assertNull(personal.promocionParaAvisar.value)

        datos.sesion.cerrar()
        entrarComo("ana", "Ana2026")
        val cliente = crearMain(Fecha(2026, 12, 1))
        advanceUntilIdle()
        assertNull(cliente.promocionParaAvisar.value)
        assertTrue(cliente.inicio.value!!.promociones.isEmpty())
    }
}
