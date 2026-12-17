# Promociones en la interfaz

Estado: comportamiento vigente. Revisión: 2026-09-24.

Registro y Gestión comparten estructura, campos y presentación. Registro mantiene el maestro; Gestión permite consulta, baja, reactivación e histórico conforme a las directivas.

El formulario configura nombre, descripción, tipo de beneficio, vigencia, días, horario, ámbito, cantidad, valor, canales, repetición y acumulación. Los ámbitos por tipo o producto utilizan selectores descriptivos y no solicitan identificadores técnicos al usuario.

## Catálogo y pedidos

Las promociones activas, vigentes y compatibles con el canal aparecen en la categoría Promociones del catálogo. La tarjeta utiliza la imagen principal gestionada desde Adjuntos.

La cesta recalcula la promoción al cambiar productos, cantidades o componentes. Muestra promociones aplicadas, ahorro y total. El backend repite el cálculo antes de guardar el pedido.

En una promoción de precio fijo, el cálculo utiliza el precio completo de los productos personalizados. Los componentes añadidos incrementan el descuento de la promoción y no alteran el importe promocional configurado. En los demás tipos, el motor aplica la regla registrada sobre las unidades compatibles.

## Productos concretos

El ámbito Productos concretos utiliza una lista de selecciones individuales. Cada producto puede añadirse o retirarse sin editar identificadores técnicos.

El contrato técnico se describe en [Promociones backend](../../backend/docs/PROMOCIONES.md).