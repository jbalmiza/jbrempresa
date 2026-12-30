# Directivas funcionales y visuales del frontend

Revisión documental: 2026-09-15. Describe el árbol de trabajo actual.

Este documento es el catálogo maestro de directivas permanentes del frontend. Las decisiones propias de un módulo se desarrollan en su documento temático, pero toda regla transversal debe figurar aquí con un identificador estable. `CAMBIOS.md` conserva únicamente el histórico de cuándo se incorporó o modificó una directiva.

## Documentación

1. **FE-DIR-001 — Documentación simultánea.** Todo cambio visual, funcional, de rutas, componentes, interfaces o servicios se documenta en `frontend/docs/` y en `CAMBIOS.md` dentro del mismo cambio.
2. **FE-DIR-002 — Decisiones confirmadas.** Se documentan las decisiones funcionales confirmadas, además de los detalles técnicos de implementación.

## Registro y Gestión

3. **FE-DIR-003 — Separación de responsabilidades.** Registro contiene exclusivamente el CRUD del maestro: Consultar, Insertar, Ver/Modificar y Eliminar. Gestión contiene bajas, reactivaciones, históricos y acciones operativas.
4. **FE-DIR-004 — Acciones exclusivas de Registro.** Modificar, Eliminar y Eliminar cadena no aparecen ni se ejecutan en Gestión. En Ventas, Eliminar cadena pertenece al Registro del documento correspondiente.
5. **FE-DIR-005 — Datos Movimiento.** En Registro muestra solamente Usuario, Fecha y Activo. En Gestión muestra Tipo, Causa, Usuario, Fecha y Activo. Todos son informativos y están deshabilitados. En una inserción, Usuario y Fecha se rellenan y muestran desde la apertura del formulario con el usuario conectado y la fecha actual.
6. **FE-DIR-006 — Datos Identificación.** Todo formulario que use este bloque muestra Id Empresa y el identificador del registro. Id Histórico no aparece en Registro y es obligatorio en Gestión cuando existe versionado.
7. **FE-DIR-007 — Referencia de CRUD.** Productos es la referencia funcional y visual para los CRUD nuevos. Antes de crear uno se confirman sus campos y cualquier diferencia.

## Tablas

8. **FE-DIR-008 — Integridad de columnas.** Toda tabla de consulta declara todos los campos funcionales disponibles del registro representado. Un campo puede estar oculto inicialmente, pero debe permanecer disponible en la configuración común de columnas.
9. **FE-DIR-009 — Relaciones descriptivas.** Las relaciones muestran su descripción funcional y no únicamente el identificador técnico cuando existe dicha descripción.
10. **FE-DIR-010 — Consulta explícita.** Las tablas no realizan la consulta automáticamente al entrar; se cargan al pulsar Consultar o al aplicar el mecanismo de consulta expresamente definido.
11. **FE-DIR-011 — Una tabla por ventana.** Nunca se presentan dos tablas simultáneamente en una ventana. Cuando existan conjuntos alternativos, cada tabla tiene su propio botón (por ejemplo, Productos, Componentes y Movimientos) con el estilo común `accion-tabla`: naranja suave con icono de tabla; el de la tabla visible, en un naranja suave algo más marcado y con el texto en negrita, sin colores intensos. Pulsar el botón muestra y consulta su tabla, que es el mecanismo expreso de consulta de FE-DIR-010; Consultar actualiza la tabla visible. No se usa un único botón que alterne entre tablas ni cuyo texto cambie según la tabla mostrada.

## Barras, botones y ventanas

12. **FE-DIR-012 — Orden de cierre.** Adjuntos se sitúa a la izquierda de Histórico, Histórico inmediatamente a la izquierda de Volver y Volver es siempre la última acción y el botón situado más a la derecha.
13. **FE-DIR-013 — Texto de retorno.** La acción de retorno utiliza siempre el texto `Volver`.
14. **FE-DIR-014 — Vistas especiales.** Mapa, Malla o Árbol es la primera acción a la izquierda y usa el color morado suave común.
15. **FE-DIR-015 — Títulos.** Las ventanas muestran únicamente el título y la barra de acciones, sin subtítulos ni introducciones bajo el título.
16. **FE-DIR-016 — Diálogos comunes.** Los avisos, validaciones y errores se muestran con el sistema común de diálogos; no se usan `alert` ni avisos particulares incrustados en una pantalla.
17. **FE-DIR-017 — Cabecera de sesión.** Módulos usa morado suave, Mensajes verde o rojo suave según haya mensajes, Usuario azul suave y Salir gris. Sus iconos quedan a la izquierda y, al reducir el ancho, permanece el icono y puede ocultarse el texto.

