# Datos de demostración

Revisión: 2026-12-24. Todos los datos de la base local son de prueba (AGENTS.md, BE-DIR-004). Este documento describe las empresas preparadas para demostrar funcionalidades y cómo regenerarlas.

## Empresas

| Id | Empresa | Sector | Uso principal en demo |
|---|---|---|---|
| 1 | Pizzeria La Esquina | Restauración | Carta, catálogo público, promociones, malla de mesas, agenda de cocina y reparto. |
| 2 | Taller Bosco de coches | Taller | Productos y servicios de taller. |
| 3 | Restaurante Cándida | Restauración | Carta extensa con stock de productos. |
| 4 | Proveedor Hostelero Central | Distribución | Catálogo de Proveedores, pedidos entre empresas y compras vinculadas. |
| 5 | Rogovent | Cerramientos de aluminio y PVC | Presupuestos, pedidos, facturas, agendas de fabricación e instalación e inventario con recetas de componentes. |

Cada empresa dispone de `jefeN` y `empleadoN`, y de un usuario `recursoN` por cada recurso Empleado, creados por `PerfilesIniciales` al arrancar. Las contraseñas de prueba se mantienen en el fichero local no versionado `CREDENCIALES_USUARIOS.md`.

## Rogovent

- **Empresa:** Rogovent Cerramientos, S.L., con domicilio fiscal en San Ginés (Murcia), logotipo vectorial y catálogo publicado con el alias `rogovent`. Presupuestos y albaranes están habilitados y la factura automática es normal.
- **Plantilla y agendas:**
  - Taller de aluminio y Taller de PVC: de lunes a viernes, de 7:00 a 15:00.
  - Montaje e instalación: de lunes a viernes de 8:00 a 16:00, y sábados de 9:00 a 13:00.
  - Persianas y mosquiteras: de lunes a viernes, de 9:00 a 17:00.
  - Festivos del 25/12, el 1/1 y el 6/1 como excepciones de agenda.
  - Cada empleado tiene capacidades por tipo de producto o servicio.
- **Catálogo:**
  - Tipos de producto Ventanas, Puertas, Cerramientos, Persianas y Mosquiteras, con su producto Base.
  - 16 productos con precios por tamaño (Pequeña, Mediana, Grande), duración de fabricación y receta.
  - 6 servicios: medición, instalación, montaje, retirada y reparación.
  - Imágenes vectoriales en `data/imagenes/empresa-5`, registradas como Adjunto principal.
- **Inventario:**
  - 18 componentes con control de stock (perfiles, vidrios, herrajes, juntas, lamas, motores, malla…).
  - Tres de ellos se pueden añadir como extra: vidrio bajo emisivo, vidrio de seguridad y cerradura multipunto.
  - Dos productos con stock propio: mosquitera enrollable y kit de mantenimiento.
  - Movimientos de stock inicial, consumo de pedidos, entrada sin documento, rotura, recuento y consumo interno.
- **Ventas:**
  - 8 clientes, físicos y jurídicos, con domicilio.
  - 5 presupuestos, de los que 2 se han convertido en pedido.
  - 10 pedidos, cada uno con su albarán y su factura automáticos (cadena PED → ALB → FAC).
  - Los pedidos generan tareas en las agendas mediante la asignación automática; la instalación y el montaje se planifican después de la fabricación. Dos pedidos están finalizados (uno pagado), uno está en curso hoy y el resto quedan pendientes, uno de ellos en una franja futura solicitada.

## Regenerar Rogovent

Desde la raíz del repositorio, con PostgreSQL y las variables de entorno del backend disponibles:

1. Aplicar `backend/database/migrations/20261224_empresa_rogovent.sql` (empresa, domicilios, parámetros y módulos).
2. Reiniciar el backend para que se creen los perfiles y los usuarios `jefe5` y `empleado5`.
3. Generar las imágenes: `node backend/database/demo/generar-imagenes-rogovent.mjs data/imagenes/empresa-5/demo`. Requiere Chrome.
4. Cargar los datos mediante la API: `node backend/database/demo/cargar-demo-rogovent.mjs`.
5. Aplicar `backend/database/demo/ajustar-fechas-demo-rogovent.sql`. La asignación siempre planifica hacia el futuro; este script sitúa en fechas reales el trabajo terminado y el que está en curso.
6. Reiniciar el backend para que se creen los usuarios `recursoN` de los empleados nuevos.

Para repetir la carga, ejecutar antes `backend/database/demo/limpiar-demo-rogovent.sql`. Conserva la empresa, sus parámetros, perfiles y usuarios base. Las fechas de los documentos son relativas al día de la carga.
