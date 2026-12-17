import {pedidoPorTramitar} from './documentos-resumen.util';
import {EmpresaRelacion} from '../../interfaces/empresa-relacion.interface';
import {BienvenidaResumen,FilaResumen,PanelResumen} from '../../interfaces/bienvenida-modulo.interface';
import {IndicadorModulo} from '../../components/resumenModulo/resumenModulo';
import {Producto} from '../../interfaces/producto.interface';
import {Servicio} from '../../interfaces/servicio.interface';
import {Persona} from '../../interfaces/persona.interface';
import {Domicilio} from '../../interfaces/domicilio.interface';
import {Usuario} from '../../interfaces/usuario.interface';
import {AreaOrganizativa} from '../../interfaces/area-organizativa.interface';
import {EmpresaConsulta} from '../../interfaces/empresa.interface';
import {Comunicacion,Mensaje,ContactoCanal} from '../../interfaces/comunicacion.interface';
import {Caja,CajaSesion} from '../../interfaces/caja.interface';
import {DocumentoVenta} from '../../interfaces/documento-venta.interface';
import {ordenarResumen} from './orden-resumen.util';
const indicador=(titulo:string,valor:number,ruta:string,detalle='Abrir consulta'):IndicadorModulo=>({titulo,valor,ruta,detalle});
const fila=(titulo:string,detalle:string,ruta:string,fecha?:string|null):FilaResumen=>({titulo,detalle,ruta,fecha});
const panel=(titulo:string,filas:FilaResumen[],pendientes=false,vacio='No hay registros.'):PanelResumen=>({titulo,filas:ordenarResumen(filas,f=>f.fecha,pendientes).slice(0,5),vacio});
const texto=(v:string|null|undefined)=>!!v?.trim();
const vigente=(activo:boolean,mov?:string)=>activo&&mov!=='B';
const euros=(n:number)=>new Intl.NumberFormat('es-ES',{style:'currency',currency:'EUR'}).format(n||0);
export function resumenProductos(datos:Producto[]):BienvenidaResumen{
 const activos=datos.filter(r=>vigente(r.proAct,r.proTipMov)),bajos=activos.filter(r=>r.proConSto&&r.proStoAct<=r.proStoMin);const ruta='/productos/gestionProductos';
 return {indicadores:[indicador('Productos activos',activos.length,ruta),indicador('Visibles en catálogo',activos.filter(r=>r.proVisCat).length,'/productos/catalogo'),indicador('Stock bajo o agotado',bajos.length,ruta),indicador('Productos de baja',datos.filter(r=>r.proAct&&r.proTipMov==='B').length,ruta)],paneles:[panel('Stock a revisar',bajos.map(r=>fila(r.proNom,'Stock '+r.proStoAct+' · mínimo '+r.proStoMin,ruta,r.proFecMov)),true,'No hay productos en el mínimo de stock o por debajo.'),panel('Últimos movimientos',datos.filter(r=>r.proAct).map(r=>fila(r.proNom,r.proTipMov==='B'?'De baja':r.proVisCat?'Visible en catálogo':'Fuera del catálogo',ruta,r.proFecMov)))]};
}
export function resumenServicios(datos:Servicio[]):BienvenidaResumen{
 const activos=datos.filter(r=>vigente(r.serAct,r.serTipMov)),ruta='/servicios/gestionServicios';
 return {indicadores:[indicador('Servicios activos',activos.length,ruta),indicador('Visibles en catálogo',activos.filter(r=>r.serVisCat).length,'/servicios/catalogo'),indicador('Tipos utilizados',new Set(activos.map(r=>r.serTipSer).filter(Boolean)).size,'/servicios/tiposServicio'),indicador('Servicios de baja',datos.filter(r=>r.serAct&&r.serTipMov==='B').length,ruta)],paneles:[panel('Últimos movimientos',datos.filter(r=>r.serAct).map(r=>fila(r.serNom,r.serTipMov==='B'?'De baja':r.serDurMin+' min · '+euros(r.serPreFin),ruta,r.serFecMov))),panel('Fuera del catálogo',activos.filter(r=>!r.serVisCat).map(r=>fila(r.serNom,r.serTipSer,ruta,r.serFecMov)),false,'Todos los servicios activos están visibles en catálogo.')]};
}
export function resumenPersonas(datos:Persona[]):BienvenidaResumen{
 const activos=datos.filter(r=>vigente(r.perAct,r.perTipMov)),ruta='/personas/gestionPersonas';
 return {indicadores:[indicador('Personas activas',activos.length,ruta),indicador('Personas físicas',activos.filter(r=>r.perTipPer==='FISICA').length,ruta),indicador('Personas jurídicas',activos.filter(r=>r.perTipPer==='JURIDICA').length,ruta),indicador('Personas de baja',datos.filter(r=>r.perAct&&r.perTipMov==='B').length,ruta)],paneles:[panel('Datos por completar',activos.filter(r=>!texto(r.perTel)&&!texto(r.perEma)).map(r=>fila(r.perNomCom,'Sin teléfono ni correo',ruta,r.perFecMov)),true,'Todas las personas activas tienen teléfono o correo.'),panel('Últimos movimientos',datos.filter(r=>r.perAct).map(r=>fila(r.perNomCom,r.perTipMov==='B'?'De baja':r.perTipPer==='FISICA'?'Persona física':'Persona jurídica',ruta,r.perFecMov)))]};
}
export function resumenTerritorio(datos:Domicilio[]):BienvenidaResumen{
 const activos=datos.filter(r=>vigente(r.domAct,r.domTipMov)),ruta='/territorio/gestionDomicilios';
 const localizado=(r:Domicilio)=>r.domCoX!=null&&r.domCoY!=null&&!(r.domCoX===0&&r.domCoY===0);
 return {indicadores:[indicador('Domicilios activos',activos.length,ruta),indicador('Con coordenadas',activos.filter(localizado).length,ruta),indicador('Municipios representados',new Set(activos.map(r=>r.domPro+'|'+r.domMun).filter((_,i)=>texto(activos[i].domMun))).size,'/territorio/municipios'),indicador('Domicilios de baja',datos.filter(r=>r.domAct&&r.domTipMov==='B').length,ruta)],paneles:[panel('Ubicación por completar',activos.filter(r=>!localizado(r)).map(r=>fila(r.domDir,'Sin coordenadas',ruta,r.domFecMov)),true,'Todos los domicilios activos tienen coordenadas.'),panel('Últimos movimientos',datos.filter(r=>r.domAct).map(r=>fila(r.domDir,r.domTipMov==='B'?'De baja':[r.domMun,r.domPro].filter(Boolean).join(' · '),ruta,r.domFecMov)))]};
}
export function resumenAdministracion(usuarios:Usuario[],areas:AreaOrganizativa[],relaciones:EmpresaRelacion[]=[]):BienvenidaResumen{
 const activos=usuarios.filter(r=>vigente(r.usuAct,r.usuTipMov)),organizacion=areas.filter(r=>r.areAct);const ruta='/administracion/gestionUsuarios';
 return {indicadores:[indicador('Usuarios activos',activos.length,ruta),indicador('Usuarios inactivos',usuarios.length-activos.length,ruta),indicador('Áreas activas',organizacion.length,'/administracion/areasOrganizativas'),indicador('Áreas principales',organizacion.filter(r=>!r.areIdPad).length,'/administracion/areasOrganizativas')],paneles:[panel('Últimos cambios de usuarios',usuarios.map(r=>fila(r.usuNom||r.usuUsu,vigente(r.usuAct,r.usuTipMov)?'Activo':'Inactivo',ruta,r.usuFecMov))),panel('Organización',organizacion.map(r=>fila(r.areNom,r.areCod,'/administracion/areasOrganizativas',r.areFecMov))),panel('Relaciones de empresa',relaciones.map(r=>fila(r.empresaRelacionada,(r.tipo==='CLIENTE'?'Cliente':'Proveedor')+' · '+(r.activa?'Activa':'De baja'),'/administracion/gestionRelacionesEmpresa',r.fechaMovimiento)),false,'No hay relaciones de empresa registradas.')]};
}
export function resumenProveedores(datos:EmpresaConsulta[]):BienvenidaResumen{
 const ruta='/proveedores/consulta',sin=datos.filter(r=>!texto(r.empTel)&&!texto(r.empEma));
 return {indicadores:[indicador('Proveedores vinculados',datos.length,ruta),indicador('Con teléfono',datos.filter(r=>texto(r.empTel)).length,ruta),indicador('Con correo',datos.filter(r=>texto(r.empEma)).length,ruta),indicador('Con domicilio fiscal',datos.filter(r=>texto(r.domDirFiscal)).length,ruta)],paneles:[panel('Contacto por completar',sin.map(r=>fila(r.empNom,'Sin teléfono ni correo',ruta)),true,'Todos los proveedores tienen teléfono o correo.'),{titulo:'Consultas disponibles',vacio:'',filas:[fila('Datos de proveedores','Consultar las empresas vinculadas',ruta),fila('Pedidos a proveedores','Consultar catálogos y preparar pedidos','/proveedores/catalogo')]}]};
}
export function resumenComunicaciones(conversaciones:Comunicacion[],entrada:Mensaje[],contactos:ContactoCanal[]):BienvenidaResumen{
 const cs=conversaciones.filter(r=>r.comAct),pendientes=cs.filter(r=>['PENDIENTE_USUARIO','ERROR'].includes(r.comEst));
 return {indicadores:[indicador('Entrada por vincular',entrada.length,'/comunicaciones/bandeja'),indicador('Pendientes de revisión',pendientes.length,'/comunicaciones/pendientes'),indicador('Conversaciones',cs.length,'/comunicaciones/conversaciones'),indicador('Contactos sin identificar',contactos.length,'/comunicaciones/contactosSinIdentificar')],paneles:[panel('Pendiente de atender',[...pendientes.map(r=>fila(r.comAsu,r.comEst==='ERROR'?'Error · '+r.comCan:'Revisión · '+r.comCan,'/comunicaciones/pendientes',r.comFecMov)),...entrada.map(r=>fila(r.menAsu||'Mensaje recibido',r.menNomRem||r.menRem||'Por vincular','/comunicaciones/bandeja',r.menFecRec||r.menFecMov))],true,'No hay entradas ni conversaciones pendientes de revisión.'),panel('Últimas conversaciones',cs.filter(r=>!pendientes.includes(r)).map(r=>fila(r.comAsu,r.comCan+' · '+r.comEst,'/comunicaciones/conversaciones',r.comFecUlt||r.comFecMov)))]};
}
export function resumenCaja(cajas:Caja[],sesiones:CajaSesion[]):BienvenidaResumen{
 const abiertas=sesiones.filter(r=>r.casEst==='ABIERTA'),cerradas=sesiones.filter(r=>r.casEst==='CERRADA'),ruta='/caja/gestionCaja';
 const nombre=(s:CajaSesion)=>s.cajaNom||cajas.find(c=>c.cajId===s.cajId)?.cajNom||'Sesión de caja';
 return {indicadores:[indicador('Cajas activas',cajas.filter(r=>r.cajAct).length,ruta),indicador('Sesiones abiertas',abiertas.length,ruta),indicador('Sesiones cerradas',cerradas.length,ruta),indicador('Cierres con diferencia',cerradas.filter(r=>Math.abs(r.casImpDif||0)>0.005).length,ruta)],paneles:[panel('Sesiones abiertas',abiertas.map(r=>fila(nombre(r),'Apertura · '+euros(r.casImpIni),ruta,r.casFecApe)),true,'No hay sesiones abiertas.'),panel('Últimos cierres',cerradas.map(r=>fila(nombre(r),'Contado '+euros(r.casImpCon||0)+' · diferencia '+euros(r.casImpDif||0),ruta,r.casFecCie)))]};
}
export function resumenDocumentos(modulo:'ventas'|'compras',presupuestos:DocumentoVenta[],pedidos:DocumentoVenta[],albaranes:DocumentoVenta[],facturas:DocumentoVenta[]):BienvenidaResumen{
 const activos=(rs:DocumentoVenta[])=>rs.filter(r=>r.dovAct);const pendiente=pedidoPorTramitar;
 const ps=activos(pedidos).filter(pendiente),ruta='/'+modulo+'/gestionPedidos';
 const resultado:BienvenidaResumen={indicadores:[indicador('Presupuestos',activos(presupuestos).length,'/'+modulo+'/gestionPresupuestos'),indicador('Pedidos por tramitar',ps.length,ruta,'Según estado documental'),indicador('Albaranes',activos(albaranes).length,'/'+modulo+'/gestionAlbaranes'),indicador('Facturas',activos(facturas).length,'/'+modulo+'/gestionFacturas')],paneles:[panel('Pedidos por tramitar',ps.map(r=>({...fila(r.dovNum,(r.personaNomCom||(modulo==='ventas'?'Cliente':'Proveedor'))+' · '+r.dovEst+' · '+euros(r.dovImpTot),ruta,r.dovFec),parametros:{resumen:1,documento:r.dovId,empresa:r.empId}})),true,'No hay pedidos pendientes según su estado documental.'),panel('Últimas facturas',activos(facturas).map(r=>({...fila(r.dovNum,(r.personaNomCom||(modulo==='ventas'?'Cliente':'Proveedor'))+' · '+euros(r.dovImpTot),'/'+modulo+'/gestionFacturas',r.dovFec),parametros:{resumen:1,documento:r.dovId,empresa:r.empId}})))]};
 resultado.indicadores=resultado.indicadores.map(i=>({...i,parametros:{resumen:1,filtro:i.titulo==='Pedidos por tramitar'?'pendientes':'activos'}}));
 return resultado;
}
