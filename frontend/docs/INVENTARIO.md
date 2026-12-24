# Gestión de Inventario

Revisión: 2026-12-17. Fuentes: [inventario.ts](../src/app/pages/mProductos/inventario/inventario.ts), [inventario.html](../src/app/pages/mProductos/inventario/inventario.html), [inventario.service.ts](../src/app/services/inventario.service.ts). Directiva: FE-DIR-074. Reglas de servidor en [Inventario](../../backend/docs/INVENTARIO.md).

## Acceso

Productos › Gestión de Productos › **Gestión de Inventario** (ruta `productos/inventario`). Es una pantalla de Gestión: no ofrece Insertar, Modificar ni Eliminar.

## Tablas

Una sola tabla visible, elegida con los botones naranjas **Productos**, **Componentes** y **Movimientos**. Cada botón carga directamente su tabla y queda resaltado; Consultar actualiza la tabla visible (FE-DIR-011).

- **TABLA DE GESTIÓN DE INVENTARIO DE PRODUCTOS / DE COMPONENTES:** artículos con Control Stock activo. Muestra Id Empresa, Id Artículo, Nombre, Stock Actual, Unidad Medida, Stock Mínimo y Estado (Correcto, Stock bajo, Agotado) en las primeras columnas, seguidos de Tipo, Categoría y Ubicación. Clase, Id Histórico y los datos de movimiento del maestro están declarados y ocultos inicialmente.
- **MOVIMIENTOS DE INVENTARIO:** todos los movimientos de la empresa: fecha, artículo, tipo, cantidad, stock resultante y causa en las primeras columnas, seguidos de clase, stock anterior, documento, observaciones y usuario. El código de causa y la referencia técnica del documento quedan ocultos inicialmente.

## Acciones

Orden: Productos, Componentes, Movimientos, Consultar, Ver, Entrada, Salida, Recuento, Histórico y Volver. Entrada, Salida y Recuento no se ofrecen para artículos dados de baja.

- **Entrada / Salida:** formulario con Datos Identificación (Id Empresa, Id Producto o Componente, Id Histórico), Datos Artículo (informativos), Datos Operación (Cantidad y Causa obligatorias, Observaciones, Stock resultante) y Datos Movimiento. La causa se elige entre las admitidas para la operación. Los productos solo admiten cantidades enteras y los componentes hasta cuatro decimales. Una salida que deja stock negativo se avisa y no se envía.
- **Recuento:** el campo Stock contado parte del stock actual; al guardar se registra la diferencia como movimiento de recuento.
- **Histórico:** movimientos de inventario del artículo seleccionado.
- Guardar pide confirmación indicando el stock resultante. Los avisos y errores usan el diálogo común; los obligatorios pendientes se marcan y reciben el foco.

## Relación con otras pantallas

- **Registro de Productos y de Componentes:** Stock Actual solo es editable en Insertar, como stock inicial. En Modificar aparece deshabilitado.
- **Componentes:** el apartado **Datos Inventario** recoge Control Stock, Unidad Medida (obligatoria con control), Stock Actual, Stock Mínimo y Cantidad por extra. La tabla declara estos campos.
- **Recepción de Compras:** la columna *Entrada en stock propio* permite elegir un producto o un componente propio, agrupados, o *Sin entrada en stock*.
- **Editor de Ventas:** las líneas conservan el tamaño y los componentes elegidos en el catálogo; al cambiar el artículo de una línea se restablecen.