## Componentes y relaciones

18. **FE-DIR-018 — Reutilización obligatoria.** Toda funcionalidad, control o lógica reutilizable se implementa como componente, servicio, directiva o utilidad común. Antes de crear una pieza se revisan y amplían las existentes cuando sea coherente.
19. **FE-DIR-019 — Relaciones con Persona.** Todo formulario que vincule una Persona usa `datosPersonaRelacion`: selecciona por `perNomCom`, persiste `perId` y muestra domicilio completo, teléfono y correo sin edición.
20. **FE-DIR-020 — Alta y ampliación de personas.** Otros procesos pueden crear una persona con nombre y al menos un dato crítico de contacto. La ampliación de sus datos se realiza exclusivamente en Personas, y un contacto distinto identifica a otro cliente cuando no pueda unificarse con certeza.
21. **FE-DIR-021 — Estado de datos de Persona.** El formulario de Personas muestra un campo no editable `Completos` o `Incompletos`, recalculado según los requisitos del tipo físico o jurídico. El teléfono es obligatorio y, para personas jurídicas, la razón social corta es la obligatoria.

## Imágenes y adjuntos

22. **FE-DIR-022 — Gestión mediante Adjuntos.** Toda imagen o documento asociado a un registro se incorpora exclusivamente mediante el componente genérico Adjuntos. No se crean cargas particulares en formularios.
23. **FE-DIR-023 — Imagen principal.** Las vistas y catálogos utilizan la imagen marcada como principal en Adjuntos y la actualizan cuando cambia el contexto de empresa.
24. **FE-DIR-024 — Almacenamiento común.** Las imágenes se guardan bajo el directorio común configurado para la empresa, nunca dispersas en directorios funcionales.
25. **FE-DIR-025 — Enfoque visual.** Antes de crear o sustituir imágenes se confirma el enfoque visual, salvo que la petición actual ya lo establezca.

## Empresas, perfiles y módulos

26. **FE-DIR-026 — Contexto global.** El Administrador puede consultar todas las empresas y seleccionar una en la cabecera; el cambio actualiza consultas e imagen. El Jefe queda limitado siempre a su empresa.
27. **FE-DIR-027 — Administración restringida.** Perfiles y Módulos son exclusivos del Administrador. El acceso a Empresas se rige por FE-DIR-064. Gestión de Módulos define por empresa cuáles están habilitados y su orden obligatorio.
28. **FE-DIR-028 — Acceso por perfil.** Administrador accede a todos los módulos y empresas; Jefe a los módulos y datos de su empresa; Cliente al catálogo; Empleado a su agenda.
29. **FE-DIR-029 — Orden del centro de módulos.** El centro usa el título `Módulos de Gestión` y separa Clientes, Empleados y Proveedores dentro de `Módulos de Personas`.

## Agenda, catálogo y ventas

