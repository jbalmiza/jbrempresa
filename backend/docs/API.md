# Contrato de la API

Revisión: 2026-09-15. Fuente: controladores y DTO actuales.

## Referencia completa

El [inventario REST generado](API_INVENTARIO.md) incluye cada método declarado, ruta, tipo de salida y firma de entrada, con enlace a su controlador. Regenerar cuando cambien las fuentes. El [modelo](MODELO_DATOS.md) explica la persistencia; las anotaciones de cada DTO indican validación.

Base local: http://localhost:8080. JSON por defecto; multipart para adjuntos, binario para imágenes/QR y formulario para Twilio. Fechas de petición: ISO según DTO y anotaciones. No inferir el método HTTP de una acción de pantalla: baja puede usar POST, PUT o PATCH según recurso.

## Autenticación, contexto y errores

Enviar Authorization: Bearer <jwt> en rutas protegidas. El Administrador puede añadir X-Empresa-Seleccionada; los demás permanecen en la empresa de su identidad. Los endpoints globales y catálogo de proveedores tienen excepciones explícitas: [matriz](SEGURIDAD.md).

Login, recuperación de contraseña, catálogo público y webhooks son públicos. El resto requiere sesión, más las verificaciones específicas de la operación.

| Código | Interpretación habitual |
|---|---|
| 400 | Entrada o regla funcional inválida; también IllegalArgumentException de varios servicios. |
| 401 | JWT inválido o caducado. |
| 403 | Falta de acceso, perfil o relación; también puede ser rechazo sin sesión. |
| 404 | Recurso/enlace no encontrado en el ámbito. |
| 409 | Conflicto de estado o disponibilidad donde se usa ResponseStatusException. |

No todos los rechazos tienen el mismo código ni cuerpo. Spring Security puede responder antes del manejador; los consumidores deben tolerar cuerpo vacío y usar el servicio común de errores. Las respuestas concretas se definen en controlador/servicio y GlobalExceptionHandler.

## Familias funcionales

| Familia | Bases | Referencia funcional |
|---|---|---|
| Acceso | /usuarios, /auth/password | Gestión de usuarios, seguridad. |
| Administración | /empresas, /perfiles, /parametros, /areas-organizativas, /personal-area, /configuraciones-tabla | Modelo y configuración. |
| Módulos | /modulos-aplicacion | [Módulos](MODULOS_APLICACION.md). |
| Relaciones | /empresas-relaciones | [Contrato de relaciones](RELACIONES_EMPRESA.md). |
| Personas y territorio | /personas, /personas-complementos, /territorio, /domicilio | Modelo, referencias y versionado. |
| Productos y servicios | /productos, /servicios, /tipos-articulo | Catálogo y tipos. |
| Ventas | /documentos-venta | PRE/PED/ALB/FAC, detalles, movimientos y cadena. |
| Compras | /compras | Contrato con segmento empId; divergencia frontend LIM-01. |
| Recursos y agenda | /recursos, /agenda, /empleados/mi-agenda | Recursos, horarios, reservas y tareas. `GET/POST /agenda/recursos` incluye `ragIntVis` (5, 10, 15, 30 o 60 minutos) por agenda; valor inicial 30. |
| Caja | /caja | Cajas, apertura/cierre, movimientos y anulaciones. |
| Comunicación externa | /comunicaciones, /webhooks/meta/whatsapp, /webhooks/twilio/whatsapp | [Integraciones](INTEGRACIONES.md). |
| Comunicación interna | /mensajeria-interna | [Mensajes](MENSAJERIA_INTERNA.md). |
| Avisos | /avisos-alertas | [Avisos](AVISOS_ALERTAS.md). |
| Catálogo | /catalogo/gestion, /catalogo/publico, /catalogo/proveedores | [Catálogo](CATALOGO.md). |
| Soporte visual | /mallas, /adjuntos | Malla, contenido y adjunto principal. |

Esta tabla agrupa familias; para rutas completas, nombres exactos y todas las operaciones consultar el inventario enlazado.

En `POST /documentos-venta/PED`, los campos opcionales `dovPlanIni` y `dovPlanFin` (fecha y hora local ISO, por ejemplo `2026-10-01T20:00:00`) acotan la preparación futura. Deben informarse juntos, en el mismo día y comenzar en el futuro. El alta asigna cada línea a un empleado capacitado dentro de la franja y de su horario, con los márgenes y ocupación existentes; si no hay hueco, se rechaza toda la transacción. Si se omite la franja se usa el primer hueco disponible, igual que en el catálogo. La respuesta incluye ambos campos. Esta planificación corresponde a ventas: los pedidos de compra a proveedores no consumen agendas de empleados.

