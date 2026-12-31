# Arquitectura frontend y piezas reutilizables

Revisión: 2026-09-30.

Angular usa componentes standalone, páginas en pages, piezas comunes en components, contratos en interfaces y servicios HTTP en services. API_URL centraliza el destino del backend. El interceptor JWT y la guarda de rutas participan en la sesión y el perfil; los permisos definitivos pertenecen al backend.

La sesión usa JWT de 30 minutos. `SesionActividadService` envía señales de actividad tras interacción real y comprueba periódicamente la fecha `exp` para cerrar la interfaz aunque no haya nuevas peticiones. Las consultas automáticas de mensajes no renuevan el token; el backend solo lo renueva en `/usuarios/actividad`.

Cada componente importa en su hoja de estilos `styles/estiloGeneral.css`, que incluye `responsive.css` (unos 13,5 kB en total), porque los estilos están encapsulados por componente. Por eso el límite de tamaño de estilo por componente de la compilación de producción (`angular.json`, `anyComponentStyle`) es de 16 kB para el aviso y 20 kB para el error. Las librerías pesadas que solo se usan en una acción concreta se cargan bajo demanda: `PdfService` importa jsPDF y jspdf-autotable al generar el documento, fuera del paquete inicial.

## Piezas compartidas

| Pieza | Responsabilidad |
|---|---|
| Tabla | Consulta, filtros, selección, paginación, configuración y ancho de columnas. |
| TablaEdicion / TablaColumna | Edición de líneas con plantillas configuradas por el consumidor. |
| DatosIdentificacion | Empresa e identificador del registro; histórico solo donde corresponde. |
| DatosMovimiento | Campos informativos de auditoría según Registro o Gestión. |
| BarraAcciones | Presentación común de acciones configuradas. |
| Adjuntos | Archivos del registro y selección de imagen principal. |
| SelectorBusqueda | Selección de registros con descripción funcional. |
| ArbolRegistros | Jerarquías de áreas y asignaciones. |
| SelectorMapa / MapaRegistros | Ubicación y consulta geográfica. |
| SelectorMalla / MallaRegistros | Posiciones y representación en malla. |
| AgendaRegistros | Horarios, excepciones, reservas y navegación de agenda. |
| ChatInterno | Mensajería en modos CHAT, REGISTRO y GESTION. |
| CatalogoPublico | Vista y carrito reutilizados por catálogo público y de proveedores. |
| ImagenHttp / utilidades Blob | Descarga autenticada y liberación de URLs de imágenes. |
| Servicio de diálogos | Avisos, validaciones y errores en ventanas comunes. |
| Edición de texto mediante diálogo común | `solicitarTexto` acepta `valorInicial` y una operación asíncrona `guardar`; mantiene el texto y el diálogo ante errores, bloquea envíos duplicados y se cierra únicamente tras el éxito o la cancelación previa al envío. |
| Selector de opciones del servicio de diálogos | `solicitarOpcion` presenta opciones `{valor,etiqueta}` y devuelve el valor elegido o `null` al cancelar. Compartido por la elección de tamaños del catálogo. |
| PreciosTamanosProducto | Cinco precios opcionales de tamaño en Registro; consulta deshabilitada en Gestión. Utilidad común de campos, etiquetas y validación. |
| Validación de formularios | Campos obligatorios sin textos bajo el campo (FE-DIR-058). Cada control obligatorio lleva el asterisco común `<span class="obligatorio">*</span>` y se resalta con `[class.campo-obligatorio-pendiente]="mostrarObligatorios && !valor"`, aplicable también al elemento de un componente compuesto como `datosPersonaRelacion` o `selectorBusqueda`; alternativamente, con `required` y `[class.validacion-activa]` en el contenedor. Al fallar la validación, `avisarCamposObligatorios()` enfoca el primer campo pendiente y muestra el aviso común; `enfocarPrimerCampoInvalido` solo enfoca. El estilo rojo suave y el asterisco son globales (`src/styles.css`). |
| Visor de documentación | Índice jerárquico y lectura de Markdown empaquetado por el backend. |
| Utilidad Markdown | Conversión segura y reutilizable de títulos, listas, tablas, código y enlaces para consulta. |

Las fuentes están en [components](../src/app/components), [services](../src/app/services), [directives](../src/app/directives) y [shared](../src/app/shared). Los inputs y outputs exactos se consultan en cada pieza; la tabla anterior no impone una interfaz universal.

Productos es la referencia para nuevos CRUD. Consultar las [directivas](DIRECTIVAS.md) antes de extender una pantalla; las diferencias de implementación detectadas figuran en [limitaciones](../../backend/docs/LIMITACIONES.md). No se considera conforme todo el código antiguo solo por describir aquí el patrón requerido.

Ver [tablas](TABLAS.md), [rutas](RUTAS.md), [guía de uso](GUIA_USO.md) y [catálogo](CATALOGO.md).

### Editor documental compartido y celdas configurables

DocumentosVenta se configura por ruta para Ventas o Compras; DocumentoCompraService adapta el contrato de Compras y aporta recepción, agrupación de albaranes y aceptación de propuestas. Tabla admite plantillas tablaColumna opcionales, conservando el texto habitual cuando no se proporciona una. SelectorBusqueda y DatosPersonaRelacion admiten obligatorio; el selector informa aria-invalid mientras no haya selección y reutiliza foco y resaltado comunes. No se considera selección válida escribir un texto sin elegir un registro.

### Permisos de Empresas y Adjuntos de consulta