30. **FE-DIR-030 — Agenda común.** Jefes y empleados utilizan el mismo componente Agenda, sin modos diferentes. Se abre al pulsar Mi agenda, permite navegar por fechas y muestra el día vacío cuando no hay tareas.
31. **FE-DIR-031 — Catálogo de cliente.** El Cliente accede únicamente al catálogo de su empresa, con presentación normal o móvil según el dispositivo y mediante una URL empresarial con `catalogo`.
32. **FE-DIR-032 — Documentos configurables.** Presupuestos y albaranes solo se muestran cuando sus parámetros de empresa están activos. Pedidos no ofrece Convertir: al registrarlo se generan automáticamente su albarán (si la empresa usa albaranes) y su factura. Convertir a factura queda para los albaranes registrados manualmente.
33. **FE-DIR-033 — Facturas.** Cada pedido genera automáticamente una factura normal o simplificada según la empresa; si la empresa usa albaranes, la cadena automática es pedido → albarán → factura. El mismo Registro de Facturas gestiona ambos tipos y adapta sus campos; una simplificada puede convertirse en normal tras completar la Persona.
34. **FE-DIR-034 — Contexto global de empleado.** El Administrador selecciona en la barra superior un empleado de la empresa activa. La selección es reutilizable por cualquier proceso y se limpia al cambiar de empresa. El acceso autorizado a una agenda comprende todas sus acciones, sin un modo adicional de solo lectura.
35. **FE-DIR-035 — Operación desde Gestión de Agendas.** Gestión de Agendas permite actuar sobre cualquier tarea de cualquiera de las agendas mostradas, respetando la autorización de acceso a la empresa. Las tareas `En curso` o `Finalizadas` pueden volver a `Pendiente` con confirmación y el pago puede desmarcarse con confirmación.
36. **FE-DIR-036 — Agenda individual y múltiple.** El componente funcional Agenda admite una o varias agendas; cambia el número de columnas, pero conserva navegación, selección, detalle inferior y acciones comunes.
37. **FE-DIR-037 — Sin desplazamiento vertical interno.** La agenda nunca muestra una barra vertical propia: crece para presentar todas sus franjas. Cuando varias columnas no caben, únicamente se permite desplazamiento horizontal.
38. **FE-DIR-038 — Mensajería interna común.** La barra superior y las pantallas de mensajes reutilizan el mismo componente de chat. Su ubicación y permisos administrativos se rigen por FE-DIR-047. Registro crea, consulta, modifica y elimina; Gestión responde y opera el ciclo de baja. Todos los usuarios pueden gestionar lectura y clasificar mensajes como Normal, Aviso o Alerta.
39. **FE-DIR-039 — Usuarios y empleados.** Salvo el Administrador global, todo usuario mostrado por la aplicación corresponde a un Jefe o Empleado, y todo Empleado activo dispone de usuario. La mensajería presenta a los destinatarios mediante el nombre de su recurso empleado.
40. **FE-DIR-040 — Identificación de mensajes.** Toda representación de un mensaje, tanto en la bandeja como en el hilo, muestra siempre Fecha, Hora, Emisor y Destinatario o Destinatarios.
41. **FE-DIR-041 — Clasificación visual de mensajes.** La clasificación Normal, Aviso o Alerta se establece exclusivamente durante el envío de cada mensaje y no puede cambiarse posteriormente. Los mensajes conservan texto normal y expresan esa clasificación mediante el contorno completo del cajón: neutro para Normal, amarillo para Aviso y rojo para Alerta. La presentación debe ser compacta.
42. **FE-DIR-042 — Apertura de conversaciones.** Al abrir una conversación, el hilo se desplaza automáticamente hasta su final para presentar el mensaje más reciente y el área de respuesta.
43. **FE-DIR-043 — Baja de conversaciones.** La baja afecta a la conversación completa y a todos sus participantes. El Administrador consulta las bajas con usuario, fecha y hora, puede reactivarlas y eliminarlas definitivamente de forma individual o masiva hasta una fecha.
44. **FE-DIR-044 — Alta de conversaciones.** En el alta de una conversación, el Asunto es obligatorio y el contenido del campo Mensaje es opcional. El destinatario continúa siendo necesario para efectuar el envío.
45. **FE-DIR-045 — Avisos de conversaciones activas.** Una conversación con solo Asunto sigue siendo un mensaje válido. Las conversaciones dadas de baja no aparecen en la bandeja ordinaria ni generan contador, color de aviso o notificación para ningún participante.
46. **FE-DIR-046 — Proveedor de producto.** El proveedor de un producto es opcional y se selecciona entre `Sin proveedor` y las empresas con relación activa de tipo Proveedor respecto de la empresa actual.

