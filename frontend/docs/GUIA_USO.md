# Guía de uso de la aplicación

Revisión: 2026-10-02. Alcance: comportamiento implementado; [limitaciones abiertas](../../backend/docs/LIMITACIONES.md).

## Manual de uso y ayuda de la ventana

Todos los módulos de sesión ofrecen `Documentación > Manual de uso` en el menú lateral; el catálogo de Clientes, que no dispone de ese lateral, ofrece el mismo acceso en su cabecera. El manual abre una ventana con un árbol de módulos y vistas a la izquierda y el apartado seleccionado a la derecha. Las entradas se generan de las rutas y plantillas Angular y se agrupan por tabla, formulario, malla, mapa, árbol, agenda, adjuntos, histórico o vista general. Cada apartado enumera los campos del formulario por grupo, las acciones de la ventana y, para las tablas, selección, filtros, columnas, anchos, paginación e importar/exportar cuando estén disponibles.

El botón fijo `Ayuda` abre en otra ventana el apartado correspondiente a la ruta y vista actual. En ese modo se oculta el árbol: se consulta solo esa explicación. Menú y ayuda utilizan los mismos apartados; `Volver` devuelve el foco a la ventana de origen sin perder su selección o edición. Si el navegador bloquea la nueva ventana, el manual se abre en la pestaña actual y `Volver` recupera la ruta de origen. La ayuda distingue también el histórico de la tabla común, las bajas y reactivaciones de Gestión de Empresas y Usuarios, los estados Configuración/Códigos QR/Vista previa de Gestión de Catálogo, los estados de la Bandeja de Entrada, la sesión de Caja, las capacidades de Recursos y las vistas de árbol, mapa, malla y agenda. El visor previo de documentación técnica mantiene su acceso independiente desde la pantalla de módulos.

Al cambiar rutas o plantillas, ejecutar `npm run manual:generar` desde `frontend/` y comprobar la actualización con `npm run manual:verificar`. La generación extrae controles y acciones visibles según la ruta y la vista; las reglas de campos y acciones compartidas se mantienen en el generador. La verificación rechaza apartados duplicados, encabezados incompletos, formularios sin campos, acciones sin explicación específica y marcas de Ayuda sin apartado. Las opciones sujetas a permisos, configuración o selección se indican como condicionales. Los formularios de movimiento se documentan únicamente en Gestión y el histórico no figura entre las vistas de Registro. En tablas HTML específicas se describen solo los controles presentes, sin atribuirles los filtros o la configuración de columnas de la tabla común.

## Acceso y empresa

1. Abrir http://localhost:4200/accesoLogin e iniciar sesión con las credenciales proporcionadas fuera de la documentación versionada.
2. Entrar en un módulo del panel. Disponibilidad empresarial y perfil determinan qué tarjetas se muestran.
3. Administrador: elegir la empresa en la cabecera antes de una operación concreta. “Todas” es ámbito global de consulta donde esté admitido; no sirve para abrir proveedores de una compradora indeterminada.
4. Jefe: opera su empresa. En Administración puede abrir Registro de Empresas para consultar, ver y modificar sus datos, y Gestión de Empresas para bajas, reactivaciones, histórico y adjuntos. No puede crear ni eliminar definitivamente empresas. Cliente: catálogo. Empleado: agenda. La API aplica comprobaciones adicionales.

Si no arranca, comprobar frontend y backend por separado en [OPERACION.md](../../backend/docs/OPERACION.md).

## Consultar y mantener registros

Registro contiene el CRUD. Seleccionar una fila para ver/modificar/eliminar cuando el módulo lo ofrezca. Gestión contiene bajas, reactivaciones, histórico y operaciones, conforme a DIRECTIVAS. Las limitaciones de un maestro no autorizan excepciones generales.

Las tablas sin mapa/malla inicial abren vacías: pulsar Consultar o escribir un filtro. Configurar columnas permite mostrar campos ocultos y cambiar orden. La preferencia es por usuario/empresa/tabla. [TABLAS.md](TABLAS.md).

Adjuntos permite incorporar documentos/imágenes y elegir imagen principal. Datos Identificación y Movimiento son informativos según contexto.

### Retorno después de modificar

Una actualización correcta devuelve a la vista desde la que se pulsó Modificar y refresca sus datos, conforme a [FE-DIR-059](DIRECTIVAS.md). Un error conserva la edición y los valores introducidos. No se cambia el destino de las altas ni se añaden acciones de modificación a Gestión.

