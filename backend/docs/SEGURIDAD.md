# Seguridad y autorización

Revisión: 2026-09-15. Fuentes: [SecurityConfig](../src/main/java/com/jbrempresa/backend/security/SecurityConfig.java), [JwtFilter](../src/main/java/com/jbrempresa/backend/security/JwtFilter.java), [ContextoOperacion](../src/main/java/com/jbrempresa/backend/core/context/ContextoOperacion.java), [AccesoPerfilService](../src/main/java/com/jbrempresa/backend/security/AccesoPerfilService.java).

## JWT y perfiles

Login usa BCrypt. JWT dura 30 minutos y se renueva mediante X-Refresh-Token exclusivamente al recibir `GET /usuarios/actividad` enviado tras interacción del usuario. Las consultas automáticas no renuevan la sesión. Angular guarda el token en localStorage y lo envía en Authorization. JwtFilter vuelve a cargar el usuario para formar el principal. La guarda Angular ayuda a navegar, pero no reemplaza validación backend.

El panel filtra los módulos por disponibilidad empresarial y perfil. Administrador/Jefe acceden a los módulos reconocidos; Cliente al catálogo y Empleado a su agenda. Existen restricciones adicionales, por ejemplo administración de empresas, módulos y mensajes.

El Empleado registra pedidos mediante el catálogo de **Registro de ventas** y puede consultar, modificar o eliminar sus propios pedidos desde la tabla de Registro. El envío del catálogo del empleado usa rutas autenticadas, separadas del catálogo público, y deja un movimiento `ALTA` con el usuario de sesión tanto en pedidos normales como en reservas Bizum. **Gestión de ventas** permite consultar esos pedidos, también los dados de baja, y operar baja, reactivación, histórico y adjuntos. El filtro se aplica en la API por empresa y autor del movimiento de alta; cada operación sobre un pedido y sus adjuntos vuelve a comprobar esa titularidad. El controlador rechaza con 403 los tipos ajenos, pedidos de otros usuarios y operaciones no autorizadas. La malla global no forma parte de la gestión del empleado. Pedidos antiguos del catálogo público sin autor empleado no se atribuyen retroactivamente.

`PermisoModuloService.exigirAlguno` comprueba en servidor el permiso de módulo del perfil y responde 403 si no tiene ninguno de los indicados. Productos, Componentes y Servicios lo aplican en todos sus endpoints: las consultas admiten los módulos que usan esos maestros (Productos, Servicios, Ventas, Compras, Recursos, Caja y Empleados, que consulta productos y servicios desde su Registro de ventas) y las escrituras solo Productos (productos y componentes) o Servicios.

## Matriz de empresa efectiva

| Contexto | Origen del ámbito | Condición |
|---|---|---|
| Usuario no administrador | Empresa de JwtUser | La cabecera de selección no cambia su empresa. |
| Administrador, empresa concreta | X-Empresa-Seleccionada positiva | Los endpoints usan el contexto seleccionado según su contrato. |
| Administrador, global | Sin selección o valor 0 | empresaConsulta puede ser null para consultas globales; empresaId usa la empresa del usuario como fallback. No todas las operaciones admiten “Todas”. |
| Catálogo público | Token general, alias o posición | Publicación y reglas del catálogo. No identifica personalmente al visitante. |
| Catálogo de proveedor | Empresa compradora autenticada y proveedor de la URL | Permiso PROVEEDORES y relación PROVEEDOR activa/vigente; Administrador debe elegir una empresa. |

No confiar en empId del cuerpo ni en ocultar acciones. Las escrituras deben comprobar referencias en su contexto. Los accesos cruzados de proveedor son una excepción autorizada, no una consulta global.

En los controladores heredados que reciben entidades, `ProteccionEntidadEntradaAdvice` retira empresa y auditoría antes de la validación. El sufijo `Act` solo identifica un estado protegido cuando la propiedad es booleana; no se elimina `proStoAct`, que contiene el stock numérico introducido. El controlador de Productos obtiene la empresa efectiva mediante `ContextoOperacion`, incluida la selección del administrador, en lugar de usar directamente la empresa original de su sesión.

## Rutas públicas y secretos

Son públicos /usuarios/login, /auth/password/**, /catalogo/publico/** y webhooks Meta/Twilio. Las demás rutas exigen JWT. El catálogo privado de Proveedores no devuelve tokens públicos, aunque el catálogo publicado conserva su URL pública para clientes.

JWT_SECRET y claves de cifrado llegan por entorno. CifradoDatosSensibles usa AES-GCM para datos sensibles; parámetros protegidos se devuelven enmascarados. PASSWORD_RESET_EXPOSE_TOKEN debe ser false fuera de pruebas. No versionar secretos ni registrar JWT o contenido sensible.

## CORS, webhooks y errores

CORS permite orígenes de desarrollo configurables, métodos REST y X-Refresh-Token. CSRF está desactivado al usar bearer, no sesión por cookie. Meta y Twilio validan firmas en sus adaptadores; la verificación inicial del webhook no sustituye la firma de eventos. Los errores se centralizan, aunque denegaciones previas al controlador pueden carecer del cuerpo JSON habitual.

## Límites reales

No existe una autorización declarativa uniforme por operación para toda la API. Las verificaciones están repartidas entre controladores/servicios: deben revisarse por recurso. No se acredita ausencia global de vulnerabilidades. Tampoco hay rate limiting general ni monitorización Actuator. Véanse [limitaciones](LIMITACIONES.md), [pruebas](PRUEBAS.md) e [integraciones](INTEGRACIONES.md).

## Permisos del Jefe sobre Empresas

GET /empresas limita al Jefe a la empresa de su sesión, incluso cuando se solicitan bajas. Histórico y actualización comprueban que el identificador pertenece a esa empresa; las bajas y reactivaciones también verifican el ámbito antes de escribir. El Jefe puede gestionar los adjuntos de su propia empresa; tanto el perfil como el identificador del registro se verifican en servidor. Alta y eliminación definitiva de Empresas permanecen exclusivas del Administrador. Perfiles y Módulos conservan sus restricciones. La cabecera X-Empresa-Seleccionada no altera la empresa de un Jefe. Véase BE-DIR-050.
