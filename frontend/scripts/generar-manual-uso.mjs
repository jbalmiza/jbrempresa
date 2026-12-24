import fs from 'node:fs';
import path from 'node:path';
import ts from 'typescript';
import {parseFragment} from 'parse5';

const raiz=path.resolve(import.meta.dirname,'..');
const origen=path.join(raiz,'src/app/app.routes.ts');
const destino=path.join(raiz,'src/app/manual/manual-uso.generado.ts');
const rutaFuente=fs.readFileSync(origen,'utf8');
const arbol=ts.createSourceFile(origen,rutaFuente,ts.ScriptTarget.Latest,true);
const importaciones=new Map();
for(const nodo of arbol.statements){
 if(!ts.isImportDeclaration(nodo)||!nodo.importClause?.namedBindings||!ts.isNamedImports(nodo.importClause.namedBindings))continue;
 for(const elemento of nodo.importClause.namedBindings.elements)importaciones.set(elemento.name.text,nodo.moduleSpecifier.text);
}
const propiedad=(obj,nombre)=>obj.properties.find(p=>ts.isPropertyAssignment(p)&&p.name.getText(arbol).replaceAll(/["']/g,'')===nombre)?.initializer;
const literal=nodo=>nodo&&ts.isStringLiteral(nodo)?nodo.text:'';
const rutas=[];
function visitar(nodo){
 if(ts.isVariableDeclaration(nodo)&&nodo.name.getText(arbol)==='routes'&&nodo.initializer&&ts.isArrayLiteralExpression(nodo.initializer)){
  for(const item of nodo.initializer.elements){
   if(!ts.isObjectLiteralExpression(item))continue;
   const ruta=literal(propiedad(item,'path'));
   const componente=propiedad(item,'component')?.getText(arbol);
   if(!ruta||!componente||!importaciones.has(componente))continue;
   const datos=propiedad(item,'data');
   const info=datos&&ts.isObjectLiteralExpression(datos)?{
    gestion:propiedad(datos,'gestion')?.getText(arbol)==='true'||propiedad(datos,'modoGestion')?.getText(arbol)==='true',
    tipo:literal(propiedad(datos,'tipo')),
    registroEmpleado:propiedad(datos,'registroEmpleado')?.getText(arbol)==='true',
   }:{gestion:false,tipo:'',registroEmpleado:false};
   rutas.push({ruta,titulo:literal(propiedad(item,'title'))||ruta,componente,info});
  }
 }
 ts.forEachChild(nodo,visitar);
}
visitar(arbol);
const excluir=new Set(['accesoLogin','documentacion','documentacion/manual','pago/bizum/:token','catalogo/:token']);
const cache=new Map();
const atributo=(n,nombre)=>n.attrs?.find(a=>a.name===nombre)?.value||'';
const hijos=n=>n.childNodes||[];
const texto=n=>n.nodeName==='#text'?n.value:hijos(n).map(texto).join(' ');
const limpio=s=>s.replace(/\{\{[\s\S]*?\}\}/g,' ').replace(/\s+/g,' ').replace(/\s*\*\s*$/,'').trim();
const nodos=(n,predicado,resultado=[])=>{if(predicado(n))resultado.push(n);for(const h of hijos(n))nodos(h,predicado,resultado);return resultado};
const clases=n=>atributo(n,'class').split(/\s+/);
function plantilla(componente){
 if(cache.has(componente))return cache.get(componente);
 const importacion=importaciones.get(componente);
 const archivo=path.resolve(path.dirname(origen),importacion+'.ts');
 if(!fs.existsSync(archivo))return null;
 const fuente=fs.readFileSync(archivo,'utf8');
 const match=fuente.match(/templateUrl\s*:\s*['"]([^'"]+)/);
 const html=match?path.resolve(path.dirname(archivo),match[1]):'';
 if(!html||!fs.existsSync(html))return null;
 const contenido=fs.readFileSync(html,'utf8');
 const dom=parseFragment(contenido);
 const resultado={dom,contenido,fuente};cache.set(componente,resultado);return resultado;
}
function grupoFormulario(n,contexto){
 let actual=n.parentNode;
 while(actual){
  if(clases(actual).some(c=>/form-grupo|formulario|grupo-datos|datos-identificacion|datos-movimiento/.test(c))){
   const titulo=nodos(actual,x=>visible(x,contexto)&&(x.tagName==='h2'||x.tagName==='h3'||x.tagName==='legend'||x.tagName==='label'&&clases(x).includes('titulo')))[0];
   const bruto=titulo?texto(titulo):'';
   const nombre=limpio(bruto.replace(/\{\{\s*esCompra\s*\?\s*'([^']+)'\s*:\s*'([^']+)'\s*\}\}/g,(_,compra,venta)=>contexto.esCompra?compra:venta));
   if(/^de\s+\S/i.test(nombre)&&/tipoMovimiento/i.test(bruto))return 'Datos del movimiento';
   if(/^Caja\s*·$/.test(nombre))return 'Apertura de caja';
   if(/^Operatividad\s*·$/.test(nombre))return 'Operatividad del recurso';
   return nombre||'Campos del formulario';
  }
  actual=actual.parentNode;
 }
 return 'Campos generales';
}
const desconocido=Symbol('condicion desconocida');
function evaluar(n,contexto){
 if(ts.isParenthesizedExpression(n))return evaluar(n.expression,contexto);
 if(n.kind===ts.SyntaxKind.TrueKeyword)return true;
 if(n.kind===ts.SyntaxKind.FalseKeyword)return false;
 if(ts.isStringLiteral(n))return n.text;
 if(ts.isIdentifier(n))return Object.hasOwn(contexto,n.text)?contexto[n.text]:desconocido;
 if(ts.isPrefixUnaryExpression(n)&&n.operator===ts.SyntaxKind.ExclamationToken){const v=evaluar(n.operand,contexto);return v===desconocido?desconocido:!v}
 if(ts.isBinaryExpression(n)){
  const a=evaluar(n.left,contexto),b=evaluar(n.right,contexto),op=n.operatorToken.kind;
  if(op===ts.SyntaxKind.AmpersandAmpersandToken)return a===false||b===false?false:a===true&&b===true?true:desconocido;
  if(op===ts.SyntaxKind.BarBarToken)return a===true||b===true?true:a===false&&b===false?false:desconocido;
  if([ts.SyntaxKind.EqualsEqualsEqualsToken,ts.SyntaxKind.EqualsEqualsToken].includes(op))return a===desconocido||b===desconocido?desconocido:a===b;
  if([ts.SyntaxKind.ExclamationEqualsEqualsToken,ts.SyntaxKind.ExclamationEqualsToken].includes(op))return a===desconocido||b===desconocido?desconocido:a!==b;
 }
 return desconocido;
}
function visible(n,contexto){
 let actual=n;
 while(actual){
  const condicion=atributo(actual,'*ngif')||atributo(actual,'[ngif]');
  if(condicion){
   const expresion=ts.createSourceFile('condicion.ts',`const visible=(${condicion});`,ts.ScriptTarget.Latest,true);
   const asignacion=expresion.statements[0]?.declarationList?.declarations?.[0]?.initializer;
   if(asignacion&&evaluar(asignacion,contexto)===false)return false;
  }
  actual=actual.parentNode;
 }
 return true;
}
function descripcionCampo(control,nombre){
 const tipo=atributo(control,'type');
 const deshabilitado=control.attrs?.some(a=>a.name==='disabled');
 const deshabilitadoCondicional=control.attrs?.some(a=>a.name==='[disabled]');
 const obligatorio=control.attrs?.some(a=>a.name==='required');
 const obligatorioCondicional=control.attrs?.some(a=>a.name==='[required]');
 const especifico=[
  [/correo|e-mail|email/i,'Indique una dirección de correo electrónico.'],
  [/teléfono|móvil|whatsapp/i,'Indique el número de contacto correspondiente.'],
  [/contraseña|clave/i,'Introduzca la clave solicitada.'],
  [/observaciones|descripción|mensaje|causa/i,'Escriba la información que debe acompañar al registro.'],
  [/importe|precio|total|descuento|iva|cantidad/i,'Indique el importe o cantidad correspondiente.'],
  [/fecha|hora|inicio|fin/i,'Indique la fecha u hora correspondiente.'],
  [/dirección|domicilio|ubicación/i,'Indique la localización correspondiente.'],
  [/nombre|título|denominación/i,'Escriba el nombre con el que se identificará este dato.'],
 ];
 const base=deshabilitado?'Dato informativo; no se edita aquí.':tipo==='checkbox'?'Marque o desmarque esta opción.':control.tagName==='select'?'Elija una de las opciones disponibles.':especifico.find(([patron])=>patron.test(nombre))?.[1]|| (tipo==='date'||tipo==='datetime-local'||tipo==='time'?'Indique la fecha u hora correspondiente.':tipo==='number'?'Indique un valor numérico.':control.tagName==='textarea'?'Escriba el texto correspondiente.':'Introduzca el dato correspondiente.');
 const opciones=control.tagName==='select'?nodos(control,n=>n.tagName==='option').map(o=>limpio(texto(o))).filter(Boolean).slice(0,10):[];
 const detalle=opciones.length>1?` Opciones: ${opciones.join(', ')}.`:'';
 const limite=atributo(control,'maxlength');
 return base+detalle+(limite?` Máximo ${limite} caracteres.`:'')+(deshabilitadoCondicional?' La edición depende del modo o perfil.':'')+(obligatorio?' Es obligatorio para guardar.':obligatorioCondicional?' Puede ser obligatorio según la operación.':'');
}
function campos(dom,contexto){
 const resultado=new Map();
 for(const etiqueta of nodos(dom,n=>n.tagName==='label')){
  let nombre=limpio(texto(etiqueta));
  if(!visible(etiqueta,contexto))continue;
  if(!nombre||/^[·•–—-]+$/.test(nombre)||nombre.length>90||clases(etiqueta).includes('titulo'))continue;
  const contenedor=etiqueta.parentNode;
  const esControl=n=>['input','select','textarea','selectorbusqueda'].includes(n.tagName);
  const control=nodos(etiqueta,esControl)[0]||nodos(contenedor,esControl)[0];
  if(!control||atributo(control,'type')==='hidden')continue;
  const grupo=grupoFormulario(etiqueta,contexto);
  if(!resultado.has(grupo))resultado.set(grupo,new Map());
  resultado.get(grupo).set(nombre,descripcionCampo(control,nombre));
 }
 return [...resultado].map(([grupo,items])=>({grupo,items:[...items].map(([nombre,descripcion])=>({nombre,descripcion}))}));
}
function plantillaCompartida(nombre){
 const archivo=path.join(raiz,'src/app/components',nombre,`${nombre}.html`);
 return fs.existsSync(archivo)?parseFragment(fs.readFileSync(archivo,'utf8')):null;
}
const descripcionesAccion=[
 [/^configuración$/i,'Muestra los ajustes de publicación y el enlace corto del catálogo.'],
 [/^códigos qr$/i,'Muestra las posiciones registradas y sus códigos QR.'],
 [/^vista previa$/i,'Muestra el enlace y las opciones de vista previa del catálogo.'],
 [/^confirmar$/i,'Guarda la baja o reactivación con la causa indicada.'],
 [/^registrar entrada$/i,'Guarda el mensaje recibido con los datos del formulario.'],
 [/^crear persona$/i,'Crea la persona con los datos de identificación y contacto introducidos.'],
 [/^crear conversación nueva$/i,'Abre una conversación nueva para el mensaje recibido.'],
 [/^vincular$/i,'Relaciona el mensaje recibido con la persona o conversación elegida.'],
 [/^asignar$/i,'Asigna la conversación al usuario o área seleccionados.'],
 [/^registrar mensaje$/i,'Añade el mensaje redactado a la conversación.'],
 [/^pendiente de usuario$/i,'Marca la conversación como pendiente de actuación del usuario.'],
 [/^pendiente del cliente$/i,'Marca la conversación como pendiente de respuesta del cliente.'],
 [/^resolver$/i,'Marca la conversación como resuelta.'],
 [/^aprobar y registrar salida$/i,'Aprueba la respuesta propuesta y la registra como salida.'],
 [/^rechazar$/i,'Rechaza la respuesta propuesta y devuelve la conversación a revisión.'],
 [/^cancelar solicitud$/i,'Cancela la solicitud de devolución que todavía no se ha enviado.'],
 [/^enviar a redsys de pruebas$/i,'Envía la devolución preparada a la pasarela de pruebas.'],
 [/^documentación(?: ↗)?$/i,'Abre el acceso a la documentación disponible.'],
 [/^manual de uso$/i,'Abre el índice completo de este manual.'],
 [/alérgenos/i,'Muestra los alérgenos del producto seleccionado.'],
 [/^ver pedido$/i,'Abre el pedido registrado para consultar sus datos.'],
 [/^personalizar quitados/i,'Abre la selección de ingredientes para quitar o añadir.'],
 [/^restablecer$/i,'Recupera la selección inicial de ingredientes.'],
 [/^aplicar$/i,'Aplica la selección de ingredientes al producto.'],
 [/^actualizar precio de compra con componentes$/i,'Recalcula el coste de compra a partir de los componentes configurados.'],
 [/^calcular precio de venta desde compra$/i,'Calcula el precio de venta tomando como base el coste de compra.'],
 [/^calcular precio de compra desde venta$/i,'Estima el coste de compra tomando como base el precio de venta.'],
 [/^descargar qr$/i,'Descarga el código QR de la posición elegida.'],
 [/^editar$/i,'Carga los datos del elemento elegido para modificarlos.'],
 [/^regenerar$/i,'Genera de nuevo el código QR de la posición.'],
 [/^añadir o actualizar posición$/i,'Guarda una posición nueva o los cambios de la posición abierta.'],
 [/^abrir caja$/i,'Inicia una sesión nueva con el importe inicial indicado.'],
 [/^registrar movimiento$/i,'Añade el movimiento con tipo, medio, importe y concepto a la sesión abierta.'],
 [/^anular movimiento$/i,'Anula el movimiento seleccionado de la sesión abierta.'],
 [/^cerrar caja$/i,'Cierra la sesión con el importe contado y las observaciones indicadas.'],
 [/^volver (al mapa|a recursos|a cajas)$/i,'Regresa a la vista indicada sin modificar los datos actuales.'],
 [/^vista normal$/i,'Abre la vista previa del catálogo en una pestaña nueva.'],
 [/^vista móvil$/i,'Abre la vista previa del catálogo con tamaño de móvil en una pestaña nueva.'],
 [/^vista$/i,'Cambia la vista de la agenda o del registro según las opciones disponibles.'],
 [/^capacidades$/i,'Abre la configuración de capacidades del recurso.'],
 [/^acceder →$/i,'Abre el módulo seleccionado.'],
 [/tareas.*min/i,'Abre la agenda de ese empleado en la fecha indicada y muestra su carga de tareas.'],
 [/^mostrar todos los estados$/i,'Quita el filtro de estado y muestra todos los registros.'],
 [/^(sin identificar|todos|con agenda configurada|sin agenda configurada):?$/i,'Aplica el filtro indicado a la consulta.'],
 [/^confirmar relación$/i,'Confirma la relación entre las empresas seleccionadas.'],
 [/^revocar relación$/i,'Revoca la relación entre las empresas seleccionadas.'],
 [/^consultar$/i,'Actualiza la consulta y muestra los registros disponibles.'],
 [/^ver$/i,'Abre el registro seleccionado para consultar sus datos.'],
 [/^insertar$/i,'Abre el formulario para registrar un elemento nuevo.'],
 [/^modificar$/i,'Permite editar el registro seleccionado desde Registro.'],
 [/^eliminar línea$/i,'Quita esta línea del documento antes de guardarlo.'],
 [/^eliminar$/i,'Permite elegir el alcance y confirmar la eliminación autorizada.'],
 [/^guardar|^actualizar$/i,'Guarda los datos introducidos tras validar los campos obligatorios.'],
 [/^cancelar$/i,'Descarta la edición y regresa a la vista anterior.'],
 [/^cancelar \/ volver$/i,'Cancelar descarta la edición; Volver cierra la consulta y regresa a la lista.'],
 [/^volver$/i,'Regresa a la pantalla anterior.'],
 [/^volver al resumen$/i,'Regresa al resumen del módulo.'],
 [/^actualizar resumen$/i,'Vuelve a cargar los indicadores y la actividad del módulo.'],
 [/^configurar$/i,'Abre las opciones de configuración de esta vista.'],
  [/^entrada$/i,'Abre el formulario para registrar una entrada de stock del artículo seleccionado con su causa.'],
  [/^salida$/i,'Abre el formulario para registrar una salida de stock del artículo seleccionado con su causa.'],
  [/^recuento$/i,'Abre el formulario para indicar el stock contado; la diferencia se registra como recuento.'],
  [/^(productos|componentes|movimientos|empleados|maquinaria)$/i,'Muestra y consulta la tabla indicada; el botón de la tabla visible aparece marcado. Consultar actualiza esa misma tabla.'],
 [/^árbol$/i,'Muestra los registros organizados en una jerarquía.'],
 [/^mapa$/i,'Muestra los registros situados en el mapa.'],
 [/^agenda$/i,'Abre el calendario de reservas o tareas del registro seleccionado.'],
 [/^simular entrada$/i,'Comprueba los datos de entrada sin guardar un registro definitivo.'],
 [/^abrir$/i,'Abre el elemento seleccionado para consultar su contenido.'],
 [/^↑$/,'Sube este elemento una posición.'],
 [/^↓$/,'Baja este elemento una posición.'],
 [/^baja$/i,'Da de baja el registro seleccionado sin borrarlo definitivamente.'],
 [/^reactivar$/i,'Reactiva un registro que estaba de baja.'],
 [/^histórico$/i,'Consulta los movimientos anteriores del registro seleccionado.'],
 [/^deshacer$/i,'Solicita confirmación y revierte el último movimiento del registro seleccionado.'],
 [/^adjuntos$/i,'Abre los archivos asociados al registro seleccionado.'],
 [/^imprimir$/i,'Abre el PDF del documento en el visor del navegador; no inicia la impresión automática.'],
 [/^malla$/i,'Abre la distribución de posiciones para consultar o seleccionar un registro.'],
 [/^convertir/i,'Crea el siguiente documento comercial a partir del seleccionado, según la configuración.'],
 [/^recibir$/i,'Abre el registro de la recepción del pedido de compra.'],
 [/^revisar cambios/i,'Compara los cambios propuestos por el proveedor antes de aceptarlos.'],
 [/^registrar factura/i,'Registra la factura recibida a partir de los albaranes seleccionados.'],
 [/^registrar recepción/i,'Confirma las cantidades recibidas del proveedor.'],
 [/^aceptar cambios/i,'Acepta los cambios del proveedor después de revisarlos.'],
 [/^preparar devolución/i,'Abre el formulario para solicitar una devolución.'],
 [/^quitar filtro/i,'Retira el filtro aplicado y recupera la consulta habitual.'],
 [/^cerrar$/i,'Cierra esta vista y vuelve al punto de origen cuando corresponde.'],
 [/^exportar$/i,'Descarga una hoja de cálculo con las columnas visibles, sus títulos y los registros filtrados.'],
 [/^importar$/i,'Inicia la carga de datos cuando esta opción está disponible.'],
];
const explicarAccion=nombre=>descripcionesAccion.find(([patron])=>patron.test(nombre))?.[1]||`Ejecuta «${nombre}» sobre la selección o los datos visibles, según la pantalla y sus permisos.`;
function nombreAccion(boton){
 const clic=atributo(boton,'(click)');
 if(/eliminarLinea\(/i.test(clic))return 'Eliminar línea';
 if(/guardarPosicion\(/i.test(clic))return 'Añadir o actualizar posición';
 const contenido=limpio(texto(boton));
 if(contenido&&!/^[·•\-–—]+$/.test(contenido))return contenido;
 const accesible=atributo(boton,'aria-label')||atributo(boton,'title');
 if(accesible)return accesible;
 if(/guardar\(/.test(clic))return 'Guardar / Actualizar';
 if(/vista\s*=\s*['"]tabla/.test(clic))return 'Cancelar / Volver';
 const clase=clases(boton).find(c=>c.startsWith('accion-'))?.slice(7);
 return clase?clase[0].toUpperCase()+clase.slice(1).replaceAll('-',' '):'';
}
function acciones(dom,contexto){
 const resultado=new Map();
 for(const boton of nodos(dom,n=>n.tagName==='button'||n.tagName==='a'&&atributo(n,'routerlink'))){
  if(!visible(boton,contexto))continue;
  const nombre=nombreAccion(boton);
  if(!nombre||nombre.length>65||nombre==='×'||nombre==='+'||nombre==='−')continue;
  resultado.set(nombre,explicarAccion(nombre));
 }
 if(nodos(dom,n=>n.tagName==='accionesdocumento'&&visible(n,contexto)).length)resultado.set('Imprimir',explicarAccion('Imprimir'));
 return [...resultado].map(([nombre,descripcion])=>({nombre,descripcion}));
}
const tablaInteracciones=[
 ['Seleccionar una fila','Pulse una fila para habilitar las acciones que admiten un registro seleccionado.'],
 ['Filtrar por columna','Escriba en Buscar bajo una cabecera; la tabla muestra los registros coincidentes.'],
 ['Configurar columnas','Use el engranaje para mostrar, ocultar o cambiar el orden de las columnas.'],
 ['Ajustar ancho','Arrastre el borde de una cabecera para cambiar el ancho de la columna.'],
 ['Cambiar de página','Use Primera, Anterior, Siguiente y Última, o ajuste Registros por página.'],
];
const paginas=[];
for(const ruta of rutas){
 if(excluir.has(ruta.ruta))continue;
 const tpl=plantilla(ruta.componente);if(!tpl)continue;
 const mod=ruta.ruta.split('/')[0];
 const gestionRuta=ruta.info.gestion||/(?:^|\/)gestion[A-ZÁÉÍÓÚ]/.test(ruta.ruta);
 const tieneTabla=/<tabla\b|<table\b/i.test(tpl.contenido);
 const contextoBase={esCompra:mod==='compras',modoGestion:gestionRuta,registroEmpleado:ruta.info.registroEmpleado,
  documentoImprimible:!ruta.info.registroEmpleado&&mod!=='compras',tipo:ruta.info.tipo,
  ...(gestionRuta?{modo:'ver'}:{})};
 const tieneMalla=!ruta.info.registroEmpleado&&/<mallaregistros\b|<selectormalla\b/i.test(tpl.contenido);
 const tieneArbol=/<arbolregistros\b/i.test(tpl.contenido);
 const tieneMapa=/<maparegistros\b|<selectormapa\b/i.test(tpl.contenido);
 const tieneAgenda=/<agendaregistros\b/i.test(tpl.contenido);
 const tieneFormulario=/<input\b|<select\b|<textarea\b|<datosempresa\b|<configuracionagenda\b|<datospersonarelacion\b/i.test(tpl.contenido);
 const tieneAdjuntos=/<documentacionadjunta\b/i.test(tpl.contenido);
 const tieneHistorico=gestionRuta&&/['"]historico['"]/i.test(tpl.contenido);
 const tieneMovimiento=gestionRuta&&/vistaActiva\s*===?\s*'movimiento'|vista\s*===?\s*'movimiento'/i.test(tpl.contenido);
 const especiales=ruta.componente==='CatalogoGestion'?['configuracion','qr','preview']
  :ruta.componente==='BandejaComunicaciones'?['nueva','mensajeEntrada','detalle']
  :gestionRuta&&ruta.componente==='Cajas'?['sesion']
  :gestionRuta&&ruta.componente==='Recursos'?['capacidades']:[];
 const sustituyeFormulario=['CatalogoGestion','BandejaComunicaciones'].includes(ruta.componente);
 const vistas=[...(tieneTabla?['tabla']:[]),...(tieneFormulario&&!sustituyeFormulario?['formulario']:[]),...especiales,
  ...(tieneMovimiento?['movimiento']:[]),...(tieneMalla?['malla']:[]),...(tieneArbol?['arbol']:[]),...(tieneMapa?['mapa']:[]),...(tieneAgenda?['agenda']:[]),
  ...(tieneAdjuntos?['adjuntos']:[]),...(tieneHistorico?['historico']:[])];
 if(!vistas.length)vistas.push('general');
 for(const marcada of nodos(tpl.dom,n=>!!atributo(n,'data-ayuda-vista')).map(n=>atributo(n,'data-ayuda-vista'))){
  if(!gestionRuta&&['movimiento','sesion','capacidades'].includes(marcada))continue;
  if(!vistas.includes(marcada))throw new Error(`La vista ${ruta.ruta}#${marcada} tiene Ayuda, pero no apartado en el manual.`);
 }
 for(const vista of vistas){
  const contexto={...contextoBase,vista:vista==='formulario'?'registro':vista,vistaActiva:vista==='formulario'?'registro':vista,
   panel:vista==='malla'?'calendario':vista==='formulario'?'configuracion':vista};
  const grupos=['formulario','movimiento','configuracion','qr','nueva','mensajeEntrada','detalle','sesion','capacidades'].includes(vista)?campos(tpl.dom,contexto):[];
  if(vista==='formulario')for(const componente of ['datosEmpresa','configuracionAgenda']){
   const instancia=nodos(tpl.dom,n=>n.tagName===componente.toLowerCase()&&visible(n,contexto))[0];
   if(!instancia)continue;
   const compartida=plantillaCompartida(componente);
   const contextoCompartido={...contexto,tipoRecurso:atributo(instancia,'tiporecurso')};
   if(compartida)for(const grupo of campos(compartida,contextoCompartido))grupos.push({...grupo,grupo:componente==='configuracionAgenda'&&grupo.grupo==='Campos generales'?'Configuración de agenda':grupo.grupo});
  }
  const botones=acciones(tpl.dom,contexto).map(accion=>ruta.ruta==='empleados/pedidos'&&accion.nombre==='Insertar'
   ?{...accion,descripcion:'Abre el catálogo para registrar un pedido nuevo de esta empresa.'}:accion);
  const nombreVista={tabla:'Tabla',formulario:'Formulario',movimiento:'Baja o reactivación',configuracion:'Configuración',qr:'Códigos QR',preview:'Vista previa',nueva:'Nuevo mensaje',mensajeEntrada:'Mensaje recibido',detalle:'Detalle y respuesta',sesion:'Sesión de caja',capacidades:'Capacidades del recurso',malla:'Malla',arbol:'Árbol',mapa:'Mapa',agenda:'Agenda',adjuntos:'Adjuntos',historico:'Histórico'};
  const titulo=`${ruta.titulo} · ${nombreVista[vista]||'Vista general'}`;
  let markdown=`# ${titulo}\n\n**Ruta:** ${ruta.ruta}. Las acciones disponibles pueden variar según el perfil, la configuración y la selección actual.\n`;
  if(vista==='tabla'){
   const tablas=nodos(tpl.dom,n=>n.tagName==='tabla'&&visible(n,contexto));
   markdown+='\n## Interacciones con la tabla\n\n'+(tablas.length
    ?tablaInteracciones.map(([nombre,descripcion])=>`- **${nombre}:** ${descripcion}`).join('\n')
    :'- **Consultar filas y columnas:** revise los datos mostrados; los demás controles se indican en las acciones de esta ventana.')+'\n';
   if(tablas.some(n=>atributo(n,'[permitirimportar]')==='true'||n.attrs?.some(a=>a.name==='permitirimportar')))markdown+='- **Importar:** use Importar para cargar registros desde el formato admitido por la pantalla.\n';
   if(tablas.some(n=>atributo(n,'[permitirexportar]')!=='false'))markdown+='- **Exportar:** descarga una hoja de cálculo (CSV) con las columnas visibles, sus títulos y los registros filtrados.\n';
  }
  if(['formulario','movimiento','configuracion','qr','nueva','mensajeEntrada','detalle','sesion','capacidades'].includes(vista)){
   for(const grupo of grupos)markdown+=`\n## ${grupo.grupo}\n\n`+grupo.items.map(x=>`- **${x.nombre}:** ${x.descripcion}`).join('\n')+'\n';
   if(vista==='formulario'&&/<datosidentificacion\b/i.test(tpl.contenido)){
    const identificacion=nodos(tpl.dom,n=>n.tagName==='datosidentificacion'&&visible(n,contexto))[0];
    const etiquetas=[...new Set(['Id Empresa',...[...(atributo(identificacion||{},'[campos]')||'').matchAll(/etiqueta\s*:\s*'([^']+)'/g)].map(m=>m[1])])]
     .filter(nombre=>nombre!=='Id Histórico'||gestionRuta);
    markdown+='\n## Datos Identificación\n\n'+(etiquetas.length?etiquetas.map(nombre=>`- **${nombre}:** identificador informativo; no se edita aquí.`).join('\n'):'- **Id Empresa e identificador del registro:** identifican el maestro; son informativos.')+'\n';
   }
   if(vista==='formulario'&&/<datosmovimiento\b/i.test(tpl.contenido))markdown+='\n## Datos Movimiento\n\n'+[
    ...(gestionRuta?['Tipo','Causa']:[]),'Usuario','Fecha','Activo'
   ].map(nombre=>`- **${nombre}:** dato informativo del último movimiento; no se edita aquí.`).join('\n')+'\n';
   if(vista==='formulario'&&/<datospersonarelacion\b/i.test(tpl.contenido)&&!grupos.some(g=>g.grupo==='Datos Persona'))markdown+='\n## Datos Persona\n\n- **Persona:** busque y seleccione la persona por su nombre completo.\n- **Dirección completa:** se muestra al seleccionar la persona y es informativa.\n- **Teléfono:** se muestra al seleccionar la persona y es informativo.\n- **Correo:** se muestra al seleccionar la persona y es informativo.\n';
   if(vista==='formulario'&&/<preciostamanosproducto\b/i.test(tpl.contenido))markdown+='\n## Precios por tamaño\n\n- **Precio de cada tamaño:** indique el precio final con IVA del tamaño ofrecido. Deje vacío un tamaño que no esté disponible; en modo Ver es informativo.\n';
   if(vista==='formulario'&&/<selectormalla\b/i.test(tpl.contenido))markdown+='\n## Selección en malla\n\n- **Seleccionar en Malla:** abre la malla para escoger fila y columna.\n- **Aceptar:** aplica la posición seleccionada al formulario.\n- **Cancelar o cerrar:** sale del selector sin cambiar la posición.\n';
   if(vista==='formulario'&&/<configuracionagenda\b/i.test(tpl.contenido))markdown+='\n## Horario semanal\n\n- **Días activos:** marque los días en los que existe disponibilidad.\n- **Inicio y fin de cada franja:** indique las horas del tramo de trabajo de cada día activo.\n- **+ Franja:** añade otro tramo al día; × elimina una franja adicional.\n- **Guardar configuración:** aplica el horario y los ajustes; en la configuración global afecta a todos los empleados indicados.\n- **Cancelar:** vuelve al calendario sin guardar.\n';
   if(vista==='formulario'&&/<tablaedicion\b/i.test(tpl.contenido))markdown+='\n## Líneas del documento\n\n- **Insertar línea:** añade un producto o servicio al documento.\n- **Tabla de líneas:** consulte y edite las columnas disponibles de cada línea antes de guardar el documento.\n';
  }
  if(vista==='agenda')markdown+='\n## Interacciones con la agenda\n\n- **Cambiar periodo:** use las flechas o Hoy; en la vista de varios empleados también puede elegir una fecha.\n- **Vista e intervalo:** elija un día o una semana y ajuste el intervalo horario cuando se ofrezcan estos controles.\n- **Buscar empleados:** filtre por nombre y recorra las páginas de empleados en la agenda conjunta.\n- **Consultar una reserva:** pulse su bloque o seleccione el tramo horario. La leyenda distingue disponibilidad, ocupación, preparación y horario no disponible.\n- **Tareas:** consulte su estado; cuando los permisos lo permitan, use Iniciar/Recoger, Finalizar/Entregar, Volver a Pendiente y Marcar/Desmarcar pago.\n- **Configuración y reservas:** Calendario, Nueva reserva y Configurar aparecen solo en agendas que permiten su gestión.\n';
  if(vista==='arbol')markdown+='\n## Interacciones con el árbol\n\n- **Seleccionar nodo:** pulse un elemento o use Intro sobre él para consultar su detalle.\n- **Abrir ramas:** use +/− en cada nodo, o Expandir y Contraer para toda la jerarquía.\n';
  if(vista==='malla'&&/<mallaregistros\b/i.test(tpl.contenido))markdown+='\n## Interacciones con la malla\n\n- **Consultar una posición:** pase el puntero para ver la vista previa y pulse una celda ocupada para abrir su registro. Si hay varios registros, elija uno en la ventana de selección.\n- **Colores:** seleccione un color y pulse una celda libre para modificarla cuando la pantalla permita editar la malla.\n';
  if(vista==='malla'&&/<selectormalla\b/i.test(tpl.contenido))markdown+='\n## Selección de posición\n\n- **Elegir celda:** pulse la posición deseada; la ventana muestra su fila y columna.\n- **Aceptar:** aplica la posición al formulario.\n- **Cancelar o cerrar:** vuelve al formulario sin cambiar la posición.\n';
  if(vista==='mapa'&&/<selectormapa\b/i.test(tpl.contenido))markdown+='\n## Selección en el mapa\n\n- **Elegir posición:** pulse el mapa o arrastre el marcador.\n- **Aceptar:** aplica las coordenadas al formulario.\n- **Cancelar o cerrar:** vuelve sin cambiar la posición.\n';
  if(vista==='mapa'&&/<maparegistros\b/i.test(tpl.contenido))markdown+='\n## Interacciones con el mapa\n\n- **Explorar:** desplace y amplíe el mapa para localizar los registros.\n- **Seleccionar marcador:** pulse una posición para ver o seleccionar el registro asociado.\n';
  if(vista==='adjuntos')markdown+='\n## Incorporar un adjunto\n\n- **Nombre del adjunto:** escriba el nombre descriptivo, hasta 150 caracteres.\n- **Tipo:** elija Original, Copia u Otro.\n- **Archivo:** seleccione un PDF, documento Word, hoja Excel o imagen de hasta 10 MB.\n- **Incorporar:** añade el archivo al registro; puede estar deshabilitado hasta que el registro se haya guardado.\n\n## Tabla de adjuntos\n\n- **Visualizar:** abre el archivo para consultarlo.\n- **Descargar:** guarda una copia del archivo.\n- **Eliminar:** retira el adjunto cuando el perfil tiene permiso.\n- **Imagen principal:** si hay imágenes y la pantalla permite esta función, marque la que se usa como principal.\n- **Columnas:** muestran nombre, tipo, archivo, tamaño, usuario y fecha; en registros con imágenes también hay miniatura y marca principal.\n';
  if(vista==='historico')markdown+='\n## Consulta del histórico\n\n- **Movimientos:** revise las versiones o cambios anteriores y sus datos de movimiento.\n- **Filtros y columnas:** use Buscar y la configuración de columnas si la tabla los presenta.\n- **Paginación:** recorra las páginas cuando haya más movimientos de los que caben en la página actual.\n- **Volver:** regresa al registro o gestión desde el que se abrió el histórico.\n';
  if(vista==='qr')markdown+='\n## Posiciones registradas\n\n- **Abrir:** carga la posición elegida para consultar o cambiar sus datos.\n- **Descargar QR:** descarga su código para colocarlo en esa posición.\n- **Editar:** pasa la posición seleccionada al formulario.\n- **Regenerar:** crea otra vez el código de la posición.\n';
  if(vista==='preview')markdown+='\n## Enlace del catálogo\n\n- **Catálogo general:** muestra el enlace que pueden abrir los clientes. Los pedidos a domicilio dependen de la configuración de publicación.\n- **Vista normal y Vista móvil:** abren el mismo catálogo en dos tamaños de ventana para comprobar su presentación.\n';
  if(vista==='mensajeEntrada')markdown+='\n## Revisión de la entrada\n\n- **Persona:** confirme la coincidencia o cree una persona antes de vincular el mensaje.\n- **Intención y destino:** clasifique la entrada y elija una conversación nueva o existente.\n';
  if(vista==='sesion')markdown+='\n## Operaciones de la sesión\n\n- **Abrir caja:** indique el importe inicial y, si procede, observaciones de apertura.\n- **Registrar movimiento:** elija tipo, medio, importe y concepto; puede relacionar una persona y un documento de venta.\n- **Movimientos de la sesión:** seleccione una fila para consultar o anular un movimiento cuando la sesión esté abierta.\n- **Cerrar caja:** indique el importe contado y las observaciones de cierre.\n- **Histórico de sesiones:** seleccione una sesión anterior para ver sus movimientos.\n';
  if(vista==='capacidades')markdown+='\n## Selección de capacidades\n\n- **Recurso operativo:** marque o desmarque si el recurso puede recibir tareas.\n- **Tipos de producto y servicio:** marque cada capacidad que corresponda al empleado o máquina.\n- **Guardar:** aplica la selección; Cancelar vuelve a la tabla sin guardarla.\n';
  if(/<bienvenidamodulo\b/i.test(tpl.contenido))markdown+='\n## Navegación y resumen\n\n- **Menú lateral:** despliegue las opciones del módulo y elija la ventana con la que desea trabajar.\n- **Paneles del módulo:** pulse una fila del resumen para abrir la consulta relacionada.\n- **Actualizar resumen:** vuelve a consultar los indicadores y la actividad del módulo.\n- **Empresa:** si administra varias empresas, selecciónela en la cabecera para consultar su resumen.\n- **Documentación > Manual de uso:** abre el índice completo de ayuda de todos los módulos.\n';
  if(/<chatinterno\b/i.test(tpl.contenido))markdown+='\n## Lista de mensajes y conversaciones\n\n- **Abrir conversación:** pulse una fila para consultar el hilo, el emisor, los destinatarios, la fecha y los mensajes. Los elementos pendientes se distinguen como nuevos.\n- **No leído:** vuelve a marcar una conversación ya leída como pendiente.\n- **Bajas:** consulte las conversaciones dadas de baja; según permisos, puede Reactivar, Eliminar o purgar hasta una fecha.\n\n## Nuevo mensaje y respuesta\n\n- **Destinatario:** elija la persona o grupo al que se envía el mensaje.\n- **Tipo:** seleccione Normal, Aviso o Alerta.\n- **Asunto:** escriba el tema de la conversación, hasta 200 caracteres.\n- **Mensaje:** escriba el contenido, hasta 4000 caracteres.\n- **Enviar:** crea el mensaje con los datos anteriores.\n- **Responder:** escriba la respuesta en el hilo activo y pulse Responder cuando esté permitido.\n- **Eliminar definitivamente hasta:** indique la fecha límite de la purga, cuando esta acción esté disponible.\n\n## Acciones sobre el hilo\n\n- **Modificar:** cambia un mensaje propio cuando el perfil tiene permiso.\n- **Dar de baja:** desactiva la conversación activa sin borrarla definitivamente.\n- **Volver:** regresa a la lista.\n';
  markdown+='\n## Acciones de la ventana\n\n'+(botones.length?botones.map(x=>`- **${x.nombre}:** ${x.descripcion}`).join('\n'):/<bienvenidamodulo\b|<chatinterno\b/i.test(tpl.contenido)?'- Use los enlaces y controles descritos en los apartados anteriores.':'- Esta vista presenta información de consulta.')+'\n';
  paginas.push({id:`${ruta.ruta}#${vista}`,ruta:ruta.ruta,modulo:mod,titulo,contenido:markdown});
 }
}
const ids=new Set(paginas.map(p=>p.id));
if(ids.size!==paginas.length)throw new Error('El manual contiene apartados duplicados.');
for(const pagina of paginas){
 if(pagina.contenido.includes('Ejecuta «'))throw new Error(`La acción de ${pagina.id} aún tiene una explicación genérica.`);
 if(/^## (?:de\s+|.+·\s*$)/im.test(pagina.contenido))throw new Error(`El apartado ${pagina.id} contiene un encabezado incompleto.`);
 if(pagina.id.endsWith('#formulario')&&!pagina.contenido.split('## Acciones de la ventana')[0].includes('\n- **'))
  throw new Error(`El formulario ${pagina.id} no describe ningún campo.`);
}
fs.mkdirSync(path.dirname(destino),{recursive:true});
const generado=`// Generado por scripts/generar-manual-uso.mjs a partir de rutas y vistas Angular.\nexport interface PaginaManual {id:string;ruta:string;modulo:string;titulo:string;contenido:string}\nexport const PAGINAS_MANUAL:PaginaManual[]=${JSON.stringify(paginas,null,2)};\n`;
if(process.argv.includes('--verificar')){
 if(!fs.existsSync(destino)||fs.readFileSync(destino,'utf8')!==generado)throw new Error('El manual generado no coincide con las ventanas actuales. Ejecute npm run manual:generar.');
}else fs.writeFileSync(destino,generado);
console.log(`${paginas.length} apartados de manual ${process.argv.includes('--verificar')?'verificados':'generados'} para ${new Set(paginas.map(p=>p.ruta)).size} rutas.`);
