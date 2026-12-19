package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Sesion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

// Unico lugar donde se eligen las implementaciones. Toda la app comparte estas instancias.
// Los datos se guardan en el almacen despues de cada cambio y se leen al abrir la app.
class ContenedorDatos(
    private val almacen: Almacen = AlmacenMemoria(),
    private val reloj: () -> Long = { System.currentTimeMillis() },
    private val hiloDeEscritura: CoroutineContext = Dispatchers.IO
) {
    val sesion = Sesion()
    val clientes = ClientesEnMemoria { guardar() }
    val repartidores: RepositorioRepartidores = RepartidoresEnMemoria()
    val historial = HistorialEnMemoria(reloj) { guardar() }
    val pedidos = PedidosEnMemoria(clientes, repartidores, historial, { sesion.usuario ?: "Sistema" }) { guardar() }
    val productos: RepositorioProductos = ProductosEnMemoria()
    val cuentas = CuentasEnMemoria { guardar() }
    val auth = ServicioAuth(cuentas, reloj)

    private val persistencia = Persistencia(catalogoInicial, repartidoresIniciales)
    private val mutex = Mutex()
    private val mutexGuardado = Mutex()
    private var listo = false

    // Ultimo error al guardar (null si todo va bien). Sirve para avisar sin cerrar la app.
    @Volatile
    var errorDeGuardado: String? = null
        private set

    // Carga los datos una sola vez, sin importar quien los pida primero (una pantalla, un enlace externo
    // o el Content Provider). Si no hay nada guardado, parte con los datos de ejemplo.
    suspend fun prepararDatos() = mutex.withLock {
        if (listo) return@withLock
        val texto = almacen.leer()
        val guardado = texto?.let { runCatching { persistencia.decodificar(it) }.getOrNull() }
        // Archivo ilegible: se conserva una copia antes de que el guardado lo reemplace con datos nuevos.
        if (texto != null && guardado == null) almacen.conservarCopiaDanada(texto)
        if (guardado != null) {
            clientes.restaurar(guardado.clientes)
            pedidos.restaurar(guardado.pedidos)
            historial.restaurar(guardado.historial)
            cuentas.restaurar(guardado.cuentas)
        } else {
            cargarDatosIniciales(clientes, pedidos)
            sembrarCuentas(cuentas)
        }
        listo = true
        guardar()
    }

    // Guarda todos los datos en el almacen; si falla el disco queda registrado el error y la app sigue funcionando.
    private suspend fun guardar() {
        if (!listo) return
        mutexGuardado.withLock {
            val datos = DatosGuardados(
                clientes.obtenerActuales(), pedidos.obtenerActuales(), historial.obtenerActuales(), cuentas.obtenerActuales()
            )
            val texto = persistencia.codificar(datos)
            // Si el disco falla (sin espacio, por ejemplo) la app sigue funcionando con los datos en memoria.
            try {
                withContext(hiloDeEscritura) { almacen.escribir(texto) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorDeGuardado = e.message ?: "No se pudo guardar en el dispositivo."
            }
        }
    }
}
