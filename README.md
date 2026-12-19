# Mascar Pizza - Evaluacion Final Transversal

Aplicacion Android (nombre del proyecto: PizzeriaApp; Kotlin, Jetpack Compose y Material 3) para gestionar una pizzeria: acceso del personal y de los clientes, gestion de clientes y pedidos, historial, seguimiento de repartidores y notificaciones automaticas.

## Como compilar

Requisitos: JDK 17 o superior y Android SDK (plataforma 37).

```
./gradlew :app:assembleDebug        # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew :datos:testDebugUnitTest :ui:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # requiere emulador o dispositivo
```

## Usuarios de prueba

| Usuario | Contrasena | Rol | Respuesta de seguridad |
|---------|------------|-----|------------------------|
| admin   | Pizza2026  | Personal | margarita |
| ana     | Ana2026    | Cliente (Ana Perez) | hawaiana |

La pregunta de seguridad de ambas cuentas es "Cual es tu pizza favorita?".

## Funcionalidades

- **Autenticacion**: claves guardadas con sal y hash (SHA-256 iterado), mensaje de error generico, bloqueo de 30 segundos tras 3 intentos fallidos y recuperacion de la contrasena con una pregunta de seguridad.
- **Roles**: el personal gestiona todo; el cliente solo ve sus pedidos, su historial, el catalogo y las promociones.
- **Clientes (CRUD)**: nombre, correo, telefono, direccion y preferencias; busqueda y orden. Un cliente con pedidos no se puede eliminar.
- **Pedidos (CRUD)**: producto, tamano, ingredientes extra, direccion y preferencias de entrega. Se editan solo mientras se preparan y no se eliminan si van en camino.
- **Estados y repartidores**: en preparacion, en camino y entregado; al salir a reparto se asigna el repartidor con menos pedidos.
- **Filtros**: por estado (categorias), texto y orden en pedidos; texto y orden en clientes; categorias en el catalogo.
- **Historial**: cada accion queda registrada con usuario y hora; el personal puede agregar notas.
- **Notificaciones automaticas**: pedido recibido, recordatorio si se demora en preparacion, en camino, proximo a ser entregado, entregado y promociones vigentes para el cliente.
- **Persistencia**: los datos se guardan en un archivo privado de la aplicacion y sobreviven al reinicio.
- **Otros**: enlace profundo `pizzeria://pedido/P-001`, compartir un pedido, Content Provider de solo lectura con permiso propio y receptor de Wi-Fi.

## Estructura

- `utilidades`: validaciones, seguridad, fechas, formato y `Resultado`/`intentar` para manejar errores.
- `datos`: modelo, repositorios, autenticacion y persistencia.
- `ui`: ViewModel (MVVM con LiveData), pantallas Compose y tema.
- `app`: actividades, servicio de seguimiento, notificaciones, proveedor y receptor.

```
Pantalla Compose (ui) -> ViewModel (ui) -> Repositorio / ServicioAuth (datos) -> Almacen (archivo privado)
                                                  ^
                          ContenedorDatos: unico punto donde se crean y se comparten
```

Las capas dependen en un solo sentido: la interfaz no conoce el archivo ni los repositorios concretos, y las
pruebas usan un almacen en memoria. El modulo `app` conecta todo con Android.

## Alcance y limites

- No hay servidor: el acceso y los datos son locales en el dispositivo.
- La recuperacion de contrasena usa una pregunta de seguridad, no un correo, y no revela si un usuario existe.
- Los intentos fallidos y el bloqueo de 30 segundos viven en memoria: se reinician al cerrar la app.
- La entrega se simula con esperas cortas para poder ver las notificaciones; el seguimiento depende de que la app siga en ejecucion (si el sistema la cierra, el pedido queda en su ultimo estado).
- Las notificaciones son locales al dispositivo; no las envia un servidor.
- Los productos y repartidores son un catalogo fijo (solo lectura); se gestionan clientes y pedidos.
- Una cuenta de cliente se vincula a su ficha por nombre y correo; si se cambian esos datos en la ficha, la cuenta deja de verla.
- Si el archivo de datos esta danado, la app parte con los datos de ejemplo y deja una copia del archivo (`.danado`).
- La entrega automatica queda en el historial como "Sistema".
- Los datos de ejemplo (clientes, pedidos, precios, promociones y repartidores) son ficticios.
