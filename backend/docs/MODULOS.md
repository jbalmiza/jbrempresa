# Módulos y estado funcional

Revisión: 2026-09-15. Fuentes: [inventario REST](API_INVENTARIO.md), [rutas Angular](../../frontend/docs/RUTAS.md), [menús](../../frontend/src/app/config/menu-modulos.config.ts).

| Módulo | Implementación actual |
|---|---|
| Administración | Empresas, usuarios, perfiles, parámetros, áreas, personal de área, módulos, relaciones de empresa y mensajería interna administrativa. |
| Clientes | Catálogo de la empresa de sesión; cesta y pedido mediante el catálogo común. También hay acceso público por token/alias. |
| Proveedores | Catálogos de empresas con relación PROVEEDOR vigente; pedido en la suministradora y compra vinculada en la compradora. Cambios posteriores sujetos a aceptación de la compradora. |
| Empleados | Pedidos mediante catálogo, avisos, gestión de agenda y gestión de ventas propias; el empleado consulta, modifica o elimina pedidos de su empresa creados por él. Administrador/Jefe tienen ámbito ampliado validado. |
| Personas | Personas físicas/jurídicas, domicilio, contactos, representantes y domiciliaciones. La agenda pertenece al recurso Empleado, no a Persona. |
| Territorio | Países, provincias, municipios, códigos postales, vías y domicilios; dependencias y selección territorial. |
| Productos | CRUD/versiones, tipos, precios, visibilidad, origen de imagen, malla, gestión de catálogo e inventario de productos y componentes por movimientos (entradas, salidas, recuentos, consumo de pedidos y recepciones). Véase [Inventario](INVENTARIO.md). |
| Servicios | CRUD/versiones, tipos, duración, precios, visibilidad y catálogo común. |
| Ventas | PRE/PED/ALB/FAC, detalles mixtos, movimientos, numeración, cadena automática PED → ALB → FAC (o PED → FAC sin albaranes). El alta directa de PED asigna automáticamente sus líneas a agendas capacitadas, los servicios después de la fabricación; admite una franja futura opcional. |
| Compras | Presupuestos, pedidos, recepciones parciales, albaranes, facturas recibidas agrupadas e histórico. Líneas de producto, servicio o componente. |
| Recursos | Empleado/Maquinaria, capacidades y operatividad. Agenda de empleados, reservas y tareas; maquinaria sin agenda equivalente completa. El intervalo visual se guarda en el recurso agendable de cada empleado y la configuración global puede aplicarlo a todos. |
| Caja | Maestro de cajas, sesiones de apertura/cierre, importes y movimientos. Registro interno no equivale a cargo bancario. |
| Comunicaciones | Bandeja externa, identidades, conversaciones, clasificación supervisada, propuestas, envío configurado y avisos/alertas. |

## Flujos transversales

El pedido de catálogo recalcula importes y disponibilidad, descuenta stock donde corresponda y llama a asignación y facturación. No todas las líneas requieren trabajo: depende de duración/capacidades y configuración.

La malla es un dibujo definido por cada empresa, no un tipo fijo de local. Adjuntos y configuración de tablas se reutilizan; no todos los maestros ofrecen idéntico histórico.

Las acciones permanentes de Registro/Gestión están en DIRECTIVAS. Disponibilidad del módulo en el panel, permisos de perfil y acceso a datos son comprobaciones distintas.

## Documentos relacionados

[Relaciones](RELACIONES_EMPRESA.md), [mensajes](MENSAJERIA_INTERNA.md), [avisos](AVISOS_ALERTAS.md), [catálogo](CATALOGO.md), [modelo](MODELO_DATOS.md), [límites abiertos](LIMITACIONES.md) y [hoja de ruta](../../docs/ROADMAP.md).

## Equiparación de Compras con Ventas

Compras gestiona documentos PRE, PED, ALB y FAC en la entidad Compra, con líneas, origen, raíz, fecha, estado, número interno, número del proveedor, versión de concurrencia y movimientos históricos con instantánea JSON. El API vigente es /documentos-compra; se retiran el controlador y el formulario antiguos de /compras. Las líneas y los totales se calculan en servidor mediante ImportesLinea.