La utilidad permisos-empresa.util centraliza consulta y edición para Administrador/Jefe y administración de altas/eliminaciones para Administrador. La utilizan las rutas, el menú y la pantalla de Empresas. DocumentacionAdjunta admite soloLectura para conservar consulta/descarga y bloquear incorporar, eliminar y marcar imagen principal; no equivale a desactivado. Empresas permite gestión de adjuntos al Jefe de la empresa propia, con validación adicional en servidor.

### Tamaños comunes de formulario

`form-campo-300` define un campo de 300 px con etiqueta encima del control. Comparte con los demás tamaños los bordes, relleno, tipografía, foco, estado deshabilitado y adaptación a ancho completo en pantallas de hasta 900 px. Se utiliza, entre otros, en Nombre comercial y Correo electrónico de Empresas.

En Empresas, Nombre comercial, Razón social, Correo electrónico y Página web usan `form-campo-300`; Actividad y Domicilio fiscal mantienen el tamaño largo de 500 px. El mismo formulario sirve a Registro y Gestión.

El componente datosEmpresa comparte los bloques Datos Empresa y Datos Contacto entre el maestro y la consulta de proveedores. Recibe la ficha y soloLectura; todos sus controles quedan deshabilitados en consulta. El domicilio se presenta según el contexto: selector en el maestro y dirección fiscal informativa en la consulta.

resumenModulo representa indicadores enlazados configurables (título, valor, detalle, ruta y filtros), contenido proyectado y hora de actualización. Se adapta a una, dos o cuatro columnas y ofrece navegación por teclado. PrincipalEmpleados compone los bloques específicos desde el resumen autorizado del servidor.

La bienvenida utiliza una presentación compacta: indicadores con relleno de 12 × 14 px y separación de 10 px; paneles con relleno de 12 × 14 px y separación de 12 px. Las filas de actividad reducen su relleno vertical a 9 px sin ocultar contenido.

PrincipalRecursos reutiliza resumenModulo y el estilo compartido estiloResumenModulo.css con PrincipalEmpleados. Compone las consultas existentes de recursos y agendas; un fallo no se representa como contadores a cero. Los parámetros tipo y estado en Gestión de recursos permiten navegar desde los indicadores sin añadir operaciones de Registro a Gestión.

El pie de resumenModulo reúne la hora y las acciones proyectadas mediante accionesResumen. Empleados y Recursos usan este pie para Actualizar resumen y eliminan título y espacio superior; el botón sigue disponible sin datos para reintentar la consulta.

BienvenidaModulo compone Supbar, Sidebar y ResumenModulo para Administración, Territorio, Personas, Productos, Servicios, Ventas, Compras, Comunicaciones, Proveedores y Caja. BienvenidaModuloService reutiliza los servicios HTTP existentes y acota por empresa también las respuestas globales autorizadas del Administrador. Las fichas de proveedores ya vienen limitadas por relación en servidor: su empId identifica al proveedor y no se filtra como empresa compradora. Las funciones de bienvenida-modulo.util calculan cada resumen y ordenarResumen aplica el orden funcional antes del límite de cinco filas, sin mutar las colecciones. Las solicitudes se cancelan al abandonar la pantalla. Empleados y Recursos conservan sus resúmenes específicos y el mismo formato visual.

Las consultas recuperan los conjuntos disponibles mediante las API existentes; no hay nuevas llamadas por fila ni sondeo automático. Si crece sustancialmente el volumen, se podrá trasladar la agregación al servidor conservando estos contratos de presentación.

AccionesDocumento muestra un único botón `Imprimir` con icono de impresora: recibe una función asíncrona generadora de Blob, abre el PDF en una ventana dentro del clic, evita duplicados y libera la URL al cerrarse el visor. El botón conserva el funcionamiento de la antigua acción Ver PDF y no lanza la impresión automáticamente. DocumentoImprimible define el contrato genérico; PdfService.generarDocumento genera tablas y paginación, conservando exportar para las tablas existentes. DocumentoRegistroPdfService carga empresa, persona y domicilios mediante servicios autorizados, y documentoComercialPdf adapta el documento común de Ventas/Compras al formato PDF. Solo se incluyen domicilios y personas de la empresa del documento. DocumentosVenta reutiliza el control en ambos módulos y captura los datos guardados antes de la generación.

BotonAyuda ofrece el acceso contextual desde la raíz de la aplicación y detecta la vista visible (malla, tabla, formulario, adjuntos o histórico) para resolver un apartado de ManualUsoService. Las vistas adicionales de una misma ruta pueden marcar su contenedor visible con `data-ayuda-vista`; Gestión de Catálogo, Bandeja de Entrada y los formularios de movimiento utilizan esa marca para abrir su sección exacta. La página DocumentacionAplicacion reutiliza su visor de árbol y Markdown: con la ruta `/documentacion/manual` muestra los apartados del manual generados desde las ventanas; con `solo=1` oculta el árbol y fija el apartado solicitado. La apertura en otra ventana conserva el estado de la pantalla de origen. Sidebar añade `Documentación > Manual de uso` a todos los módulos con menú lateral; el catálogo de Clientes ofrece el mismo acceso en cabecera.

FilaResumen admite parametros de navegación, igual que IndicadorModulo. Los documentos de Ventas/Compras incluyen origen resumen, empresa e identificador; DocumentosVenta abre el resultado autorizado en modo Ver. documentos-resumen.util centraliza la definición de pedido por tramitar para que recuento y tabla coincidan. Los filtros de resumen se pueden retirar sin modificar registros.

ConfiguracionAgenda aplica el mismo alto, relleno, borde y redondeado a inputs y selectores. Intervalo de visualización ocupa el ancho de su campo y conserva foco visible, tanto en configuración global como individual.
