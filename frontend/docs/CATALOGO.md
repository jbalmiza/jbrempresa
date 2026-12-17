# Experiencia de catálogo

En Registro de Tipos de Producto, al crear un tipo se crea automáticamente su producto Base activo y visible en el catálogo, con precio inicial de 10 €. Sus componentes se completan desde Registro de Productos. Si el tipo aún no tiene imagen, la tarjeta usa la imagen predeterminada. Al eliminar el tipo, el diálogo indica que también se eliminará su Base. Si hay otros productos asociados, la eliminación se bloquea y se muestra el motivo. La Pizza base ya configurada conserva su precio y promoción.

Revisión: 2026-09-15. Fuente: [CatalogoPublico](../src/app/pages/catalogoPublico/catalogoPublico.ts) y [rutas](RUTAS.md).

## Dónde se abre

- Clientes: catálogo de la empresa de sesión.
- Proveedores: catálogo de empresas proveedoras relacionadas; con uno se abre directamente y con varios se selecciona. Sin relaciones se muestra un diálogo.
- /catalogo/:token: acceso público por alias/token o QR.
- Productos > Gestión > Gestión de Catálogo y Servicios > Gestión > Gestión de Catálogo: configuración interna.

En red local el backend se resuelve desde el host del navegador y el puerto 8080. Para acceso externo deben publicarse correctamente ambos servicios; localhost del móvil no apunta al ordenador.

## Presentación y cesta

### Precios por tamaño

Todos los productos permiten configurar Porción, Media, Entera, Pequeña, Mediana, Grande y XL desde Registro de Productos, en el componente común `PreciosTamanosProducto`. Son importes finales con IVA incluido, mayores que cero y con un máximo de dos decimales; el campo vacío indica que esa opción no se ofrece. Gestión e histórico los muestran solo para consulta. Los siete campos están declarados en las tablas y disponibles en la configuración de columnas.

Cuando hay tamaños con precio, la tarjeta mantiene una sola imagen y muestra el precio mínimo, precedido de «Desde» si hay varias opciones. El botón Elegir abre el selector del sistema común de diálogos; únicamente contiene los tamaños con precio. Elegir uno añade una unidad, y cancelar no modifica la cesta. El botón + vuelve a permitir elegir; el botón − de la tarjeta abre la cesta para que se reduzca el tamaño deseado sin ambigüedad.

La cesta distingue producto, tamaño y personalización. Conserva la etiqueta y calcula totales y promociones con el precio seleccionado. El pedido envía `tamano` como código, nunca como importe fiable; el backend valida y calcula el precio vigente. Sin tamaños configurados, se mantiene el precio general y la acción Añadir. Si existe algún tamaño, no es obligatorio informar además el precio general de venta.

Campos: `proPrePorcion`, `proPreMedia`, `proPreEntera`, `proPrePequena`, `proPreMediana`, `proPreGrande`, `proPreXl`. Contrato y conservación del tamaño en el pedido: [Catálogo backend](../../backend/docs/CATALOGO.md).

Los días de `Datos Disponibilidad` del producto determinan si se publica hoy en el catálogo. El servidor vuelve a comprobar la disponibilidad al confirmar el pedido, también cuando procede del catálogo de un proveedor. El día se calcula en horario de España peninsular.

### Validación de Registro de Productos

Los campos obligatorios llevan asterisco y validadores de formulario, incluidos IVA Compra e IVA Venta (cero es un valor válido). Stock Actual es obligatorio cuando Control Stock está marcado y admite enteros desde cero; solo se informa en Insertar y después se gestiona desde [Gestión de Inventario](INVENTARIO.md). Antes de guardar se comprueban estos requisitos, los importes y la duración. El diálogo identifica los campos que faltan o el valor incorrecto; los controles inválidos se resaltan y se desplaza el foco al primero. Los errores del servidor se muestran mediante el mensaje de la API en el diálogo común, tanto al insertar como al actualizar, para conservar el motivo del rechazo.

El componente es común, con adaptación móvil. Muestra empresa/imagen, tipos de producto/servicio, imágenes, nombre, descripción, precio final, distintivos Novedad/Oferta/Outlet y agotado. Los tipos de servicio tienen diferenciación visual. Avisos y alertas aparecen antes de las categorías y pueden ocultarse durante la visita.

En la empresa 1, los nuevos tipos Ensaladas, Guarniciones, Kebabs, Pollos asados, Raciones y Sándwiches muestran fotografías del mismo estilo que Bocadillos, Hamburguesas y Pizzas. Cada tarjeta toma la imagen principal del tipo a través del origen `TIPO`; la selección y gestión posterior de una imagen principal se realiza desde Adjuntos.

Añadir/quitar distingue tipo, identificador y tamaño; Producto y Servicio pueden compartir número. La cesta contiene cantidades y observaciones. Se solicitan nombre/teléfono, correo opcional, dirección para domicilio y observaciones de pedido. El envío bloquea su botón hasta responder. Las validaciones y errores utilizan el diálogo común.

En Proveedores, cambiar de empresa suministradora descarta la cesta y cancela suscripciones previas. No garantiza cancelar un pedido ya recibido por el servidor. Las imágenes se descargan con la directiva genérica imagenHttp y las cabeceras comunes.