Los pedidos de venta creados por `POST /documentos-venta/PED` o por conversión desde presupuesto se registran en `EMITIDO`, con `dovPag=false` en el alta directa. El cliente no puede imponer otro estado inicial. En `PUT /documentos-venta/PED/{id}` se conserva el estado operativo y el indicador de pago persistidos, aunque el cuerpo incluya otros valores: las tareas actualizan `EN_CURSO`, `FINALIZADO`, `EN_REPARTO` y `ENTREGADO`, y el circuito de pago actualiza `dovPag` independientemente. `PAGADO` no es un valor de `dovEst`; el catálogo puede utilizar `PENDIENTE_PAGO` y `CANCELADO` durante su propio circuito. Presupuestos, albaranes y facturas conservan sus reglas documentales. Compras mantiene el estado documental separado de `comImpPag` y `comImpPen`.

## Contratos de uso frecuente

### Login

POST /usuarios/login con JSON `{"usuUsu":"<usuario>","usuCon":"<contraseña>"}`. LoginResponse proporciona token, usuario, perfil y empresa cuando hay acceso. El controlador puede devolver cuerpo nulo ante credenciales incorrectas; no interpretar HTTP exitoso sin token como autenticación válida. `GET /usuarios/actividad` requiere JWT y es la única petición que puede devolver `X-Refresh-Token`; las consultas automáticas no prolongan la sesión.

### Relación entre empresas

POST /empresas-relaciones, empresa compradora en contexto:

```json
{"empresaRelacionadaId":4,"tipo":"PROVEEDOR","fechaInicio":"2026-09-15","fechaFin":null,"observaciones":""}
```

El 4 es un ejemplo de datos de desarrollo, no un identificador fijo. [Contrato y salida](RELACIONES_EMPRESA.md).

### Pedido desde Proveedores

GET /catalogo/proveedores lista opciones id/nombre. GET /catalogo/proveedores/{id} devuelve CatalogoPublico. POST /catalogo/proveedores/{id}/pedidos recibe:

```json
{"nombre":"Empresa compradora","telefono":"600000000","correo":"","modalidad":"DOMICILIO","direccionEnvio":"Dirección de entrega","observaciones":"","lineas":[{"tipo":"PRODUCTO","productoId":1,"cantidad":1,"observaciones":""}]}
```

La cantidad debe ser positiva y la lista no vacía. El proveedor, precios, stock y permisos se resuelven en servidor. PedidoConfirmacion devuelve numero, total, modalidad y ubicacion. No enviar esta muestra sin querer crear un pedido: su escritura afecta stock y puede generar factura/tareas.

### Compras: contrato real

El contrato vigente es `/documentos-compra`, descrito en [Módulos](MODULOS.md). Cada línea (`DocumentoCompraDtos.Linea`) indica exactamente uno de `proId`, `serId` o `cmpId`. En la recepción (`POST /documentos-compra/PED/{id}/recibir`), cada línea admite `productoDestinoId` o `componenteDestinoId`, nunca ambos, para dar entrada de stock.



### Pedidos del empleado

Para el perfil Empleado, `GET /documentos-venta/PED` devuelve únicamente los pedidos de su empresa cuyo movimiento `ALTA` registró su usuario; `incluirBajas=true` permite a Gestión consultar también sus bajas. La titularidad no cambia si otra persona modifica el pedido. `PUT /documentos-venta/PED/{id}`, las dos variantes de `DELETE`, `POST /documentos-venta/PED/{id}/baja`, `POST /documentos-venta/PED/{id}/reactivar` y `GET /documentos-venta/PED/{id}/historico` comprueban de nuevo esa titularidad. La modificación respeta la propagación y clave configurada; la eliminación completa afecta a la cadena asociada. Los adjuntos `VENTAS/PED` del empleado también requieren un pedido propio en listado, contenido y escritura. Los otros tipos documentales, la creación directa y las conversiones siguen denegados para este perfil.

El catálogo del empleado envía el alta a `POST /catalogo/empleados/pedidos?token=...`; para Bizum usa `POST /catalogo/empleados/pedidos/bizum?token=...`. Ambas rutas requieren sesión de Empleado y que el token pertenezca a su empresa. Registran un movimiento `ALTA` con su usuario para que el pedido aparezca en sus dos consultas y permanezca atribuible aunque cambie el último usuario de movimiento. Los endpoints `/catalogo/publico/{token}/pedidos` y `/catalogo/publico/{token}/pedidos/bizum` conservan el circuito público sin atribuir el pedido a un empleado.

## Alcance de la documentación

### Visor documental autenticado

- `GET /documentacion/indice` devuelve los grupos General, Frontend y Backend con los documentos activos disponibles.
- `GET /documentacion/contenido?id={ambito}/{archivo}.md` devuelve título y contenido UTF-8 del documento solicitado.

El identificador solo admite los ámbitos conocidos y nombres Markdown simples; no acepta rutas arbitrarias. Ambos endpoints requieren sesión autenticada. El contenido procede de los recursos empaquetados durante la compilación.

Una firma Java no garantiza compatibilidad de todos los consumidores ni autorización exhaustiva. [Limitaciones](LIMITACIONES.md) registra diferencias conocidas. El inventario se comprueba automáticamente y los flujos se verifican mediante [pruebas](PRUEBAS.md).
