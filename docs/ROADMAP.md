# Hoja de ruta

Estado: objetivos pendientes; no describe funciones disponibles. Revisión: 2026-09-24.

La funcionalidad existente se consulta en [Módulos](../backend/docs/MODULOS.md). Las diferencias comprobadas se mantienen en [Limitaciones](../backend/docs/LIMITACIONES.md).

## Prioridades funcionales conocidas

- Completar los procesos que figuran como limitaciones verificadas, especialmente Compras y las diferencias históricas pendientes.
- Completar pagos externos y conciliación; la marca interna de pago no acredita un cargo bancario.
- Evolucionar la planificación combinada de recursos y la replanificación de trabajo.
- Incorporar automatización supervisada únicamente con permisos, trazabilidad y límites definidos.

## Preparación antes de producción

- Migraciones reproducibles y controladas.
- Copia y restauración ensayadas de base de datos y adjuntos.
- Revisión completa de autorización y aislamiento por empresa.
- Observabilidad, gestión de incidentes y protección frente a abuso.
- Pruebas integrales de procesos, importes, concurrencia y permisos.
- Política de privacidad, conservación y eliminación de datos.

La hoja de ruta no fija fechas ni autoriza por sí misma un desarrollo.