47. **FE-DIR-047 — Administración de mensajes.** Consulta de bajas, eliminación individual o hasta una fecha y reactivación son exclusivas del Administrador en Administración. Registro permite eliminación definitiva; Gestión permite baja y reactivación. La cabecera ofrece únicamente Nuevo mensaje y Responder, además de consulta y navegación del hilo. Actualiza el ámbito de FE-DIR-038 y FE-DIR-043.

48. **FE-DIR-048 — Catálogos de proveedores relacionados.** Proveedores muestra el catálogo de las empresas con relación PROVEEDOR activa y vigente respecto de la empresa del usuario. Reutiliza el catálogo y el flujo de pedidos de Clientes. Sin relación no permite consultar ni pedir. Con varios proveedores se selecciona uno; con uno se abre directamente. El Administrador debe seleccionar la empresa compradora.

## Directivas de trabajo

49. **FE-DIR-049 — Directiva de trabajo n.º 1: eficiencia con calidad y autonomía.** En cada desarrollo se trabaja con plena autonomía y la profundidad necesaria para entregar un resultado correcto, completo y de calidad. La optimización afecta al proceso, nunca reduce el análisis, la implementación, las comprobaciones ni el resultado final.

   - Antes de modificar código, se comprende suficientemente la tarea y se investigan las partes necesarias del proyecto, sus dependencias y posibles efectos secundarios. Se aprovechan los patrones y soluciones existentes, se mantiene la coherencia arquitectónica y funcional, se realizan todos los cambios necesarios en las capas afectadas y se corrige la causa raíz de los problemas.
   - Se reutiliza el conocimiento adquirido y se evita únicamente el trabajo sin valor: búsquedas o análisis ya resueltos sin cambios relevantes, comprobaciones equivalentes repetidas, exploración claramente ajena a la tarea, razonamientos duplicados y mejoras no solicitadas que no aporten al resultado. Nunca se limita una investigación necesaria para ahorrar recursos.
   - Las decisiones técnicas deducibles del proyecto se toman autónomamente, incluidos los cambios adicionales necesarios para completar la petición o evitar una regresión directamente relacionada. Solo se pregunta por una decisión funcional importante que no pueda deducirse de la petición ni del proyecto.
   - La profundidad de las verificaciones se adapta al alcance y riesgo. Se comprueban el resultado y sus efectos relacionados, y se amplían las pruebas cuando sean necesarias para garantizar la calidad. Se evitan únicamente verificaciones repetidas que no aporten información nueva.
   - En cambios acotados se aplica la solución más simple que resuelve la petición y una verificación proporcional. No se añaden refactorizaciones, exploraciones, pruebas amplias ni explicaciones repetidas sin una necesidad concreta. En ajustes visuales se comprueba el resultado en pantalla cuando hay un medio disponible; si no lo hay, se indica brevemente ese límite sin darlo por verificado.
   - Se continúa hasta terminar y verificar razonablemente la tarea; después se detiene el trabajo adicional que no aporte valor. Al finalizar se resumen brevemente lo realizado, los elementos principales modificados, las comprobaciones y cualquier cuestión relevante pendiente.
   - Si se detecta que este modo de trabajo ha provocado un problema, se informa al usuario para revisar la directiva.

50. **FE-DIR-050 — Funcionalidad general para todas las empresas.** Todo desarrollo funcional debe diseñarse como una capacidad general de la aplicación, disponible para todas las empresas aunque cada una decida utilizarla o no. No se desarrollan soluciones exclusivas para una empresa o cliente. Por ejemplo, si se incorporan combos de productos con descuento, cualquier empresa podrá utilizarlos sin que sea obligatorio hacerlo.

51. **FE-DIR-051 — Información uniforme en formularios.** Toda explicación informativa de un apartado se coloca inmediatamente después de su título y antes de cualquier campo. Se usa el patrón común `nota-informativa nota-informativa-compacta`, con `role="note"`, icono `i` y el contenido dentro de su contenedor; el estilo azul, tipografía y espaciado se toman de `estiloGeneral.css`. Como hijo directo de `.form-grupo`, la nota ocupa todo el ancho disponible y deja separación respecto de títulos y campos (margen superior de 4 px e inferior de 16 px); en pantallas estrechas el texto puede ajustarse en varias líneas. No se colocan notas dentro de la fila de campos ni se usan párrafos sueltos o estilos particulares para esta información. Este patrón rige para los formularios actuales y para toda nueva información que se incorpore.

