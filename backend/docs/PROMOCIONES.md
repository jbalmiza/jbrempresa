# Promociones

Estado: comportamiento vigente. Revisión: 2026-09-24.

`/promociones` mantiene reglas aisladas por empresa y versionadas por empresa, promoción e histórico. Registro ofrece el CRUD del maestro; Gestión ofrece baja, reactivación e histórico.

Tipos admitidos: `PRECIO_FIJO`, `PORCENTAJE`, `IMPORTE` y `UNIDADES_GRATIS`. Ámbitos: todos los productos, tipos de producto o productos concretos. Las reglas pueden limitarse por fechas, horario, días, canal, repetición y acumulación.

## API principal

- `GET /promociones`: consulta vigente.
- `POST /promociones`: alta.
- `PUT /promociones/{id}`: modificación versionada.
- `DELETE /promociones/{id}`: eliminación desde Registro.
- `POST /promociones/{id}/baja`: baja lógica desde Gestión.
- `POST /promociones/{id}/deshacer`: restauración de la versión anterior.
- `GET /promociones/{id}/historico`: histórico.

## Motor de aplicación

El servicio común calcula promociones en pedidos de catálogo y pedidos internos. Valida empresa, vigencia, horario, día, canal, ámbito, cantidad, repetición y acumulación. Entre promociones no acumulables selecciona el mayor ahorro; compara esa opción con la combinación de promociones acumulables compatibles.

El backend recalcula siempre el beneficio y distribuye el descuento entre las líneas afectadas conservando la proporción fiscal. Las promociones aplicadas quedan resumidas en las observaciones del documento.

El precio promocionable de un producto personalizado incluye sus componentes añadidos. En `PRECIO_FIJO`, los suplementos aumentan el descuento para mantener el precio fijo configurado.

## Adjuntos y catálogo

Promociones utiliza el componente genérico Adjuntos. La imagen marcada como principal se guarda bajo la ruta común del módulo Productos y es la publicada en el catálogo. Solo se publican promociones activas, vigentes y compatibles con el canal.

Migraciones relacionadas: `20260922_promociones.sql` y `20260922_promociones_adjuntos_catalogo.sql`.