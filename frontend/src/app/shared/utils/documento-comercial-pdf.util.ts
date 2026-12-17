import {DocumentoImprimible} from '../../interfaces/documento-imprimible.interface';
import {DocumentoVenta} from '../../interfaces/documento-venta.interface';
import {Empresa} from '../../interfaces/empresa.interface';
import {Persona} from '../../interfaces/persona.interface';
import {Domicilio} from '../../interfaces/domicilio.interface';
const dinero=(n:number)=>new Intl.NumberFormat('es-ES',{style:'currency',currency:'EUR'}).format(n??0);
const numero=(n:number)=>new Intl.NumberFormat('es-ES',{maximumFractionDigits:4}).format(n??0);
export function documentoComercialPdf(d:DocumentoVenta,compra:boolean,empresa:Empresa,persona:Persona|undefined,domicilios:Domicilio[]):DocumentoImprimible {
 const nombre={PRE:'Presupuesto',PED:'Pedido',ALB:'Albarán',FAC:d.dovTipFac==='SIMPLIFICADA'&&!compra?'Factura simplificada':'Factura'}[d.dovTip];
 const domicilio=(id:number|undefined|null)=>domicilios.find(r=>r.empId===d.empId&&r.domId===id&&r.domAct)?.domDir||'';
 const partes=[{titulo:compra?'Empresa compradora':'Empresa emisora',lineas:[empresa.empRazSoc||empresa.empNom,empresa.empRazSoc&&empresa.empNom!==empresa.empRazSoc?empresa.empNom:'',empresa.empNif?'NIF/CIF: '+empresa.empNif:'',domicilio(empresa.domId),empresa.empTel||'',empresa.empEma||'']},
 {titulo:compra?'Proveedor':'Cliente',lineas:[d.personaNomCom||persona?.perNomCom||'',persona?.perDoc?persona.perTipDoc+': '+persona.perDoc:'',domicilio(persona?.domId),persona?.perTel||'',persona?.perEma||'']}];
 const fecha=d.dovFec?.slice(0,10).split('-').reverse().join('/')||'';
 return {titulo:compra?'Registro de '+nombre.toLocaleLowerCase('es-ES')+' de compra':nombre,numero:d.dovNum,metadatos:['Fecha: '+fecha,'Estado: '+d.dovEst,...(!d.dovAct?['DE BAJA']:[]),...(compra&&d.numeroProveedor?['Número proveedor: '+d.numeroProveedor]:[])],partes,
 columnas:['Concepto','Cantidad','Precio','Dto. %','IVA %','Importe'],filas:d.detalles.map(l=>[[l.dvdNom,l.dvdObs].filter(Boolean).join('\n'),numero(l.dvdCan),dinero(l.dvdPre),numero(l.dvdDes),numero(l.dvdIva),dinero(l.dvdImp)]),
 totales:[['Subtotal',dinero(d.dovImpSub)],['Descuentos',dinero(d.dovImpDes)],['Base imponible',dinero(d.dovImpSub-d.dovImpDes)],['IVA',dinero(d.dovImpIva)],['TOTAL',dinero(d.dovImpTot)]],observaciones:d.dovObs||'',pie:compra?'Copia del registro de compra.':d.dovEst==='BORRADOR'?'Borrador':nombre};
}