Revisión de las 23 implementaciones de Registro, incluidas sus variantes de ruta, realizada el 2026-09-25 sobre la apertura, la respuesta correcta y el tratamiento del error:

| Registros | Origen de Modificar y retorno |
|---|---|
| Empresas, Usuarios, Perfiles, Parámetros, Módulos y Relaciones de Empresa | Tabla. Usuarios refresca mediante su consulta paginada. Parámetros comparte implementación entre módulos. |
| Áreas Organizativas y Personal de Área | Árbol o tabla, conservado en `vistaRetorno` al abrir la edición y usado al terminar. |
| Países, Provincias, Municipios, Códigos Postales y Vías | Tabla; comparten Catálogo Territorial. |
| Domicilios y Personas | Tabla. Las vistas de mapa de Gestión no ofrecen Modificar. |
| Representantes, Domicilios de Notificación y Domiciliaciones Bancarias | Tabla; comparten Complementos de Persona. |
| Productos, Componentes y Promociones | Tabla. Las vistas operativas de Gestión no incorporan Modificar. |
| Servicios y Tipos de Producto/Servicio | Tabla; los tipos comparten formulario y finalización. |
| Presupuestos, Pedidos, Albaranes y Facturas | Tabla; comparten Documentos de Venta, incluido el registro de pedidos del empleado. La malla de Gestión no ofrece Modificar. |
| Compras, Recursos y Cajas | Tabla. La comprobación de retorno no acredita por sí sola los procesos backend pendientes. |
| Avisos y Alertas | Tabla; misma implementación en los accesos administrativos y de empleados. |
| Mensajes internos | Conversación desde la que se abrió Modificar. Al guardar se actualiza el mensaje y se refresca la bandeja sin abandonar la conversación; un error mantiene el diálogo y el texto para reintentar. |

Verificación: revisión del código y de las condiciones de visibilidad de las acciones en todas estas pantallas; pruebas automatizadas de los orígenes árbol/tabla y del diálogo de mensajes. No equivale a una prueba visual ni a una escritura real en cada maestro.

## Registrar un proveedor y pedirle

1. En la empresa compradora, Administración > Registro > Relaciones de Empresa.
2. Insertar: elegir empresa suministradora, tipo Proveedor y fechas opcionales. Guardar crea la inversa Cliente.
3. Entrar en Proveedores y pulsar Registro > Pedidos. Una relación vigente abre el catálogo; varias permiten elegir.
4. Añadir artículos, abrir cesta y completar datos de contacto/entrega. Realizar pedido devuelve número y total.
5. El pedido queda en Ventas de la suministradora y se crea una compra vinculada en la compradora. Los cambios posteriores se revisan y aceptan expresamente desde Gestión de Pedidos de Compras.
6. Sin relación activa y vigente no se permite consultar ni pedir desde Proveedores. Si la relación se da de baja después de abrir, el envío se rechaza.
7. Baja/Reactivar están en Gestión de Relaciones. Eliminar en Registro borra también la inversa previa confirmación.

Pizzería y restaurante tienen ejemplos registrados con Proveedor Hostelero Central; no son identificadores universales ni garantía de una base recién instalada.

## Clientes

Clientes utiliza el catálogo de su empresa. El QR o enlace público permite el acceso sin sesión. Cesta y pedido son comunes con Proveedores. La diferencia es la autorización/empresa vendedora; un catálogo publicado conserva su acceso público. [CATALOGO.md](CATALOGO.md).

## Inventario

Productos › Gestión de Inventario muestra el stock de los productos y componentes con Control Stock, sus movimientos y las operaciones Entrada, Salida y Recuento con causa. En Registro, el stock se informa solo al dar de alta el artículo. Los pedidos de venta consumen productos y componentes (receta, factor de tamaño y extras) y se rechazan si falta stock; las recepciones de compra dan entrada. Detalle en [Gestión de Inventario](INVENTARIO.md).

## Mensajes internos

Los avisos y alertas con ubicación Mensajes aparecen como elementos informativos en la bandeja del botón Mensajes. Al abrirlos se marcan como leídos; no admiten respuesta. Los avisos de una ventana aparecen dentro de ella mientras estén vigentes y pueden ocultarse durante la visita actual. Empleados ofrece Avisos y Alertas para remitirlos al Jefe; el Jefe puede situarlos en la ventana inicial de Empleados o en los Mensajes del Administrador. Proveedores se identifica mediante la relación con una empresa y puede dirigirse al Administrador, al Jefe de una compradora relacionada o a su propio catálogo.

