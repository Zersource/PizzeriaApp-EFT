package com.example.pizzeriaapp

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

// Pruebas en el dispositivo: Content Provider, intent filter, servicio y permisos del manifest.
@RunWith(AndroidJUnit4::class)
class ComponentesTest {

    private val app = ApplicationProvider.getApplicationContext<PizzeriaApplication>()
    private val pedidos = Uri.parse("content://com.example.pizzeriaapp.provider/pedidos")

    @Test
    fun proveedorEntregaLosPedidos() {
        app.contentResolver.query(pedidos, null, null, null, null)!!.use { cursor ->
            assertTrue(cursor.count >= 2)
            cursor.moveToFirst()
            assertEquals("P-001", cursor.getString(cursor.getColumnIndexOrThrow("id")))
        }
    }

    @Test
    fun proveedorEntregaUnSoloPedido() {
        app.contentResolver.query(Uri.withAppendedPath(pedidos, "P-002"), null, null, null, null)!!.use {
            assertEquals(1, it.count)
        }
    }

    @Test
    fun proveedorEsDeSoloLectura() {
        assertThrows(UnsupportedOperationException::class.java) {
            app.contentResolver.delete(pedidos, null, null)
        }
    }

    @Test
    fun proveedorExigePermisoDeLectura() {
        val proveedor = app.packageManager.resolveContentProvider("com.example.pizzeriaapp.provider", 0)!!
        assertEquals("com.example.pizzeriaapp.permission.LEER_PEDIDOS", proveedor.readPermission)
    }

    @Test
    fun elEnlaceExternoAbreLosPedidos() {
        val enlace = Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://pedido/P-001"))
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .setPackage(app.packageName)
        val destino = app.packageManager.resolveActivity(enlace, PackageManager.MATCH_DEFAULT_ONLY)
        assertNotNull(destino)
        assertEquals("com.example.pizzeriaapp.actividades.PedidosActivity", destino!!.activityInfo.name)
    }
}
