# Gobierno de la documentación

Estado: norma vigente. Revisión: 2026-09-24.

## Fuentes de verdad

- `docs/README.md` es la única entrada general.
- `frontend/docs/README.md` y `backend/docs/README.md` inventarían toda la documentación activa de cada proyecto.
- `DIRECTIVAS.md` contiene las normas permanentes.
- Cada materia tiene un documento temático vigente. El frontend describe experiencia y presentación; el backend describe reglas, persistencia y contrato.
- `CAMBIOS.md` conserva el historial y las verificaciones, pero no define el comportamiento vigente.
- `LIMITACIONES.md` contiene diferencias actuales comprobadas. `ROADMAP.md` contiene objetivos futuros.

## Consulta desde la aplicación

La ventana de Módulos ofrece un acceso discreto al visor documental. El visor abre en una pestaña nueva, presenta la jerarquía General, Frontend y Backend, y muestra el documento seleccionado sin modificarlo. El botón Volver cierra esa pestaña.

El visor consume las mismas fuentes Markdown de este repositorio, empaquetadas por el backend durante la compilación. No mantiene copias funcionales paralelas. Los documentos archivados bajo `docs/historico/` quedan fuera del visor.

## Mantenimiento obligatorio

Cuando un desarrollo cambia un comportamiento documentado:

1. Actualizar el documento temático vigente.
2. Actualizar frontend y backend si cambia su contrato.
3. Eliminar del documento vigente las afirmaciones sustituidas; no acumular fases incompatibles.
4. Registrar un resumen en `CAMBIOS.md`.
5. Regenerar inventarios cuando cambien rutas, controladores o entidades.
6. Incorporar cualquier documento nuevo a su índice en el mismo cambio.
7. Ejecutar `node docs/verificar-documentacion.mjs` antes de finalizar.

## Criterio para crear un documento

Solo se crea un documento nuevo si tiene una materia, audiencia y responsable de mantenimiento distintos de los existentes. No se crean documentos de redirección, planes paralelos, resúmenes que compitan con la fuente vigente ni archivos vacíos para trabajo futuro.

Los documentos se guardan en UTF-8. Una sustitución funcional elimina o archiva el contenido obsoleto en el mismo cambio.

## Contenido que no debe inventarse

Si una función no se ha comprobado, se documenta como pendiente o no verificada. No se completa una especificación deduciendo detalles que el código, las directivas o una decisión confirmada no respaldan.
