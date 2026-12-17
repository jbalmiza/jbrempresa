# Configurar WhatsApp con Meta: primeros pasos

Esta guía sirve para conectar **una empresa** de la aplicación con **WhatsApp Cloud API de Meta** y comprobar que llegan mensajes. Repite la configuración para cada empresa que vaya a utilizar otro número. Necesitas acceso a la configuración de la empresa en GreenSaaS y a su aplicación en [Meta for Developers](https://developers.facebook.com/apps/).

> El número de prueba de Meta es el **remitente de la empresa durante las pruebas**. Tu WhatsApp personal puede ser el **destinatario** de prueba; recibir allí un mensaje no convierte tu número personal en el número de la empresa. Para enviar y recibir en producción habrá que registrar el número propio de la empresa en Meta.

## 1. Identifica los tres números y datos de Meta

En Meta, abre tu aplicación y entra en **Casos de uso → Conectar en WhatsApp → Configuración básica → Paso 1. Probar**. Según la versión del panel, puede aparecer como **WhatsApp → API Setup / Getting Started**. Ahí verás:

- **Número de test**: teléfono visible desde el que Meta enviará mensajes. Cópialo con prefijo internacional, por ejemplo `+15550000000` (ejemplo ficticio).
- **Phone Number ID**: identificador numérico técnico de ese número. No es un teléfono ni el ID de la aplicación.
- **Identificador de la cuenta de WhatsApp Business** o **WABA ID**: identifica la cuenta empresarial, no el número.
- **Identificador de acceso**: pulsa **Generar identificador** para obtener el token temporal de prueba. Este valor es secreto; no lo compartas en capturas ni lo guardes en documentos.

En **Destinatario**, añade y verifica tu teléfono personal, si Meta te lo solicita. Envía el mensaje de prueba desde el panel y comprueba que llega a tu WhatsApp personal. Esta prueba solo verifica el envío **desde Meta**; aún no comprueba la conexión con GreenSaaS.

## 2. Rellena el teléfono de la empresa en GreenSaaS

Ve a **Administración → Registro → Empresas**. Selecciona **tu empresa**, pulsa **Modificar** y escribe en **Teléfono** el **Número de test** del paso anterior, con prefijo internacional. Guarda. Cuando pases a producción, sustituye ese teléfono por el número definitivo registrado en Meta.

El teléfono de Empresa debe corresponder al número visible que Meta comunica al webhook y no puede estar duplicado en otra empresa: así la aplicación sabe a cuál pertenece cada mensaje. **No pongas aquí el Phone Number ID.**

**Correo electrónico** también está en la ficha de Empresa. Puedes completarlo para otras comunicaciones, pero **no es necesario para WhatsApp**. Ni el teléfono ni el correo se repiten como parámetros técnicos.

## 3. Rellena los parámetros de la misma empresa

Ve a **Administración → Parametrización → Parámetros** (también existe **Comunicaciones → Configuración → Parámetros**). Pulsa **Consultar**, filtra por el código `WHATSAPP_` y localiza las filas de **tu Id Empresa** y del módulo `COMUNICACIONES`. Selecciona **una fila**, pulsa **Modificar**, cambia **Valor** y pulsa **Actualizar**. Repite para cada fila. Si una fila no existe, usa **Insertar** con `Módulo=COMUNICACIONES`, el código exacto y una descripción; verifica antes que no esté en otra página de la tabla.

| Código en la columna **Código** | Qué escribir en **Valor** | Dónde encontrarlo |
|---|---|---|
| `WHATSAPP_PROVEEDOR` | `META` | Escribe literalmente `META` para elegir esta integración. |
| `WHATSAPP_PHONE_NUMBER_ID` | El **Phone Number ID** numérico. | Meta → **Paso 1. Probar** → debajo del **Número de test**. |
| `WHATSAPP_BUSINESS_ACCOUNT_ID` | El **WABA ID** numérico. | Meta → **Paso 1. Probar** → **Identificador de la cuenta de WhatsApp Business**. Se conserva para la configuración; el envío actual usa el Phone Number ID. |
| `WHATSAPP_ACCESS_TOKEN` | El **identificador de acceso** completo. | Meta → **Paso 1. Probar** → **Generar identificador**. El de prueba suele caducar a las 24 horas; para uso continuado genera un token de usuario del sistema en Meta Business Settings. |
| `WHATSAPP_GRAPH_API_VERSION` | La versión con `v`, por ejemplo `vXX.X` según tu panel; no escribas este ejemplo literalmente. | Copia el fragmento situado entre `graph.facebook.com/` y el siguiente `/` del ejemplo de llamada API que muestra Meta. |
| `WHATSAPP_APP_SECRET` | El **secreto de la aplicación** completo. | Meta → **Configuración de la aplicación → Básica → Secreto de la aplicación**; pulsa **Mostrar** si procede. No es el ID de la aplicación. |
| `WHATSAPP_WEBHOOK_VERIFY_TOKEN` | Una cadena larga y aleatoria creada por ti, distinta de los otros secretos. | No te la da Meta: la eliges aquí y escribes **exactamente la misma** en Meta al configurar el webhook. |

Los tres valores secretos (`ACCESS_TOKEN`, `APP_SECRET` y `WEBHOOK_VERIFY_TOKEN`) se guardan cifrados y aparecen como `********` en consultas posteriores. Eso significa que ya hay un valor; para sustituirlo, escribe el nuevo. No copies `********` como si fuera una credencial. No pegues estos secretos en incidencias, capturas, conversaciones o archivos del repositorio.

## 4. Conecta el webhook de Meta

Meta necesita llamar al **backend de GreenSaaS** a través de una URL pública con **HTTPS**. `localhost` no sirve como URL de Meta. Si ejecutas la aplicación en tu ordenador, primero publica temporalmente el backend mediante un túnel HTTPS estable durante la prueba; si ya está desplegado, utiliza su dominio público. La URL es:

```text
https://TU-DOMINIO-PUBLICO/webhooks/meta/whatsapp
```

En el panel de Meta, abre la configuración de **WhatsApp → Webhooks** de tu aplicación (el nombre del menú puede variar). Escribe esa URL como **URL de devolución de llamada / Callback URL** y el valor de `WHATSAPP_WEBHOOK_VERIFY_TOKEN` como **token de verificación / Verify Token**. Pulsa **Verificar y guardar**. Después suscríbete al campo **`messages`**. Para recibir eventos de una cuenta WABA, la aplicación de Meta debe estar suscrita a esa cuenta; si el panel no lo resuelve durante la configuración, pide a quien administra Meta que compruebe la suscripción de la WABA.

Cuando cambia el dominio del túnel, también debes actualizar la URL en Meta. La URL pública debe dirigir al backend y permitir que Meta alcance el webhook sin inicio de sesión; los mensajes entrantes se autentican con la firma que verifica `WHATSAPP_APP_SECRET`.

## 5. Comprueba que funciona en ambos sentidos

1. Desde tu WhatsApp personal verificado, envía un texto al **Número de test** de Meta.
2. En GreenSaaS, entra en **Comunicaciones → Registro → Bandeja de Entrada** o **Conversaciones** y comprueba que aparece en la empresa correcta.
3. Abre esa conversación en GreenSaaS y responde con un texto. Comprueba que llega a tu WhatsApp personal.

Si el mensaje enviado desde Meta llegó a tu móvil pero no aparece nada en GreenSaaS, todavía falta la **recepción por webhook**. Si aparece el mensaje entrante pero falla la respuesta, revisa el **token de acceso**, su caducidad, la **versión Graph** y el **Phone Number ID**.

## Problemas habituales

- **Meta no verifica el webhook:** comprueba HTTPS público, backend encendido, URL exacta y que el token de verificación coincida carácter por carácter.
- **El webhook está verificado, pero no entran mensajes:** comprueba la suscripción a `messages` y a la WABA; compara el teléfono visible de Meta con **Teléfono** de Empresa, verifica que el **Phone Number ID** sea el del mismo número y revisa `WHATSAPP_APP_SECRET`.
- **La respuesta deja de funcionar tras unas horas:** el token generado para probar es temporal. Sustitúyelo por otro válido; para un servicio continuo, configura en Meta Business Settings un **usuario del sistema** con acceso a la aplicación y a la WABA y genera su token con `whatsapp_business_messaging` y `whatsapp_business_management`.
- **No aparece un pedido automáticamente:** esta configuración conecta recepción y respuesta de mensajes; convertir conversaciones en pedidos requiere una función adicional y no se activa rellenando parámetros.

La [documentación técnica de la integración](comunicaciones-whatsapp-meta.md) explica el contrato del webhook. El [manual general de parámetros](MANUAL_PARAMETROS_CLIENTE.md) reúne el resto de códigos de la aplicación.

Fuentes de Meta: [colección oficial de WhatsApp Cloud API](https://www.postman.com/meta/whatsapp-business-platform/documentation/wlk6lh4/whatsapp-cloud-api) (tokens, identificadores y permisos) y [suscripciones de webhooks](https://www.postman.com/meta/whatsapp-business-platform/folder/ozgs3jn/webhook-subscriptions).
