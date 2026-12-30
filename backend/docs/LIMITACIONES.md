# Limitaciones conocidas y validación pendiente

Revisión: 2026-09-17. Fuente: contraste con código y auditoría documental. Estos puntos permanecen abiertos; la actualización documental no los corrige.

| Identificador | Estado actual | Trabajo pendiente |
|---|---|---|
| LIM-01 · Compras | Sustituido el contrato básico por /documentos-compra y editor compartido. Recepción parcial y facturas agrupadas implementadas. | Validación visual del recorrido en navegador y pruebas de carga concurrente. |
| LIM-02 · Movimiento de Relaciones | Gestión muestra Usuario, Fecha y Activo; oculta Tipo/Causa y el maestro no conserva histórico versionado. | Cumplir las directivas de Datos Movimiento y resolver el histórico de Gestión. La tabla común sí declara los 13 campos existentes. |
| LIM-03 · Datos iniciales de relaciones | No existe `RelacionesEmpresaIniciales.java` ni otro inicializador de relaciones en el código actual. Las relaciones de ejemplo se crearon manualmente y no se reconstruyen automáticamente en una base nueva. | Si se necesitan relaciones de ejemplo reproducibles, definir y documentar su carga explícita. No atribuir al arranque la recreación de relaciones eliminadas. |
| LIM-04 · Autorización transversal | Hay guarda de rutas, permisos de módulo y comprobaciones por controlador/servicio; no existe un motor único de permisos por operación aplicado a todos los endpoints. | Revisar sistemáticamente operaciones y aislamiento. Ocultar un botón no constituye seguridad backend. |
| LIM-05 · Pedido a proveedor | Venta y compra vinculadas; revisión y aceptación explícita de cambios, recepción parcial y factura agrupada. | No incluye devoluciones comerciales ni abonos automáticos; una baja del proveedor requiere revisar la incidencia. |
| LIM-06 · Pagos | Caja y marca Pagado registran operaciones internas. El flujo Redsys/Bizum está implementado pero inactivo hasta configurar la empresa y validar la pasarela bancaria. | Validar extremo a extremo con Redsys de pruebas; contrastar respuestas de devolución y desarrollar conciliación bancaria externa y tratamiento contable antes de producción. |
| LIM-07 · Automatización IA | Comunicaciones y propuestas existen; los niveles de autonomía forman parte del objetivo. | Motor de interpretación y ejecución supervisada/autónoma, trazabilidad y límites operativos. |
| LIM-08 · Operación | Hibernate update e inicializadores conviven con scripts SQL. No hay gestor general de migraciones ni Actuator. | Migración reproducible, restauración ensayada y observabilidad antes de datos reales. |
| LIM-09 · Validación | Existen pruebas unitarias/integración parciales y comprobaciones locales registradas. | Recorrido E2E completo, concurrencia de stock/numeración y autorización de todos los módulos. |
| LIM-10 · Confirmación de catálogo | Muestra número e importe; Cerrar funciona según el contexto de apertura. | Comprobante, nuevo pedido y estimación pública completa permanecen pendientes. |
| LIM-12 · Inventario | Movimientos de productos y componentes, consumo de recetas con factor por tamaño, entradas por recepción y recuentos. | No incluye valoración de existencias, lotes ni caducidades, varios almacenes ni avisos automáticos de stock bajo para componentes. Al recalcular un pedido modificado se usa la receta vigente. Los pedidos anteriores al 17/12/2026 de origen distinto del catálogo no tienen consumo registrado hasta su siguiente operación. |
| LIM-14 · Líneas sin duración | Un producto con duración 0 genera igualmente una tarea de 1 minuto. Las empresas 2 y 4 tienen todos sus productos sin duración y el paso del pedido a finalizado y el reparto dependen de que sus tareas terminen. | Decidir si las líneas sin duración deben generar tarea y, en ese caso, cómo finaliza un pedido sin tareas. |
| LIM-11 · Parámetros y agenda | El selector de proveedor de Producto filtra activa; el catálogo de Proveedores comprueba además las fechas. Reserva usa TERMINADA y tarea usa FINALIZADO. | Mantener documentadas las diferencias; una futura unificación exige cambio funcional explícito. |

## Evidencia

- [DocumentoCompraController](../src/main/java/com/jbrempresa/backend/controller/DocumentoCompraController.java) y [DocumentoCompraService](../../frontend/src/app/services/documento-compra.service.ts).
- [Formulario Relaciones](../../frontend/src/app/pages/mAdministracion/relacionesEmpresa/relacionesEmpresa.html), [entidad](../src/main/java/com/jbrempresa/backend/entity/EmpresaRelacion.java) y [servicio de relaciones](../src/main/java/com/jbrempresa/backend/service/EmpresaRelacionService.java).
- [Catálogo de proveedores](../src/main/java/com/jbrempresa/backend/service/CatalogoProveedorService.java), [catálogo/pedidos](../src/main/java/com/jbrempresa/backend/service/CatalogoService.java).
- [Seguridad](SEGURIDAD.md), [pruebas](PRUEBAS.md), [hoja de ruta](../../docs/ROADMAP.md).

La restricción de relaciones se aplica al módulo autenticado Proveedores. Un catálogo publicado sigue teniendo su ruta pública para Clientes; no constituye un catálogo privado exclusivamente B2B.