- CatalogoProveedorService y CompraProveedorService crean venta y compra vinculadas en la misma transacción. Los códigos de las líneas pertenecen a la empresa suministradora.
- La compradora consulta una propuesta de cambios de cantidades/precios y la acepta con la revisión exacta que ha visto. Se bloquea el pedido durante la operación y se rechazan propuestas obsoletas; la compra no se sobrescribe automáticamente. Las líneas recibidas mantienen su identidad y no pueden desaparecer ni quedar por debajo de la cantidad recibida.
- Una recepción se solicita con fecha, número del albarán y cantidades por identificador de línea. Crea un ALB, preserva referencias a las líneas de origen y calcula PENDIENTE/PARCIAL/RECIBIDO. No puede superar la cantidad pendiente. La selección opcional de productoDestinoId o componenteDestinoId (solo uno por línea) valida un artículo de la compradora y registra la entrada mediante InventarioService; los servicios no generan entrada.
- Una factura recibida agrupa albaranes activos del mismo proveedor. Exige fecha y número del proveedor; conserva los importes de las entregas y evita volver a facturar un albarán o duplicar número de factura. Crear un pedido no genera FAC en Compras.
- Eliminar una recepción revierte su entrada de stock desde los movimientos del albarán y recalcula el pedido. Eliminar una factura devuelve sus albaranes a RECIBIDO. No se elimina una cadena con enlaces exteriores ni un pedido vinculado al proveedor independientemente de su venta. Las operaciones son transaccionales.
- Toda operación comprueba el permiso COMPRAS y la empresa de contexto. Se bloquean los documentos de recepción/facturación y se verifica la versión al actualizar un registro. La empresa se toma del contexto, nunca del cuerpo de entrada.

Contrato: GET/POST /documentos-compra/{tipo}; PUT/DELETE /{tipo}/{id}; DELETE /{tipo}/{id}/completo; POST /{tipo}/{id}/convertir, /baja, /reactivar; GET /{tipo}/{id}/historico. Operaciones: GET /PED/{id}/recibidas, POST /PED/{id}/recibir, GET /PED/{id}/cambios, POST /PED/{id}/aceptar y POST /facturar. Los cuerpos se definen en DocumentoCompraDtos. La interfaz adapta este contrato al editor documental compartido, sin consultar datos de Ventas como si fueran Compras.

Migración: database/migrations/20260925_documentos_compra.sql, previa al arranque. Configurar COMPRAS / RUTA_DOCUMENTOS_COMPRAS para Adjuntos; el script deriva una subcarpeta de la ruta documental de Ventas cuando existe. La factura no ejecuta pagos bancarios. Recepciones, devoluciones comerciales y rectificaciones no son operaciones equivalentes: este cambio incorpora recepción y reversión de Registro, no un circuito nuevo de abonos.

Directivas BE-DIR-046 a BE-DIR-049: equivalencia razonada, consulta expresa de cambios en ambos sentidos entre Ventas y Compras, dudas de una en una y recomendaciones afirmativas ya autorizadas para este desarrollo sin sustituir dicha consulta.

### Consulta de la ficha del proveedor

GET /catalogo/proveedores/datos lista las fichas de empresas proveedoras autorizadas; GET /catalogo/proveedores/{id}/datos vuelve a validar permiso PROVEEDORES, empresa compradora concreta y relación activa y vigente. Devuelve EmpresaConsulta con identificación fiscal, actividad, contacto y domicilio fiscal buscado dentro de la empresa proveedora. No expone parámetros, credenciales, auditoría ni habilita escrituras sobre empresas ajenas.

### Resumen de Empleados

GET /empleados/resumen requiere acceso a EMPLEADOS y perfil Empleado, Jefe o Administrador. Empleado resuelve su agenda mediante la misma vinculación Usuario-Persona-Recurso que la consulta personal. Jefe/Administrador consultan solo la empresa activa; el Administrador debe seleccionarla. Sin agenda operativa se devuelve estado vacío.

Se cuentan versiones vigentes de recursos, separando baja funcional de versión histórica y operatividad. Solo se agregan agendas activas de empleados activos y operativos. Las tareas proceden de reservas vigentes no canceladas ni ausentes: pendientes/en curso de cualquier fecha y tareas programadas hoy. Finalizadas de hoy significa programadas hoy con estado FINALIZADO. Se devuelven las cinco pendientes/en curso más antiguas y cinco reservas próximas PENDIENTE/CONFIRMADA/EN_CURSO. Los minutos de carga son duración prevista de tareas de hoy, no disponibilidad porcentual. La fecha de referencia procede del reloj del servidor. No se modifica ningún registro.