La cabecera permite Nuevo mensaje y Responder. Tipo Normal/Aviso/Alerta se fija al enviar. Abrir el hilo marca lectura.

Administrador: Administración > Registro > Mensajes permite modificar mensajes propios y eliminar conversaciones dadas de baja; la purga por fecha también está en Registro. Administración > Gestión > Gestión de Mensajes permite baja y reactivación. Cada baja afecta a todos los participantes. [MENSAJERIA_INTERNA.md](MENSAJERIA_INTERNA.md).

## Trabajo y agenda

Recursos registra Empleado/Maquinaria. Gestión permite operatividad y capacidades; los empleados disponen de agenda. Al entrar al módulo Empleados, el trabajador abre directamente Mi agenda; allí también ve los avisos dirigidos a la ventana inicial de Empleados. Administrador/Jefe pueden operar agendas autorizadas.

En el menú Registro de Empleados, «Registrar pedido» aparece como primera opción y abre el catálogo.

Al entrar en Empleados, el menú lateral muestra solo Gestión desplegado; Registro y Documentación permanecen cerrados hasta que se pulsen. Al abrir una ruta concreta, se despliega el grupo que contiene esa opción.

En Empleados, **Registro de ventas** muestra la tabla de los pedidos creados por el empleado. `Insertar` abre el catálogo para registrar un nuevo pedido; ese envío utiliza el endpoint autenticado y registra el alta con el usuario empleado, también si el pedido inicia un pago Bizum. `Modificar` y `Eliminar` actúan sobre sus propios pedidos, incluso si después los modifica el jefe. La modificación propaga los cambios a los documentos asociados y solicita la clave de modificación de cadena si está configurada. Eliminar cadena borra también los documentos asociados, previa confirmación. El catálogo se titula «Registro de ventas · Nuevo pedido». **Gestión de ventas** es una pantalla separada: muestra solo esos pedidos, incluidos los dados de baja, y ofrece consulta, baja, reactivación, histórico y adjuntos. No presenta Modificar, Eliminar ni la malla global. Avisos y Alertas continúa en Registro. Los pedidos anteriores que se crearon por el catálogo público sin autor empleado no se asignan retrospectivamente a ningún usuario.

En la agenda individual, Vista ofrece 1 día y 1 semana; Intervalo ofrece 5, 10, 15 y 30 minutos y 1 hora. Ambos selectores son independientes. La vista múltiple usa un selector de intervalo. La configuración de cada agenda guarda su intervalo visual; al volver a abrirla se aplica el valor elegido. Configuración global aplica el mismo intervalo y horario a todos los empleados incluidos.

Las tareas usan Pendiente, En curso y Finalizado; el pago es independiente. Revertir estado/pago requiere los controles de confirmación de la interfaz. No confundir el estado de tarea con el de reserva. [RECURSOS.md](RECURSOS.md).

## Caja y comunicaciones

Caja administra apertura/cierre y movimientos internos; no cobra por una pasarela bancaria. Comunicaciones gestiona entradas externas, identificación supervisada, conversaciones y respuestas configuradas. Los mensajes internos de cabecera son otro modelo. WhatsApp necesita credenciales y proveedor externo operativos.

## Errores habituales

- Sin proveedor: comprobar tipo, empresa, activa y fechas.
- Catálogo indisponible: comprobar publicación e imagen de empresa, además del acceso.
- Imagen ausente: comprobar Adjuntos y origen TIPO/REGISTRO.
- Sesión caducada: volver a iniciar sesión.
- Compras: para recibir o aceptar cambios debe seleccionarse una empresa concreta; compruebe la cantidad pendiente y la vinculación con el proveedor.

## Consulta de documentación

En la ventana Módulos, el botón Documentación abre una pestaña independiente. La columna izquierda organiza los documentos en General, Frontend y Backend; al elegir uno, su contenido aparece a la derecha. Los enlaces entre documentos incluidos también navegan dentro del visor. Volver cierra la pestaña y recupera la ventana de Módulos.

En Registro de Pedidos de Ventas, «Preparación desde» y «Preparación hasta» permiten pedir una fecha y franja horaria futura. Si se dejan vacías, se asigna el primer hueco disponible. Cada línea se planifica automáticamente en la agenda de un empleado capacitado; los servicios, como la instalación, se planifican al terminar la fabricación de los productos del pedido. Si no caben todas en la franja y horario laboral, el pedido no se guarda. Al registrar el pedido se generan también su albarán (si la empresa usa albaranes) y su factura. Estas fechas son independientes de la fecha documental. Compras no usa agendas internas para los pedidos a proveedores.