52. **FE-DIR-052 — Nombres de apartados de formulario.** Todo nuevo apartado de un formulario comienza por la palabra `Datos`, seguida de su contenido funcional; por ejemplo, `Datos Disponibilidad` y `Datos Alérgenos`.

53. **FE-DIR-053 — Igualdad entre formularios de Registro y Gestión.** Los formularios de Registro y Gestión de un mismo maestro mantienen los mismos apartados, campos, etiquetas, orden, información y presentación. Solo difieren en los elementos propios de su finalidad: Gestión añade el identificador histórico y los datos históricos de movimiento, y conserva los campos funcionales como informativos y deshabilitados.

54. **FE-DIR-054 — Revisión obligatoria de directivas.** Cada desarrollo incluye antes de su finalización una revisión expresa de cumplimiento de todas las directivas aplicables. La revisión se adapta al alcance del cambio y se registra junto con sus verificaciones, sin repetir comprobaciones que no aporten información nueva.


55. **FE-DIR-055 — Campos obligatorios y aviso de validación.** Al crear campos de formulario o modificar su comportamiento se revisa expresamente cuáles son obligatorios. Todo campo obligatorio se identifica visualmente con el indicador común del sistema y el formulario muestra, mediante el diálogo común, un aviso genérico cuando falte alguno. La obligatoriedad visual, la validación del formulario y el contrato de persistencia deben permanecer coherentes.


56. **FE-DIR-056 — Fuente documental vigente.** Todo cambio funcional actualiza el documento temático vigente y su índice en el mismo desarrollo. CAMBIOS.md registra el historial, pero no sustituye la descripción actual. No se crean documentos paralelos o de redirección; el contenido sustituido se retira de la documentación activa y la comprobación documental debe finalizar correctamente.

57. **FE-DIR-057 — Tamaños y precios por producto.** Todos los productos permiten configurar Porción, Media, Pequeña, Mediana y Grande. En catálogo solo se ofrecen opciones que tengan precio. La tarjeta permanece compacta y el tamaño se elige al añadir, mediante el selector común; cesta y pedido conservan la opción elegida. Aplicación en [Catálogo](CATALOGO.md).

58. **FE-DIR-058 — Foco y resaltado de obligatorios pendientes.** En todos los formularios que exigen campos obligatorios al insertar o al guardar una modificación, el campo pendiente se marca únicamente con el tono rojo suave común; no se muestran textos como «Valor obligatorio» bajo el campo. Al intentar guardar o actualizar se enfoca el primer campo pendiente según el orden del formulario y se muestra el aviso genérico del sistema común de diálogos. El resaltado se mantiene hasta que el campo tenga un valor válido y entonces desaparece sin otro intento de guardado. La regla alcanza a los controles internos de componentes compuestos (selector de búsqueda, Datos Persona) y a pantallas con hoja de estilos propia. Se implementa con la utilidad común `avisarCamposObligatorios`, la clase `campo-obligatorio-pendiente` o `validacion-activa` y el estilo global de `src/styles.css`, sin soluciones particulares por pantalla. Aplicación en [Componentes](COMPONENTES.md).

59. **FE-DIR-059 — Retorno al origen de la modificación.** Al actualizar correctamente cualquier registro se vuelve a la vista desde la que se pulsó Modificar y se refrescan sus datos. La vista de origen puede ser tabla, árbol, mapa, malla, conversación u otra vista que ofrezca legalmente esa acción; no se fuerza el regreso a la tabla. Si falla la actualización o la validación, se conserva la edición y los datos introducidos. Esta regla no autoriza incorporar Modificar en Gestión. Aplicación y revisión de pantallas en [Guía de uso](GUIA_USO.md).

