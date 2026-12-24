# Tablas configurables

Revisión documental: 2026-09-15. Describe el árbol de trabajo actual.

## Vista inicial y carga de datos

- Una pantalla con Malla abre la Malla como vista predeterminada y carga sus datos automáticamente.
- Si no dispone de Malla pero sí de Mapa, abre el Mapa y carga sus datos automáticamente.
- Si no dispone de Malla ni Mapa, abre la Tabla vacía. Los registros solo se solicitan al pulsar `Consultar`.
- Incorporar posteriormente una Malla o un Mapa a un Registro o Gestión convierte esa vista en la predeterminada.
- Desde una Malla o un Mapa, la primera pulsación de `Consultar` cambia a una Tabla vacía; una segunda pulsación carga todos los registros.
- Escribir un filtro en una Tabla vacía solicita los datos y muestra directamente las coincidencias, conservando el filtro introducido. En tablas con consulta remota, la petición se retrasa brevemente para agrupar la escritura.

El componente compartido `tabla` permite que cada usuario elija el orden y la visibilidad de las columnas. La preferencia se guarda por empresa, usuario y clave de tabla mediante `/configuraciones-tabla`.

Las tablas principales identifican el contexto en su título: `TABLA DE REGISTRO DE <objeto>` o `TABLA DE GESTIÓN DE <objeto>`. Las pantallas que comparten componente cambian el título con el modo activo. Los históricos y las tablas auxiliares utilizan títulos descriptivos propios. Esta convención se recoge en FE-DIR-069.

El aviso para consultar movimientos de baja no aparece por la mera presencia de `Tipo Movimiento`: cada pantalla de Gestión que lo necesita lo activa con `mostrarAvisoBajas`. La tabla permite desactivar la consulta de bajas por filtro con `consultarBajas="false"`, como hace Registro de Avisos y Alertas; de este modo un filtro por `B` tampoco muestra bajas en Registro.

## Exportar

Todas las tablas de la aplicación muestran el botón `Exportar` en su barra. Descarga una hoja de cálculo CSV (separador `;`, UTF-8 con BOM, que Excel abre directamente) con las columnas visibles en el orden configurado, sus títulos de cabecera y los registros que superan los filtros actuales. El fichero toma el nombre del título de la tabla. Una tabla concreta solo puede ocultar el botón con `[permitirExportar]="false"`; las pantallas no definen exportaciones propias. Directiva FE-DIR-075.

## Visibilidad predeterminada

Las siguientes columnas técnicas comienzan ocultas en todas las tablas:

- Id Empresa (`empId` y el antiguo `cliId`).
- Tipo Movimiento (campos terminados en `TipMov`).
- Causa Movimiento (campos terminados en `CauMov`).
- Id Histórico (campos terminados en `IdHis`, comportamiento ya existente).

Oculta no significa eliminada: todas permanecen en `Configurar tabla` y el usuario puede activarlas. Al guardar, su elección personal prevalece en las aperturas posteriores.

La migración `20260908_columnas_movimiento_ocultas.sql` aplica una vez el nuevo valor predeterminado a las configuraciones que ya estaban guardadas. No se aplica repetidamente, por lo que no revierte las decisiones posteriores del usuario.

## Campos y tamaño

Cada consumidor declara todos los campos funcionales, aunque algunos comiencen ocultos. Las relaciones muestran descripciones cuando están disponibles. La cabecera permite arrastrar el borde de una columna para ajustar su ancho, con mínimo de 80 píxeles. Los anchos se mantienen en el estado de la instancia del componente; la preferencia persistida descrita arriba corresponde al orden y visibilidad, no garantiza persistencia de anchos.