## Equiparación de Compras con Ventas

Compras utiliza el editor documental compartido con Ventas, adaptado a Proveedor. Ambos menús ordenan Pedidos, Albaranes, Facturas y Presupuestos y ofrecen sus cuatro pantallas de Gestión. El acceso antiguo /compras/compras redirige a Pedidos.

Las líneas de Compras pueden seleccionar un producto, un servicio o un componente propio; un componente recibido entra directamente en su stock y la recepción lo muestra como «Componente · nombre». Ventas no ofrece componentes sueltos (decisión del usuario según FE-DIR-061).

- **Registro:** consultar, insertar, ver, modificar y eliminar documentos o cadenas. Un único botón `Eliminar` abre el diálogo común para elegir entre el documento seleccionado y toda su cadena, seguido de una confirmación destructiva; en el registro de empleado solo se ofrece la cadena autorizada. Al actualizar se vuelve a la tabla de origen. Un documento vinculado al proveedor o con movimientos dependientes no se modifica de forma independiente.
- **Gestión:** consulta, histórico, Adjuntos, baja/reactivación, conversión de presupuesto a pedido y operaciones de recepción/facturación. No contiene Modificar ni Eliminar.
- **Recepción parcial:** seleccionar pedido, pulsar Recibir e indicar las cantidades de esta entrega. La aplicación impide superar lo pendiente y genera un albarán; el pedido queda PARCIAL o RECIBIDO. En cada línea de producto se puede elegir el producto o el componente propio que recibe el stock. Sin esa selección la recepción es documental; los servicios no generan stock. Nunca se interpreta el código de producto del proveedor como código propio.
- **Factura recibida:** desde Gestión de Albaranes o Facturas, seleccionar uno o varios albaranes del mismo proveedor, fecha y número real de su factura. No se genera factura al crear el pedido. Un albarán no puede incluirse dos veces ni duplicarse el número de factura de un mismo proveedor.
- **Cambios del proveedor:** desde Gestión de Pedidos, Revisar cambios del proveedor compara cantidades, precios, descuentos e IVA actuales con los propuestos. Solo Aceptar cambios actualiza la compra y deja histórico. Una revisión obsoleta obliga a consultar de nuevo. No se permite eliminar una línea recibida ni reducirla por debajo de lo recibido. Los albaranes y facturas existentes conservan sus importes.
- **Eliminación:** exclusiva de Registro; protege documentos relacionados fuera de la cadena y pedidos vinculados entre empresas. Eliminar una recepción revierte su entrada de stock y recalcula el pendiente; eliminar la factura libera sus albaranes. Si no hay stock para revertir, se rechaza toda la operación.

Se conservan los avisos comunes, foco y rojo suave en controles obligatorios pendientes. Adjuntos utiliza el parámetro COMPRAS / RUTA_DOCUMENTOS_COMPRAS, bajo la raíz documental configurada para la empresa. Debe configurarse si la empresa aún no dispone de esa ruta.

Las recomendaciones afirmativas del desarrollo actual están autorizadas (FE-DIR-063); solo las dudas funcionales importantes se consultan, de una en una. Los cambios en Ventas o Compras requieren consultar expresamente su aplicación equivalente en el otro módulo y esperar la decisión del usuario, según FE-DIR-061.

Para comunicaciones se utilizan Teléfono y Correo electrónico del apartado Datos Contacto de Empresa, sin campos adicionales (FE-DIR-065). Introducir el teléfono con prefijo internacional; para las pruebas de Meta corresponde al número de prueba receptor, no al móvil personal que envía los pedidos. Las credenciales y la conexión del proveedor deben completarse aparte.

La configuración de prueba de WhatsApp corresponde a Empresa 1. Las demás empresas tienen Teléfono y Correo electrónico vacíos y pueden configurarlos independientemente.

## Estado y pago de los documentos comerciales

En Ventas, un pedido nuevo, también si se planifica para otro día, se registra como `EMITIDO`. El estado del pedido se muestra como dato informativo: las tareas de los empleados lo llevan a `EN_CURSO` y `FINALIZADO`, y la entrega a domicilio puede llevarlo a `EN_REPARTO` y `ENTREGADO`. El pago se presenta aparte como `Pagado` y está deshabilitado en el formulario. `PAGADO` no es una opción de estado; los presupuestos, albaranes y facturas mantienen la edición documental de `BORRADOR` y `EMITIDO` según sus reglas. El catálogo puede mostrar estados transitorios de pago propios.