60. **FE-DIR-060 — Equivalencia entre Compras y Ventas.** Compras debe mantener la estructura, presentación y funcionamiento de Ventas, reutilizando las piezas comunes y adaptando los términos equivalentes, como Cliente a Proveedor. Cualquier diferencia funcional más compleja se consulta al usuario antes de implementarla. Se conserva la separación entre Registro y Gestión. Estado y decisiones confirmadas en [Guía de uso](GUIA_USO.md).

61. **FE-DIR-061 — Consulta recíproca de cambios entre Ventas y Compras.** Todo desarrollo o cambio que afecte a Ventas o a Compras debe evaluar su aplicación equivalente en el otro módulo. Antes de extenderlo, se consulta expresamente al usuario, de una en una, si quiere aplicar también ese equivalente y se espera su decisión. Por ejemplo, ante «añade esto en Ventas», se pregunta si desea añadir su equivalente en Compras; la misma regla se aplica de Compras a Ventas. Se explican las adaptaciones necesarias (Cliente/Proveedor, entrega/recepción, facturación emitida/recibida); si no existe un equivalente razonable, se explica el motivo. La decisión y su alcance se documentan. La autorización general de recomendaciones afirmativas no sustituye esta consulta; no se repiten decisiones ya confirmadas para el mismo cambio y alcance.

62. **FE-DIR-062 — Decisiones de una en una.** Las consultas de decisión al usuario se realizan de una en una. Se espera la respuesta antes de plantear la siguiente y se avanza mientras tanto en el trabajo independiente ya autorizado.

63. **FE-DIR-063 — Recomendaciones afirmativas autorizadas.** En la equiparación de Compras y Ventas se consideran aceptadas las opciones que el asistente recomiende afirmativamente y sean coherentes con las decisiones confirmadas. Se avanza sin volver a solicitar confirmación; se pregunta únicamente ante una duda funcional importante y siempre de una en una. Esta autorización no sustituye la consulta expresa sobre la aplicación equivalente de cambios entre Ventas y Compras ni autoriza a contradecir decisiones expresas del usuario.

64. **FE-DIR-064 — Registro y Gestión de la empresa por el Jefe.** El Jefe accede al Registro y a la Gestión de su propia empresa: consultar, ver, modificar los datos desde Registro y gestionar bajas, reactivaciones, histórico y adjuntos. Crear y eliminar definitivamente empresas permanece reservado al Administrador. No se habilita acceso a otras empresas ni a Perfiles o Módulos. Esta directiva sustituye la exclusividad de acceso a Empresas indicada anteriormente en FE-DIR-027 y mantiene la separación Registro/Gestión.

65. **FE-DIR-065 — Contacto de Empresa para comunicaciones.** El asistente utiliza los campos existentes Teléfono (empTel) y Correo electrónico (empEma) de Empresa. No se crean campos paralelos ni parámetros que dupliquen estas direcciones. Los identificadores técnicos del proveedor y las credenciales se configuran separadamente; rellenar teléfono y correo no activa por sí solo la integración.

66. **FE-DIR-066 — Bienvenida con resumen por módulo y perfil.** Todos los módulos salvo Clientes entran a una pantalla de bienvenida. Su contenido se propone y confirma por fases, empezando por Empleados: hasta cuatro indicadores, pendientes y próximos eventos, con accesos a las consultas relacionadas. Los datos se limitan en servidor a la empresa y permisos del usuario; el empleado solo ve lo propio y el jefe el resumen autorizado de su equipo. Las piezas de presentación se reutilizan; no se duplican registros ni se habilitan operaciones de Registro desde el resumen. Clientes conserva su entrada al catálogo.

67. **FE-DIR-067 — Acceso del Jefe a todos los módulos de su empresa.** El Jefe puede entrar a todos los módulos, incluido Empleados. Las pantallas adaptan sus datos y acciones al perfil: se muestra el resumen de su equipo y no se exige que el Jefe tenga una agenda personal de empleado. Se mantiene el ámbito de su propia empresa y las restricciones expresas de operaciones reservadas al Administrador; acceder a un módulo no amplía esos permisos.

