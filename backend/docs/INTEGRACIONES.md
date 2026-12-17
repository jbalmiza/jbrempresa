# Integraciones

Revisión documental: 2026-09-15. Describe el árbol de trabajo actual.

## Correo SMTP

La recuperacion de contrasena usa `ConfiguracionSmtpEmpresaService` y Java Mail. La configuracion efectiva se obtiene de parametros de la empresa. Deben definirse host, puerto, usuario, secreto, remitente y seguridad segun el proveedor. Los secretos se almacenan cifrados y se presentan enmascarados.

## WhatsApp

Existen dos entradas publicas:

- Meta: `/webhooks/meta/whatsapp`, con verificacion `GET` y eventos `POST`.
- Twilio: `/webhooks/twilio/whatsapp`, formulario `POST`.

La recepcion normaliza el mensaje, identifica empresa/canal, evita duplicados por id externo y lo coloca en bandeja o conversacion. `ConfiguracionWhatsappEmpresaService` resuelve proveedor y credenciales. El envio de texto usa el proveedor configurado y registra destinatario, id externo y estado.

No deben registrarse tokens de Meta, credenciales Twilio ni contenido sensible innecesario.

## Codigos QR

ZXing genera PNG para una posicion publica. El QR codifica la URL con token regenerable, no los datos internos del pedido. La imagen descargada incorpora como texto ubicacion, fila y columna. Regenerar invalida el acceso mediante el token anterior.

## Redsys/Bizum: pagos de pedidos públicos

El cliente puede elegir Bizum en el catálogo público si su empresa tiene PAGO_BIZUM_ACTIVO, configuración Redsys válida y APP_PUBLIC_API_URL y APP_PUBLIC_WEB_URL HTTPS públicas. Si PAGO_BIZUM_OBLIGATORIO es true se impide el pedido sin cobro. Las compras a proveedores son pagos salientes, por lo que no comparten este flujo de cobro al cliente; se reevalúa cualquier desarrollo equivalente según la directiva recíproca Ventas/Compras.

Al iniciar el cobro se calcula el importe en servidor, se crea el pedido PENDIENTE_PAGO y se reserva el stock. No se asigna a agenda ni se factura. Una clave de petición UUID por empresa evita duplicar el pedido al reintentar. El formulario firmado HMAC_SHA512_V2 redirige al entorno configurado de Redsys con DS_MERCHANT_PAYMETHODS=z. La URL pública del backend recibe la notificación; el retorno del navegador solo consulta el estado y nunca marca un cobro.

La notificación verifica firma, referencia, importe, moneda 978, comercio, terminal y tipo 0 antes de cambiar estado. Un cobro confirmado pasa a COBRADO_PENDIENTE y un procesador reintenta de forma transaccional la asignación y factura hasta PAGADO. Repetir la notificación no repite el cobro ni la reserva. Rechazo, cancelación y caducidad a los 30 minutos liberan stock exactamente una vez. Un cobro tardío después de liberar el pedido queda como COBRADO_REVISION para intervención humana y no prepara el pedido automáticamente. Los pedidos ligados al pago bloquean cambios documentales manuales y la marca manual de Pagado.

PAGO_BIZUM_CLAVE se guarda cifrada por empresa. La operación almacena una instantánea cifrada para verificar notificaciones durante la rotación de claves. No deben escribirse claves, tokens de operación ni el formulario firmado en registros de aplicación. Los tokens de consulta/cancelación pública son capacidades de 64 caracteres; solo se entregan al cliente que inicia la operación. La Gestión de pagos del jefe/administrador muestra únicamente los datos de su empresa.

Configuración por empresa en parámetros VENTAS: PAGO_BIZUM_ACTIVO (false inicial), PAGO_BIZUM_PASARELA=REDSYS, PAGO_BIZUM_ENTORNO=PRUEBAS o PRODUCCION, PAGO_BIZUM_COMERCIO (FUC de 9 cifras), PAGO_BIZUM_TERMINAL, PAGO_BIZUM_CLAVE (secreta), PAGO_BIZUM_BANCO (informativo), PAGO_BIZUM_OBLIGATORIO (false inicial). APP_PUBLIC_API_URL y APP_PUBLIC_WEB_URL son bases HTTPS públicas sin barra final; localhost no sirve para notificaciones. Crear la tabla con [migración de pagos](../database/migrations/20260928_pagos_bizum.sql) antes de activar. Para probar, obtener del banco FUC, terminal y clave de pruebas con Bizum habilitado, configurar las dos URL y activar solo PRUEBAS. Mantener desactivado PRODUCCION hasta completar la prueba bancaria extremo a extremo, incluyendo rechazo, notificación duplicada y revisión de abonos.

