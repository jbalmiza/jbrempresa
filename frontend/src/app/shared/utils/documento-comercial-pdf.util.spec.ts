import {documentoComercialPdf} from './documento-comercial-pdf.util';
import {DocumentoVenta} from '../../interfaces/documento-venta.interface';
import {Empresa} from '../../interfaces/empresa.interface';
import {Persona} from '../../interfaces/persona.interface';
import {Domicilio} from '../../interfaces/domicilio.interface';
import {DocumentosVenta} from '../../pages/mVentas/documentosVenta/documentosVenta';
const base={empId:1,dovId:4,dovNum:'DOC-4',dovTip:'FAC',dovAct:true,dovEst:'EMITIDO',dovFec:'2026-09-27',dovImpSub:100,dovImpDes:10,dovImpIva:18.9,dovImpTot:108.9,numeroProveedor:'PROV-9',detalles:[{dvdNom:'Artículo',dvdCan:2,dvdPre:50,dvdDes:10,dvdIva:21,dvdImp:108.9}]} as DocumentoVenta;
const empresa={empId:1,empNom:'Empresa',empNif:'NIF1',domId:2} as Empresa;
describe('Documento comercial imprimible',()=>{
 it.each(['PRE','PED','ALB','FAC'] as const)('genera %s en ambos módulos con totales persistidos',tipo=>{
 for(const compra of [false,true]){const r=documentoComercialPdf({...base,dovTip:tipo},compra,empresa,undefined,[]);expect(r.filas).toHaveLength(1);expect(r.totales.at(-1)?.[1]).toContain('108,90');expect(r.partes[1].titulo).toBe(compra?'Proveedor':'Cliente');expect(r.metadatos.join(' ')).toContain('27/09/2026');expect(r.numero).toBe('DOC-4');if(compra){expect(r.titulo).toContain('Registro');expect(r.metadatos.join(' ')).toContain('PROV-9');}}
 });
 it('no confunde domicilios con el mismo identificador de otra empresa',()=>{
 const r=documentoComercialPdf(base,false,empresa,{perNomCom:'Cliente',domId:3} as Persona,[{empId:9,domId:2,domAct:true,domDir:'Otra empresa'},{empId:1,domId:2,domAct:true,domDir:'Dirección propia'}] as Domicilio[]);
 expect(r.partes[0].lineas).toContain('Dirección propia');expect(r.partes[0].lineas).not.toContain('Otra empresa');
 });
 it('solo ofrece documento guardado seleccionado o abierto en consulta, nunca edición ni histórico',()=>{
 const c=Object.create(DocumentosVenta.prototype) as DocumentosVenta;Object.assign(c,{registroEmpleado:false,operacionCompra:'',vista:'tabla',seleccionado:base});expect(c.documentoImprimible).toBe(base);
 Object.assign(c,{vista:'registro',modo:'modificar',documento:base});expect(c.documentoImprimible).toBeNull();c.modo='ver';expect(c.documentoImprimible).toBe(base);c.vista='historico';expect(c.documentoImprimible).toBeNull();
 });
});