En Compras, el estado documental refleja su circuito de proveedor, recepción y facturación y permanece informativo en el editor. El pago se muestra por separado mediante los importes pagado y pendiente que conserva el documento de compra. La vista compartida no ofrece `PAGADO` como estado ni traslada a Compras los estados de tareas de empleados de Ventas. El usuario confirmó expresamente esta aplicación equivalente según FE-DIR-061.

## Consultar datos de proveedores

En Proveedores > Gestión > Gestión de proveedores se muestran las empresas con relación PROVEEDOR activa y vigente para la compradora seleccionada. Seleccionar una fila y pulsar Ver abre nombre comercial, razón social, NIF/CIF, actividad, teléfono, correo, web y domicilio fiscal, directamente desde Empresa. Volver conserva la tabla y sus filtros. Es una consulta de solo lectura; la modificación del maestro pertenece al Registro de la empresa propietaria.

## Bienvenida de Empleados

Empleados abre su resumen. El empleado ve tareas programadas hoy, pendientes acumuladas, en curso acumuladas y finalizadas de las programadas hoy. Las tarjetas abren la agenda; Pendientes y En curso incluyen una lista de todas las fechas. Las cinco tareas pendientes/en curso más próximas por fecha y las cinco próximas citas enlazan a su agenda y día. Sin agenda asignada se muestra ese estado.

Jefe y Administrador ven el resumen de la empresa: empleados activos, recursos operativos (empleados y maquinaria), tareas de hoy y pendientes acumuladas; desglose por tipo con activos, operativos y bajas, y carga diaria en tareas/minutos por agenda de empleado operativo. La barra compara minutos asignados entre agendas, no representa porcentaje de ocupación. El Administrador debe elegir empresa. Actualizar resumen vuelve a consultar; no hay sondeo automático.

Clientes mantiene su catálogo. Todos los demás módulos disponen de bienvenida con resumen; el usuario autorizó completar el conjunto sin detenerse por módulo y confirmó expresamente la equivalencia entre Ventas y Compras (FE-DIR-066 y FE-DIR-061).

## Bienvenida de Recursos

Recursos presenta cuatro indicadores: empleados activos, maquinaria activa, recursos operativos y recursos de baja. Se cuentan las versiones vigentes; un movimiento B es baja y no cuenta como activo ni operativo. Las tarjetas abren Gestión con el filtro correspondiente; Quitar filtro del resumen recupera la consulta habitual.

El desglose muestra activos, operativos y bajas por tipo. Las agendas distinguen empleados activos con y sin agenda creada, igual que Gestión de agendas; no certifican que el horario esté completo. Maquinaria y empleados de baja quedan fuera de este recuento. Los enlaces permiten acceder a Gestión de agendas. Se utilizan las consultas existentes, por empresa y permisos, sin crear agendas al entrar. Administrador requiere empresa seleccionada; Jefe consulta su empresa. Actualización manual, sin sondeo automático.

Las bienvenidas de Empleados y Recursos comienzan directamente con los indicadores, sin título ni barra superior. Actualizar resumen aparece al pie, junto a la hora de actualización, y permanece disponible para reintentar tras un error. Los accesos a otras pantallas permanecen en el menú y en los indicadores y enlaces del contenido.

## Bienvenidas del resto de módulos

Todas conservan la presentación compacta aprobada: hasta cuatro indicadores, dos bloques de hasta cinco filas, sin título superior y con Actualizar resumen junto a la hora al pie. Las consultas son de solo lectura y se actualizan manualmente. Un fallo utiliza los diálogos comunes, no se sustituye por contadores cero y permite reintentar. El Administrador selecciona empresa; el Jefe consulta la propia, sin enlaces a operaciones exclusivas del Administrador.

