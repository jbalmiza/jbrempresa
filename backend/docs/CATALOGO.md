# Catálogo, imágenes y pedidos

Revisión: 2026-09-15. Fuentes: [CatalogoService](../src/main/java/com/jbrempresa/backend/service/CatalogoService.java), [CatalogoController](../src/main/java/com/jbrempresa/backend/controller/CatalogoController.java), [CatalogoDtos](../src/main/java/com/jbrempresa/backend/dto/ventas/CatalogoDtos.java).

## Accesos

| Acceso | Empresa y autorización |
|---|---|
| /catalogo/publico/{token} | Token general, alias o posición resuelven empresa; catálogo publicado. |
| /catalogo/proveedores/{id} | JWT, permiso PROVEEDORES y relación activa/vigente de compradora a proveedora. No devuelve token público. |
| /catalogo/gestion/* | Configuración en la empresa efectiva del contexto autenticado. |

El módulo Clientes obtiene la configuración de su empresa y usa el catálogo público. Proveedores mantiene consulta, pedido e imágenes en endpoints autenticados. Las rutas públicas existentes permanecen públicas.

## Configuración e imágenes

CATALOGO_PUBLICADO, CATALOGO_DOMICILIO, CATALOGO_TOKEN_GENERAL y CATALOGO_ALIAS se guardan en PRODUCTOS. Publicar requiere imagen de empresa. Las posiciones tienen token regenerable y ubicación/fila/columna.

RUTA_IMAGENES se configura por módulo apuntando al directorio común empresarial; ImagenService añade empresa-{id}/tipo. IMAGEN_CATALOGO_ORIGEN selecciona TIPO o REGISTRO para Productos y Servicios. [Adjuntos e imágenes](FICHEROS_IMAGENES.md).

El catálogo muestra registros activos, visibles y no de baja, con avisos vigentes, precios, distintivos y agotado cuando controla stock. No expone rutas físicas. Las URLs de imagen se construyen para el contexto público o protegido correspondiente.

## Pedido común

### Producto Base automático por tipo

El alta de un tipo `PRODUCTO` crea en la misma transacción un producto activo denominado con el singular del tipo y el sufijo «Base» (por ejemplo, `PIZZAS` → `Pizza Base`). Se vincula mediante `tipos_articulo.tia_pro_base_id`. Nace con precio de venta y final de 10 €, orden de catálogo 1 (`pro_ord_cat=1`), coste e IVA iniciales a cero, sin control de stock y sin componentes; el usuario configura después su composición y demás datos en Registro de Productos. Nace oculto en el catálogo (`pro_vis_cat=false`) hasta que el usuario lo configure y decida publicarlo desde Registro de Productos o Gestión de Catálogo. La migración `database/migrations/20261231_bases_ocultas_y_compra_componentes.sql` ocultó las Bases existentes salvo la Pizza base de la empresa 1, que forma parte de su carta y de una promoción. El tipo `SERVICIO` no crea producto.

Al renombrar el tipo se actualizan el tipo y el nombre automático de su Base; si existen otros productos del tipo, primero hay que reasignarlos. Eliminar un tipo de producto elimina su Base y sus componentes de forma transaccional, y se rechaza si quedan otros productos de ese tipo. Se puede volver a registrar un tipo previamente eliminado: se reactiva el tipo y se crea una Base nueva. La migración `database/migrations/20260928_productos_base_por_tipo.sql` vinculó la Pizza base existente de la empresa 1 sin cambiar su precio de 8,50 €, disponibilidad ni promoción, y creó las 23 Bases restantes con 10 €. El identificador nuevo de Producto se obtiene globalmente para evitar colisiones entre empresas.

Las descripciones de 30 artículos de la carta de la empresa 1 y 23 productos Base se completaron con `database/migrations/20260928_descripciones_carta_y_bases.sql`. Bacon y Pepperoni muestran sus ingredientes registrados; donde el folleto no detalla ingredientes, el texto se limita a lo indicado por el nombre. La Pizza base de la promoción conserva su descripción propia. No quedan productos activos y visibles con descripción vacía en las cuatro empresas.

### Precios por tamaño de producto

Cada versión de Producto dispone de siete precios finales opcionales con IVA: `proPrePorcion`, `proPreMedia`, `proPreEntera`, `proPrePequena`, `proPreMediana`, `proPreGrande` y `proPreXl`. Corresponden a Porción, Media, Entera, Pequeña, Mediana, Grande y XL. Se guardan como `NUMERIC(14,2)` en `pro_pre_porcion`, `pro_pre_media`, `pro_pre_entera`, `pro_pre_pequena`, `pro_pre_mediana`, `pro_pre_grande` y `pro_pre_xl`. `NULL` significa que la opción no se ofrece; cero, negativos e importes con más de dos decimales se rechazan al guardar. La capacidad está disponible para todas las empresas. No se asignan precios de tamaño automáticamente a los datos existentes.

`ProductoPublico.tamanos` devuelve exclusivamente opciones disponibles `{codigo,nombre,precio}` en el orden indicado, con códigos `PORCION`, `MEDIA`, `ENTERA`, `PEQUENA`, `MEDIANA`, `GRANDE`, `XL`. Su `precio` es el mínimo de esas opciones o el precio general cuando no hay tamaños. Los servicios devuelven la lista vacía.

`LineaPedido.tamano` identifica la opción elegida. Es obligatorio cuando el producto tiene tamaños y se rechaza si no está disponible; sin tamaños debe omitirse o ser `null`. Los servicios no admiten tamaño. `PreciosTamanoProducto` centraliza validación, publicación y resolución del importe. El servidor usa la tarifa vigente de la empresa vendedora tanto para promociones como para desglosar IVA y calcular totales; no confía en importes del cliente. Los suplementos de componentes se suman al precio elegido.

El detalle conserva el tamaño en `dvdNom` (por ejemplo, «Pizza · Grande») y el importe aplicado en los campos monetarios existentes. La factura derivada copia estos datos; cambiar después las tarifas del producto no modifica los documentos ya creados. Cada unidad elegida descuenta una unidad de stock con el criterio vigente del producto, sin conversiones fraccionarias por tamaño.

Migraciones: `database/migrations/20260925_precios_tamanos_producto.sql` y `database/migrations/20260928_precios_tamanos_entera_xl.sql`; añaden columnas opcionales sin rellenar tarifas. Reiniciar el backend tras compilar para cargar los nuevos campos y contrato.

Los días de `proDisLun` a `proDisDom` limitan la publicación del producto en el catálogo al día actual de `Europe/Madrid`. Al confirmar cualquier pedido de catálogo se comprueba de nuevo el día; se rechaza una cesta abierta antes del cambio de día si el producto ya no está disponible. Los valores `NULL` de datos antiguos se tratan como disponibles.

1. Verificar publicación y modalidad: EN_POSICION requiere posición; DOMICILIO exige habilitación y dirección.
2. Validar nombre/teléfono, contenido de líneas y cantidades; correo opcional.
3. Reutilizar Persona si todos los contactos aportados coinciden; de otro modo crear una ficha mínima incompleta.
4. Crear PED EMITIDO, origen CATALOGO, no pagado, en la empresa que vende.
5. Resolver artículos e importes en servidor. Precio final por cantidad determina el total; base e IVA se derivan.
6. Guardar observaciones y detalles con su tamaño y componentes elegidos, sincronizar el consumo de inventario (producto, receta con factor de tamaño y extras; se rechaza sin stock suficiente), llamar a asignación y factura automática; sincronizar malla cuando hay posición.
7. Devolver numero, total, modalidad y ubicacion.

Al pedir a un proveedor, CatalogoProveedorService identifica la compradora y crea mediante CompraProveedorService una compra vinculada al pedido de la suministradora, en la misma transacción. Los datos de contacto crean/reutilizan una Persona en la proveedora. Los cambios posteriores se proponen a la compradora para su aceptación; véase [Compras](MODULOS.md#equiparación-de-compras-con-ventas).

## API

El [inventario](API_INVENTARIO.md) recoge configuración, posiciones/QR, imágenes y pedidos. /catalogo/gestion/pago devuelve la configuración, mientras `/catalogo/publico/{token}/pedidos/bizum` reserva el pedido y genera la redirección firmada Redsys; `/webhooks/redsys/bizum` confirma el cobro. /catalogo/proveedores lista proveedores accesibles. Relación, estado y fechas se vuelven a validar al pedir.

Baja/eliminación de pedido y su cadena siguen el servicio documental, incluida la devolución del consumo de inventario y la retirada de tareas/reservas. No son operaciones del catálogo público.

## Límites

### Carta de Pizzería La Esquina (empresa 1)

La carga `database/migrations/20260928_carta_la_esquina.sql` sustituye el catálogo de prueba de la empresa 1 por los artículos y precios de las dos fotografías del folleto aportado el 28-09-2026. Incluye hamburguesas, ensaladas y salsas, pollo asado, guarniciones, raciones, kebabs, bocadillos, pizzas y sándwiches. La Pizza XL es un producto independiente, disponible los sábados; el pollo asado se ofrece los domingos con precios Media 6 € y Entera 10 €. Las guarniciones con dos importes emplean los mismos tamaños. La indicación «por encargo» no se automatiza por decisión del usuario.

`pro_cmp_adi_incl` indica cuántos componentes adicionales están incluidos en el precio final de un producto, con máximo `pro_max_cmp_adi`. Es opcional y no altera las tarifas antiguas. El servidor no aplica el suplemento de los primeros componentes nuevos dentro de ese cupo; valida las cifras del producto y calcula promociones y pedido con el precio resultante. En esta carta, Pizza XL incluye cuatro, A su gusto cinco, Chapata Pizza tres y Pizza base dos. Esta inclusión fue confirmada por el usuario.

La Pizza base de 8,50 € se conserva como producto operativo, visible solo los jueves, para la promoción de dos pizzas con dos ingredientes adicionales cada una por 16 €. Los ingredientes nombrados por el folleto se vinculan a las recetas; si faltan en el maestro, se registran como componentes. El nombre confirmado es «Salchipapas». Los 19 componentes nuevos tienen una estimación inicial de los 14 alérgenos del sistema en `20260928_salchipapas_alergenos_carta_empresa1.sql`, basada en la [lista de alérgenos de AESAN](https://www.aesan.gob.es/AECOSAN/docs/documentos/seguridad_alimentaria/gestion_riesgos/Cuadriptico_Alergias_Alimentarias_interactivo.pdf). Para mezclas como carne kebab, salchicha y salsas se han marcado de forma conservadora los alérgenos plausibles; la receta y la ficha técnica concreta podrán corregir la estimación. El IVA de 10 % y los costes de compra calculados como 55 % de la base de venta son supuestos de datos de prueba, no importes facilitados por el negocio. Los productos preparados no controlan stock de producto final. No se sustituyen imágenes de los productos.

La carga conserva las demás empresas. Los documentos de prueba vinculados se eliminan con `20260928_limpiar_documentos_prueba_carta_empresa1.sql` por decisión del usuario y se toma un respaldo de la base local antes de ejecutarse. Las opciones adicionales no incluidas siguen los precios configurados en el maestro de componentes; el folleto no especifica todos sus suplementos.

Los seis tipos añadidos para la empresa 1 —Ensaladas, Guarniciones, Kebabs, Pollos asados, Raciones y Sándwiches— tienen fotografías cuadradas en `data/imagenes/empresa-1/tipos/`. La migración `20260928_imagenes_tipos_carta_empresa1.sql` asocia cada archivo a `tipos_articulo.tia_ima` y lo registra como imagen principal en Adjuntos (`PRODUCTOS`/`TIPO_PRODUCTO`). El catálogo de empresa 1 usa `IMAGEN_CATALOGO_ORIGEN=TIPO`, por lo que cada producto nuevo hereda la foto de su tipo. Se preservan las imágenes de Bocadillos, Hamburguesas y Pizzas y todos los tipos de otras empresas.

Las fotografías se generaron con la herramienta integrada `image_gen`, tomando como referencias visuales las imágenes existentes `pizza.png`, `hamburguesa.png` y `bocadillo.png`. Plantilla del prompt: fotografía gastronómica realista y cuadrada del plato característico de cada tipo, fondo y mesa de piedra beige cálida, luz natural difusa, plato centrado con espacio limpio en la parte superior; sin texto, marcas, personas ni collage. Sujetos: ensalada mixta; patatas con pimientos; kebab; pollo asado entero; croquetas con patatas; sándwich tostado.

La confirmación pública no ofrece todavía todas las acciones previstas de comprobante/nuevo pedido/estimación. La integración Bizum requiere credenciales de pruebas y URL HTTPS antes de activarse. El pedido Bizum espera confirmación bancaria antes de asignación y factura. Vigencia por fechas se aplica al catálogo de Proveedores, mientras el selector de proveedor de Producto usa activa. [Limitaciones](LIMITACIONES.md) y [experiencia frontend](../../frontend/docs/CATALOGO.md).
