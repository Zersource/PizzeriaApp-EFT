package com.example.pizzeriaapp.proveedor

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.datos.model.Pedido
import kotlinx.coroutines.runBlocking

// Comparte los pedidos con otras aplicaciones, solo para lectura y con permiso.
//   content://com.example.pizzeriaapp.provider/pedidos         todos
//   content://com.example.pizzeriaapp.provider/pedidos/P-001   uno
class PedidosProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val codigo = rutas.match(uri)
        require(codigo != UriMatcher.NO_MATCH) { "URI no soportada: $uri" }
        val contenedor = (requireNotNull(context).applicationContext as PizzeriaApplication).contenedor
        // query() se ejecuta en un hilo del sistema, por eso se puede esperar aqui.
        val pedidos = runBlocking {
            contenedor.prepararDatos()
            contenedor.pedidos.obtenerActuales()
        }
        val elegidos = if (codigo == UNO) pedidos.filter { it.id == uri.lastPathSegment } else pedidos

        val columnas: Array<String> = projection?.map { it }?.toTypedArray() ?: COLUMNAS
        return MatrixCursor(columnas).apply {
            elegidos.forEach { pedido -> addRow(columnas.map { valor(pedido, it) }) }
        }
    }

    // Entrega el dato de un pedido que corresponde a la columna pedida.
    private fun valor(pedido: Pedido, columna: String): Any? = when (columna) {
        "id" -> pedido.id
        "cliente" -> pedido.cliente.nombre
        "estado" -> pedido.estado.etiqueta
        "productos" -> pedido.productos.joinToString { it.nombre }
        "total" -> pedido.total
        "fecha" -> pedido.fecha.toString()
        else -> null
    }

    override fun getType(uri: Uri): String? = when (rutas.match(uri)) {
        TODOS -> "vnd.android.cursor.dir/vnd.$AUTORIDAD.pedido"
        UNO -> "vnd.android.cursor.item/vnd.$AUTORIDAD.pedido"
        else -> null
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = soloLectura()

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        soloLectura()

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = soloLectura()

    // El proveedor es de solo lectura: insertar, actualizar y borrar no estan permitidos.
    private fun soloLectura(): Nothing = throw UnsupportedOperationException("Los pedidos se comparten solo para lectura.")

    companion object {
        const val AUTORIDAD = "com.example.pizzeriaapp.provider"
        private const val TODOS = 1
        private const val UNO = 2
        val COLUMNAS = arrayOf("id", "cliente", "estado", "productos", "total", "fecha")

        private val rutas = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTORIDAD, "pedidos", TODOS)
            addURI(AUTORIDAD, "pedidos/*", UNO)
        }
    }
}