| Módulo | Indicadores | Bloques |
| --- | --- | --- |
| Administración | Usuarios activos/inactivos, áreas activas/principales | Últimos cambios de usuarios, organización y relaciones de empresa |
| Territorio | Domicilios activos, con coordenadas, municipios representados, bajas | Ubicación por completar y últimos movimientos |
| Personas | Activas, físicas, jurídicas, bajas | Sin teléfono ni correo y últimos movimientos |
| Productos | Activos, visibles, stock bajo/agotado, bajas | Stock a revisar y últimos movimientos |
| Servicios | Activos, visibles, tipos utilizados, bajas | Últimos movimientos y servicios fuera del catálogo |
| Ventas y Compras | Presupuestos, pedidos por tramitar, albaranes, facturas | Pedidos por tramitar y últimas facturas, adaptando Cliente/Proveedor |
| Comunicaciones | Entrada por vincular, revisión pendiente, conversaciones, contactos sin identificar | Pendiente de atender y últimas conversaciones no pendientes de revisión |
| Proveedores | Vinculados, con teléfono, con correo, con domicilio fiscal | Contacto por completar y accesos a datos/pedidos |
| Caja | Cajas activas, sesiones abiertas/cerradas, cierres con diferencia | Sesiones abiertas y últimos cierres |

Pendientes se ordenan por fecha ascendente; el resto por fecha descendente, antes de tomar las cinco filas (FE-DIR-068). Para movimientos y datos por completar se usa fecha de movimiento; para documentos, fecha documental; para caja, apertura/cierre; para mensajes, recepción. Una fecha inexistente queda al final conservando su orden original. Proveedores no expone fecha en la ficha consultable: no se inventa antigüedad. En Ventas y Compras, las tarjetas abren la tabla con el conjunto contabilizado: pedidos activos por tramitar (antiguos primero) o documentos activos para presupuestos, albaranes y facturas (recientes primero). Las filas de pedidos y últimas facturas abren el documento concreto en modo Ver, identificado por empresa e id y consultado de nuevo mediante la API autorizada. Se evita la entrada automática a malla en estos accesos. Quitar filtro del resumen recupera el conjunto normal; Volver regresa a la bienvenida. Si el documento ya no está disponible se avisa sin abrir otro registro. En los demás módulos, los enlaces genéricos de estos bloques abren la consulta del apartado indicado.

En recursos versionados se cuenta únicamente la versión vigente y se distingue movimiento B de activo operativo. Stock bajo incluye stock igual al mínimo, solo en productos activos con control de stock. Sin coordenadas significa coordenadas ausentes o ambas a cero. Los indicadores se refieren al conjunto actual, no solo al día de hoy. Las tarjetas de documentos cuentan registros activos; pedidos por tramitar utiliza BORRADOR, EMITIDO, PENDIENTE, PARCIAL, EN_CURSO y CONFIRMADO: es estado documental, no una deducción de entrega física, cobro o pago. Caja informa de cierres con diferencia positiva o negativa, sin asumir que estén pendientes de conciliar.

Ventas consulta primero su configuración documental y omite tarjetas y peticiones de Presupuestos o Albaranes cuando están deshabilitados, igual que el menú. Compras utiliza su configuración equivalente vigente. No se representa un tipo deshabilitado como cero registros.

Administración añade un bloque Relaciones de empresa con las cinco relaciones de movimiento más reciente de la empresa consultada. Muestra nombre de la empresa relacionada, tipo Cliente/Proveedor y estado Activa/De baja, con enlace a Gestión de Relaciones de Empresa. Conserva los indicadores y bloques de usuarios y áreas. El estado Activa refleja el registro; las fechas de vigencia se consultan en Gestión.

## Abrir el PDF de documentos comerciales

En Registro y Gestión de Ventas y Compras, seleccionar un presupuesto, pedido, albarán o factura guardado, o abrirlo con Ver, ofrece el botón `Imprimir` con icono de impresora. El documento incluye empresa, cliente/proveedor, fecha, número, estado, conceptos, cantidades, precios, descuentos, IVA, importes, totales y observaciones. El documento largo se pagina automáticamente. En edición, inserción e histórico esta acción no aparece. Esta primera aplicación no incluye el registro propio del módulo Empleados.

Aunque el botón se llama `Imprimir`, abre el PDF en el visor del navegador, desde donde se puede descargar. No añade una orden automática de impresión al archivo ni abre el diálogo de impresión. Si el navegador bloquea la ventana, se muestra el aviso común. Los errores cierran la ventana provisional y permiten reintentar. No se guarda ni modifica ningún registro al generar el documento.

Compras muestra Registro de presupuesto/pedido/albarán/factura de compra, el número interno y, cuando existe, el número del proveedor. Es una copia de los datos registrados; el documento original del proveedor se gestiona por Adjuntos. Los importes proceden del registro guardado; los datos identificativos y de contacto proceden de los maestros actuales, por lo que esta generación no constituye un archivo histórico inmutable de la emisión. Se distingue borrador, factura simplificada y documento de baja.
