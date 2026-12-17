# Configuración y arranque

Revisión documental: 2026-09-15. Describe el árbol de trabajo actual.

## PostgreSQL local confirmado

- Host: `localhost`.
- Puerto: `5432`.
- Base de datos: `saasdb`.
- Usuario: `postgres`.
- Servicio detectado: PostgreSQL 18.
- La conexión local fue comprobada el 31 de agosto de 2026.

La contraseña no se almacena en el repositorio. Debe proporcionarse mediante `DB_PASSWORD` en el entorno local.

## Variables obligatorias

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/saasdb'
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = '<contraseña-local>'
$env:JWT_SECRET = '<clave-aleatoria-de-al-menos-32-caracteres>'
$env:BANK_DATA_ENCRYPTION_KEY = '<clave-distinta-de-al-menos-32-caracteres>'
```

Opcionalmente puede definirse `CORE_DATA_ENCRYPTION_KEY`. Si no existe, se utiliza `BANK_DATA_ENCRYPTION_KEY`.

No deben incluirse valores reales de contraseñas o claves en archivos versionados, capturas o registros.

El inventario local de credenciales puede mantenerse en `SECRETOS.md`, en la raíz del proyecto. Este archivo está excluido expresamente mediante `.gitignore`; debe permanecer fuera de Git y no sustituye un gestor de secretos con copia de seguridad.

## Bizum mediante Redsys

La preparación se configura por empresa mediante parámetros del módulo `VENTAS`:

- `PAGO_BIZUM_ACTIVO`: activa el medio de pago; permanece en `false` hasta disponer de claves de pruebas y URL HTTPS públicas.
- `PAGO_BIZUM_PASARELA`: `REDSYS`.
- `PAGO_BIZUM_ENTORNO`: `PRUEBAS` o `PRODUCCION`.
- `PAGO_BIZUM_COMERCIO`: código de comercio o FUC entregado por el banco.
- `PAGO_BIZUM_TERMINAL`: terminal Redsys habilitado para Bizum.
- `PAGO_BIZUM_CLAVE`: clave secreta; se almacena cifrada y la API nunca la devuelve en claro.
- `PAGO_BIZUM_BANCO`: banco contratante, con uso informativo.
- `PAGO_BIZUM_OBLIGATORIO`: si es `true`, exige confirmación bancaria antes de preparar el pedido y bloquea el pedido sin Bizum.

La configuración de desarrollo documentada parte de estos parámetros desactivados; comprobar el valor efectivo antes de usar cada empresa. Defina `APP_PUBLIC_API_URL` y `APP_PUBLIC_WEB_URL` con HTTPS pública y sin barra final. Redsys notificará a `APP_PUBLIC_API_URL/webhooks/redsys/bizum`; el cliente volverá a `APP_PUBLIC_WEB_URL/pago/bizum/{token}`. No introducir credenciales de producción hasta verificar la integración con el entorno de pruebas. Consulte [Integraciones](INTEGRACIONES.md#redsysbizum-pagos-de-pedidos-públicos).

## Modificación en cadena de pedidos

El módulo `VENTAS` dispone de dos parámetros por empresa:

- `REQUERIR_CLAVE_MODIFICACION_CADENA`: con valor `true`, exige la clave antes de modificar un pedido que tenga factura o albarán asociado.
- `CLAVE_MODIFICACION_CADENA`: clave operativa elegida y custodiada por el Jefe. Se almacena como texto porque no es una credencial de autenticación.

La modificación se cancela si no se autoriza la propagación o si la clave requerida no coincide. La operación es transaccional y no admite guardar solo una parte de la cadena documental.

## Arranque

Desde la misma terminal en la que se definieron las variables:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

El backend escucha en `http://localhost:8080`. Hibernate utiliza `ddl-auto=update`; no sustituye la ejecución y revisión de los scripts de datos ni garantiza migraciones reproducibles.

Productos y Servicios configuran `RUTA_IMAGENES` en sus propios módulos. La imagen de empresa utiliza `RUTA_IMAGENES` de `ADMINISTRACION`. Los adjuntos conservan sus rutas documentales específicas. La imagen principal se elige desde Adjuntos y el backend la copia a la ruta de imágenes correspondiente.

## Red local y CORS

El entorno de desarrollo acepta por defecto Angular en `localhost`, `127.0.0.1` y rangos privados habituales del puerto `4200`. En despliegue debe configurarse `CORS_ALLOWED_ORIGIN` con una lista separada por comas.

## Pruebas

Las pruebas utilizan H2 temporal en modo PostgreSQL mediante `src/test/resources/application.properties`. No acceden ni modifican `saasdb`.
El wrapper utiliza automáticamente `backend/.m2/repository` como repositorio local para evitar depender de la resolución de `user.home` del terminal.

```powershell
.\mvnw.cmd test
```

## Imágenes por módulo

Cada empresa configura `RUTA_IMAGENES` independientemente en `PRODUCTOS`, `SERVICIOS` y `ADMINISTRACION`. Bajo cada raíz se utiliza `empresa-{id}/productos`, `empresa-{id}/servicios` o `empresa-{id}/empresas`.

La configuración local registrada utiliza `C:\Workspace\proyectos\jbrempresa\data\imagenes` para Productos y Servicios. Las imágenes predeterminadas fuente están en `src/main/resources/default-images`.

Procedimiento completo: [OPERACION](OPERACION.md). Contratos y alcance de pruebas: [PRUEBAS](PRUEBAS.md).