68. **FE-DIR-068 — Orden cronológico según pendientes.** En toda la aplicación, cuando el contenido mostrado sea pendiente, se presenta primero lo más antiguo (orden cronológico ascendente). Cuando no sea pendiente, se presenta primero lo más reciente (orden cronológico descendente). Se aplica a listas, tablas, resúmenes y consultas, utilizando la fecha funcional del contenido. El orden se establece antes de limitar o paginar los resultados para que afecte al conjunto completo.

69. **FE-DIR-069 — Títulos de tablas de Registro y Gestión.** La tabla principal de toda pantalla de Registro se titula `TABLA DE REGISTRO DE <objeto>` y la de toda pantalla de Gestión se titula `TABLA DE GESTIÓN DE <objeto>`, usando el nombre funcional de la pantalla. En componentes compartidos, el título cambia con el modo de la ruta. Los históricos y las tablas auxiliares conservan títulos que describen su contenido. Aplicación en [Tablas configurables](TABLAS.md).

70. **FE-DIR-070 — Una acción para varios alcances de eliminación.** Cuando una misma función ofrece dos alcances de eliminación, la barra muestra un único botón `Eliminar` y el diálogo común permite elegir el alcance antes de la confirmación destructiva. Solo se ofrecen opciones autorizadas para el perfil y la pantalla; cancelar cualquiera de los dos pasos no modifica datos. Modificar y Eliminar siguen siendo exclusivos de Registro. Aplicación en [Guía de uso](GUIA_USO.md).

71. **FE-DIR-071 — Manual de uso único y ayuda contextual.** Todos los módulos de sesión ofrecen `Documentación > Manual de uso`. El manual presenta las ventanas en un árbol y, para cada tabla, formulario o malla, agrupa campos y acciones visibles, así como las interacciones de la tabla. El botón común `Ayuda` abre el apartado de la vista actual del mismo manual, sin árbol ni navegación a otros apartados; ambos accesos comparten la misma fuente y muestran un solo botón `Volver`. La consulta no debe perder el estado de la ventana de origen. Aplicación en [Guía de uso](GUIA_USO.md).

72. **FE-DIR-072 — Registro y Gestión de ventas del empleado.** Empleados presenta Registro de ventas y Gestión de ventas como pantallas distintas y con esos nombres en el menú, título y tabla. El empleado registra pedidos desde el catálogo del Registro; la tabla de Registro ofrece las acciones documentales autorizadas sobre sus pedidos. Gestión ofrece consulta y acciones operativas sobre sus propios pedidos, sin Modificar ni Eliminar. Ninguna de las dos vistas muestra ventas ajenas. Aplicación en [Guía de uso](GUIA_USO.md).

73. **FE-DIR-073 — Despliegue inicial del menú de Empleados.** Al entrar en el módulo Empleados, solo Gestión está desplegado; Registro y Documentación permanecen cerrados. Los grupos se pueden abrir y cerrar, y una ruta interna despliega el grupo de su opción activa. Aplicación en [Guía de uso](GUIA_USO.md).

74. **FE-DIR-074 — Stock gestionado desde Gestión de Inventario.** El stock de productos y componentes con control de stock se informa en Registro solo al dar de alta el artículo, como stock inicial; en Modificar el campo aparece deshabilitado. Después solo cambia mediante Gestión de Inventario (Entrada, Salida y Recuento con causa) y mediante los procesos que generan movimientos: pedidos de venta de cualquier origen y recepciones de compra, que pueden dar entrada a un producto o a un componente. La venta consume la receta del producto con el factor de su tamaño y los extras añadidos. Si no hay stock suficiente de un producto o componente controlado, la venta se rechaza. Aplicación en [Gestión de Inventario](INVENTARIO.md).

75. **FE-DIR-075 — Exportar a hoja de cálculo.** Toda tabla ofrece el botón `Exportar`, que descarga una hoja de cálculo con las columnas visibles en el orden configurado, sus títulos de columna (nunca los nombres técnicos de los campos) y los registros filtrados. La exportación la realiza el componente común de tabla; las pantallas no implementan exportaciones propias ni la sustituyen por PDF. Los PDF quedan para documentos imprimibles, como presupuestos, pedidos o facturas. Aplicación en [Tablas configurables](TABLAS.md).
