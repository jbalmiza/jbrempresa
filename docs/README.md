# Documentación de GreenSaaS

Estado: índice principal vigente. Última revisión estructural: 2026-09-24.

Este índice distingue la documentación que describe el sistema actual, las normas de desarrollo, el trabajo pendiente y el historial. Si dos documentos discrepan, prevalecen las directivas para las normas permanentes y el documento temático vigente para el comportamiento funcional.

## Empezar aquí

- [Visión del producto](VISION_PRODUCTO.md): propósito, alcance y límites generales.
- [Glosario](GLOSARIO.md): significado común de los conceptos principales.
- [Guía de uso](../frontend/docs/GUIA_USO.md): recorrido funcional para usuarios.
- [Configurar WhatsApp con Meta: primeros pasos](GUIA_WHATSAPP_META_PRIMEROS_PASOS.md): parámetros, origen de cada valor y prueba de recepción y respuesta.
- [Módulos y estado funcional](../backend/docs/MODULOS.md): capacidades disponibles por módulo.
- [Limitaciones conocidas](../backend/docs/LIMITACIONES.md): diferencias comprobadas y trabajo pendiente.
- [Hoja de ruta](ROADMAP.md): evolución prevista sin presentar objetivos como funciones terminadas.

## Normas y gobierno

- [Gobierno de la documentación](GOBIERNO_DOCUMENTAL.md): fuentes de verdad, mantenimiento y criterios para crear documentos.
- [Instrucciones de trabajo](../AGENTS.md): reglas obligatorias del repositorio.
- [Directivas frontend](../frontend/docs/DIRECTIVAS.md): normas funcionales y visuales.
- [Directivas backend](../backend/docs/DIRECTIVAS.md): normas de datos, seguridad y procesos.

Los registros `CAMBIOS.md` son históricos. Sirven para saber qué se modificó, pero nunca sustituyen la explicación vigente de una función.

## Documentación funcional

- [Guía de uso](../frontend/docs/GUIA_USO.md)
- [Catálogo y experiencia de pedido](../frontend/docs/CATALOGO.md)
- [Promociones en la interfaz](../frontend/docs/PROMOCIONES.md)
- [Gestión de Inventario](../frontend/docs/INVENTARIO.md)
- [Avisos y alertas](../frontend/docs/AVISOS_ALERTAS.md)
- [Mensajería interna](../frontend/docs/MENSAJERIA_INTERNA.md)
- [Recursos y agendas](../frontend/docs/RECURSOS.md)
- [Relaciones entre empresas](../frontend/docs/RELACIONES_EMPRESA.md)
- [Manual de parámetros por empresa](MANUAL_PARAMETROS_CLIENTE.md)

## Referencia frontend

- [Índice frontend](../frontend/docs/README.md)
- [Arquitectura y componentes compartidos](../frontend/docs/COMPONENTES.md)
- [Rutas Angular](../frontend/docs/RUTAS.md) — inventario generado.
- [Tablas configurables](../frontend/docs/TABLAS.md)
- [Configuración de módulos](../frontend/docs/MODULOS_APLICACION.md)
- [Cambios frontend](../frontend/docs/CAMBIOS.md) — historial.

## Referencia backend

- [Índice backend](../backend/docs/README.md)
- [Arquitectura](../backend/docs/ARQUITECTURA.md)
- [Contrato API](../backend/docs/API.md)
- [Inventario de endpoints](../backend/docs/API_INVENTARIO.md) — generado.
- [Modelo de datos](../backend/docs/MODELO_DATOS.md)
- [Inventario de productos y componentes](../backend/docs/INVENTARIO.md)
- [Inventario de entidades](../backend/docs/MODELO_INVENTARIO.md) — generado.
- [Seguridad y autorización](../backend/docs/SEGURIDAD.md)
- [Pruebas](../backend/docs/PRUEBAS.md)
- [Cambios backend](../backend/docs/CAMBIOS.md) — historial.
- [Archivo histórico](historico/README.md) — documentos sustituidos, sin autoridad vigente.

## Operación e integraciones

- [Arranque, mantenimiento y recuperación](../backend/docs/OPERACION.md)
- [Configuración y variables](../backend/docs/CONFIGURACION.md)
- [Datos de demostración](../backend/docs/DATOS_DEMO.md)
- [Secretos locales](../SECRETOS.md) — inventario local no versionado; nunca contiene valores en documentación pública.
- [Integraciones](../backend/docs/INTEGRACIONES.md)
- [Comunicaciones externas](../backend/docs/COMUNICACIONES.md)
- [Ficheros, adjuntos e imágenes](../backend/docs/FICHEROS_IMAGENES.md)
- [Twilio para WhatsApp](GUIA_CONFIGURACION_TWILIO_WHATSAPP.md)
- [Meta para WhatsApp](comunicaciones-whatsapp-meta.md)

## Comprobación

Desde la raíz:

```powershell
node docs/verificar-documentacion.mjs
```

Después de cambiar controladores, entidades o rutas:

```powershell
node docs/verificar-documentacion.mjs --generar
node docs/verificar-documentacion.mjs
```

La comprobación debe terminar sin inventarios atrasados, documentos fuera de índice, enlaces rotos ni caracteres dañados.