Las devoluciones y la conciliación externa automática todavía no están implementadas. COBRADO_REVISION exige comparar con el panel Redsys y resolver manualmente una devolución o un nuevo pedido; nunca se asume que el retorno web confirma un ingreso. Se ha contrastado la firma con el [vector oficial Redsys](https://pagosonline.redsys.es/desarrolladores-inicio/documentacion-operativa/firmar-una-operacion/) y los campos Bizum con la [guía de Redsys](https://pagosonline.redsys.es/desarrolladores-inicio/documentacion-otros-metodos-de-pago/desarrolladores-bizum-1/).

## Devoluciones de Bizum y contraste bancario

Ventas > Gestión de Ventas > Pagos Bizum permite seleccionar un cobro y preparar una devolución total o parcial. Se exige cobro confirmado (PAGADO, COBRADO_PENDIENTE o COBRADO_REVISION), motivo e importe positivo de hasta dos decimales. La suma de devoluciones aceptadas y solicitudes preparadas/enviadas/inciertas no puede superar el cobro. Una clave UUID por solicitud evita duplicados; la empresa y el jefe/administrador con permiso de Ventas se validan en el backend. Cancelar solo es posible antes del envío.

El envío a Redsys está implementado exclusivamente en PRUEBAS: usa la referencia original, tipo de transacción 3, la clave cifrada del cobro original, importe en céntimos y firma HMAC_SHA512_V2. Solo una respuesta REST firmada que coincida en referencia, importe, divisa, comercio y terminal puede registrar ACEPTADA (código 0900) o RECHAZADA. Los errores de red y respuestas no verificables quedan INCIERTA; no se reintentan automáticamente, pues Redsys podría haber ejecutado la devolución. ENVIANDO también requiere contraste si el proceso se interrumpe. Producción permanece bloqueada en este flujo.

La pantalla calcula cobrado, devuelto, comprometido y saldo disponible. El estado REQUIERE_CONTRASTE identifica respuestas inciertas y cobros tardíos. La aplicación aún no dispone de extracto bancario o consulta de operaciones de Redsys: los importes locales firmados no equivalen a conciliación bancaria externa. La persona responsable deberá contrastar esas operaciones en el portal antes de resolverlas; no se marca manualmente una devolución como aceptada sin evidencia bancaria. El abono no modifica automáticamente la factura ni el estado histórico de que el pedido fue pagado.

La [migración de devoluciones](../database/migrations/20260928_devoluciones_bizum.sql) añade el libro de solicitudes y conserva el entorno original del cobro. La operativa se apoya en la [documentación oficial de devoluciones Redsys](https://pagosonline.redsys.es/desarrolladores-inicio/documentacion-operativa/devolver-o-anular-un-pago/). Falta probar cobro, devolución parcial, devolución total y rechazo contra Redsys de pruebas, y después definir la conciliación externa y el tratamiento contable para producción.

## Verificación y guías

Esta revisión constata adaptadores y configuración en las fuentes; no certifica credenciales, cuentas ni entregas reales de proveedores externos. Consulte las guías de [Meta](../../docs/comunicaciones-whatsapp-meta.md), [Twilio](../../docs/GUIA_CONFIGURACION_TWILIO_WHATSAPP.md) y [parámetros](../../docs/MANUAL_PARAMETROS_CLIENTE.md). El código de envío existe; la disponibilidad efectiva depende de la configuración y del proveedor.

## Contacto de la empresa

Teléfono y Correo electrónico de Empresa son la fuente de direcciones para comunicaciones (BE-DIR-051). Twilio usa empTel y SMTP usa empEma; Meta exige correspondencia entre el teléfono receptor y Empresa, además del identificador técnico. El servicio común rechaza teléfonos ambiguos entre empresas. La recepción de correo y el asistente de pedidos no se activan únicamente rellenando estos campos.

La prueba actual de Meta corresponde exclusivamente a Empresa 1, con teléfono +15551827444. Las demás empresas conservan la capacidad de configuración, con teléfono, correo y valores de WhatsApp/Twilio vacíos. La migración 20260926_contacto_comunicaciones_empresa.sql elimina los parámetros duplicados de direcciones; no contiene secretos.

La migración 20260926_parametros_meta_por_empresa.sql completa los siete parámetros técnicos de Meta en todas las empresas existentes: proveedor, identificador de número, cuenta empresarial, token de acceso, versión API, secreto de aplicación y token de verificación. Solo crea los ausentes, vacíos y activos; conserva los valores existentes y puede reejecutarse sin duplicados. Empresa 1 queda preparada para que el usuario complete sus credenciales.