## Confirmación y modalidades

EN_POSICION procede de un QR de ubicación. DOMICILIO requiere habilitación y dirección. La confirmación actual muestra número e importe. Cerrar desde proveedor vuelve a módulos; en catálogo público intenta cerrar la ventana y recuperar el foco de su apertura. Un navegador puede impedir cerrar una pestaña abierta manualmente.

Comprobante descargable, repetir pedido y estimación completa son pendientes, no acciones actualmente garantizadas.

## Gestión e imágenes

Configuración de publicación/domicilio, alias, posiciones, QR y vista previa están en Gestión de Catálogo. Las imágenes de registros se gestionan exclusivamente con Adjuntos. IMAGEN_CATALOGO_ORIGEN permite TIPO o REGISTRO por módulo; la imagen principal procede de esa elección. Las nuevas altas mantienen Visible en catálogo según sus formularios.

La norma de creación visual está en DIRECTIVAS. Formatos y límites de servidor en [FICHEROS_IMAGENES.md](../../backend/docs/FICHEROS_IMAGENES.md).

## Qué genera el pedido

El catálogo vende en la empresa mostrada. En Proveedores es la suministradora: el sistema crea también una compra vinculada en la empresa compradora. Los cambios posteriores requieren aceptación desde Gestión de Pedidos de Compras. [Contrato backend](../../backend/docs/CATALOGO.md), [relaciones](RELACIONES_EMPRESA.md), [guía de uso](GUIA_USO.md) y [limitaciones](../../backend/docs/LIMITACIONES.md).

## Promociones
La navegación coloca Promociones después de las categorías de productos y antes de las categorías de servicios. Solo aparece cuando la API devuelve promociones publicables.

## Accion Anadir

Los botones Añadir y Elegir conservan el texto en una sola línea y centran el icono. «Desde» aparece encima del importe para no ensanchar el bloque de precio ni desplazar el botón. El pie permite pasar la acción a otra línea cuando la tarjeta no tiene espacio suficiente y la mantiene alineada a la derecha; también se aplica al contador de cantidades. En móvil se reduce el ancho del botón y puede ocultarse el icono para preservar el espacio del precio.

Los botones usan una altura compacta de 34 px, ancho mínimo de 88 px, relleno lateral de 8 px e icono de 20 px. En pantallas de hasta 390 px, el ancho mínimo baja a 72 px y se oculta el icono.

## Orden y personalizacion por producto
- Orden en catalogo prioriza los productos con valor informado dentro de cada tipo. Los productos sin valor mantienen la ordenacion anterior.
- Maximo componentes anadidos limita exclusivamente componentes que no forman parte de la composicion base.
- La interfaz avisa al alcanzar el limite y el backend vuelve a validarlo.
- Adicionales incluidos indica cuántos componentes nuevos entran en el precio anunciado; el resto conserva el suplemento configurado en el maestro. El catálogo muestra esta condición en Personalizar y descuenta los ingredientes incluidos del cálculo de cesta y promociones. El servidor recalcula la misma tarifa al confirmar.
- En la carta de Pizzería La Esquina, Pizza XL incluye cuatro ingredientes nuevos, A su gusto hasta cinco, Chapata Pizza hasta tres y Pizza base hasta dos. Son productos independientes. Los tamaños Media y Entera de pollo y guarniciones se eligen sin sobrecargar la tarjeta.

## Gestión de devoluciones Bizum

Al seleccionar un cobro en Ventas > Gestión de Ventas > Pagos Bizum se muestran cobrado, devuelto, comprometido y disponible, además de la tabla configurable de devoluciones. El jefe o administrador autorizado puede preparar una devolución con importe y motivo; los campos inválidos se resaltan y reciben el foco. La preparación no mueve dinero. Una solicitud preparada puede cancelarse o enviarse a Redsys de pruebas cuando la empresa tenga credenciales de pruebas y coincidan con el comercio del cobro original. Antes de enviar se pide confirmación con importe y pedido. No hay botón de envío a producción.

Los estados inciertos y cobros tardíos requieren contraste en el portal bancario; el botón de envío no repite una solicitud incierta. La pantalla solo reconcilia el libro local de operaciones; el extracto bancario externo y los ajustes de factura quedan pendientes. Las devoluciones al cliente no tienen un equivalente directo en Compras: pagar a un proveedor sigue un circuito financiero distinto.

## Pago Bizum

Cuando la empresa tiene Bizum disponible aparece una casilla «Pagar con Bizum» en el catálogo público. Si el pago es obligatorio, se selecciona sin permitir desmarcarlo. La cesta envía una clave de intento reutilizable para no duplicar pedidos en un reintento y presenta el formulario bancario firmado por el backend. La página `/pago/bizum/:token` consulta el resultado en el servidor, permite cancelar mientras está pendiente y muestra de forma diferenciada un cobro que requiere revisión. El retorno del navegador nunca se interpreta como confirmación. Ventas > Gestión > Pagos Bizum muestra operaciones de la empresa en tabla configurable. Compras no recibe esta opción, ya que aquí la empresa cobra a su cliente, no paga al proveedor.
