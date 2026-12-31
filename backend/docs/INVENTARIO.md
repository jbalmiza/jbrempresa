# Inventario de productos y componentes

Revisión: 2026-12-17. Fuentes: [InventarioService](../src/main/java/com/jbrempresa/backend/service/InventarioService.java), [InventarioController](../src/main/java/com/jbrempresa/backend/controller/InventarioController.java), [MovimientoInventario](../src/main/java/com/jbrempresa/backend/entity/MovimientoInventario.java), [ConfiguracionInventarioProductosService](../src/main/java/com/jbrempresa/backend/core/config/ConfiguracionInventarioProductosService.java). Directiva: BE-DIR-056.

## Alcance

El inventario controla el stock de los productos y de los componentes que tienen activado **Control Stock**. `InventarioService` es el único punto que modifica `pro_sto_act` y `cmp_sto_act`. Cada cambio queda registrado en `movimientos_inventario` y **no crea versión histórica** del maestro. El histórico del producto o del componente refleja solo los cambios de Registro y Gestión de su ficha.

| Artículo | Stock | Unidad |
|---|---|---|
| Producto | Entero (`pro_sto_act`, `pro_sto_min`) | `pro_uni_med`, texto libre |
| Componente | Decimal de hasta 4 decimales (`cmp_sto_act`, `cmp_sto_min`) | `cmp_uni_med`, obligatoria con control de stock |

Un artículo sin control de stock no genera movimientos ni bloquea ventas. Un artículo dado de baja no admite operaciones manuales.

## Modelo

`movimientos_inventario`: `mvi_id`, `emp_id`, `mvi_cla` (`PRODUCTO`/`COMPONENTE`), `mvi_art_id`, `mvi_art_nom` (nombre en el momento del movimiento), `mvi_tip` (`ENTRADA`/`SALIDA`/`RECUENTO`), `mvi_cau`, `mvi_can` (positiva en entradas y negativa en salidas), `mvi_sto_ant`, `mvi_sto_pos`, `mvi_doc_tip`, `mvi_doc_id`, `mvi_doc_num`, `mvi_obs`, `mvi_usu_mov` y `mvi_fec_mov`. Índices por artículo y por documento.

Campos añadidos a otros maestros:

- `componentes`: `cmp_con_sto`, `cmp_uni_med`, `cmp_sto_act`, `cmp_sto_min` y `cmp_can_ext` (cantidad consumida cuando el cliente añade el componente como extra).
- `documentos_venta_detalle`: `dvd_tam` (código de tamaño vendido) y `dvd_cmp_sel` (identificadores de componentes elegidos separados por comas; nulo significa receta completa y vacío, sin componentes).
- `compras_detalle`: `componente_destino_id`, alternativo a `producto_destino_id`.

Migración: [20261217_inventario.sql](../database/migrations/20261217_inventario.sql), compatible con `ddl-auto=update`.

## Causas

| Origen | Causa | Documento |
|---|---|---|
| Alta del maestro con stock | `STOCK_INICIAL` | — |
| Pedido de venta | `VENTA` / `ANULACION_VENTA` | `PED_VENTA` |
| Recepción de compra | `RECEPCION_COMPRA` / `REVERSION_COMPRA` | `ALB_COMPRA` |
| Entrada manual | `COMPRA_SIN_DOCUMENTO`, `DEVOLUCION_CLIENTE`, `REGULARIZACION`, `OTRA_ENTRADA` | — |
| Salida manual | `MERMA`, `ROTURA`, `CADUCIDAD`, `CONSUMO_INTERNO`, `REGULARIZACION`, `OTRA_SALIDA` | — |
| Recuento físico | `RECUENTO` | — |

## Consumo de los pedidos

Todo pedido de venta (`PED`) activo consume inventario, sea cual sea su origen: catálogo público, catálogo del empleado, Proveedores, Bizum, Registro de Ventas o conversión desde presupuesto. Por cada línea de producto se consume:

1. El propio producto: la cantidad de la línea.
2. Los componentes de la receta vigente del producto que sigan seleccionados: `prc_can × factor del tamaño × cantidad`.
3. Los componentes añadidos como extra: `cmp_can_ext × factor del tamaño × cantidad`. Sin cantidad por extra, el extra no consume.

Los componentes quitados no se consumen. El factor procede de `PRODUCTOS / FACTOR_TAMANO_<código>`; sin tamaño, sin parámetro activo o con un valor no válido se aplica 1.

`sincronizarPedido` compara el consumo requerido por las líneas actuales con el neto ya registrado para ese documento y genera solo la diferencia. Así se resuelven de forma uniforme el alta, la modificación (también de las líneas), la conversión, la reactivación, la baja, la eliminación del documento o de la cadena y la cancelación Bizum. Un pedido inactivo devuelve todo lo consumido. Si una salida supera el stock disponible de un artículo controlado, la operación completa se rechaza con 409 «No hay stock suficiente de …», tanto para productos como para componentes.

Al recalcular un pedido modificado se usa la receta vigente del producto en ese momento.

## Recepciones de compra

Una línea de compra puede ser de producto (`proId`), servicio (`serId`) o componente (`cmpId`, solo componentes de la empresa compradora). Una línea de componente da entrada a ese componente al recibirse sin necesidad de indicar destino. Ventas no admite líneas de componente. Cada línea recibida puede dar entrada a un producto propio (`productoDestinoId`) o a un componente propio (`componenteDestinoId`), nunca a ambos. La cantidad recibida se registra en la unidad del artículo de destino. Los servicios no generan entrada. Si el destino no controla stock, la recepción se registra sin movimiento. Al eliminar el albarán se revierte su entrada desde los movimientos del documento, y se rechaza si el stock resultante quedara negativo.

## API

Todas las rutas exigen permiso `PRODUCTOS`. Las consultas generales admiten la vista global del Administrador; las operaciones sobre un artículo exigen empresa concreta, y el Administrador debe tenerla seleccionada.

| Método y ruta | Uso |
|---|---|
| `GET /inventario/{clase}` | Artículos con control de stock (`PRODUCTO` o `COMPONENTE`), con `stockActual`, `stockMinimo`, `estado` (`CORRECTO`/`BAJO`/`AGOTADO`) y datos de movimiento del maestro. |
| `GET /inventario/movimientos` | Movimientos de la empresa, del más reciente al más antiguo. |
| `GET /inventario/{clase}/{id}/movimientos` | Histórico de inventario de un artículo. |
| `POST /inventario/{clase}/{id}/entrada` | Cuerpo `{cantidad, causa, observaciones}` con causa de entrada. |
| `POST /inventario/{clase}/{id}/salida` | Mismo cuerpo con causa de salida; se rechaza si deja stock negativo. |
| `POST /inventario/{clase}/{id}/recuento` | Cuerpo `{stockContado, observaciones}`; registra la diferencia, incluso cero. |

Las cantidades de producto deben ser enteras. En las líneas de venta, `DetalleEntrada` y `DetalleSalida` incluyen `dvdTam` y `dvdCmpSel`; el editor las conserva al modificar y las restablece al cambiar el artículo de una línea.

## Registro y Gestión

En Registro de Productos y de Componentes, el Stock Actual se informa solo en el alta y genera el movimiento `STOCK_INICIAL`. Al modificar o deshacer se conserva el stock vigente, aunque el cuerpo recibido traiga otro valor. Eliminar definitivamente un artículo elimina también sus movimientos de inventario. Las operaciones de stock pertenecen a Gestión de Inventario.

Documentación de la interfaz: [Gestión de Inventario](../../frontend/docs/INVENTARIO.md).
