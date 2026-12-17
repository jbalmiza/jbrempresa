import {TestBed} from '@angular/core/testing';
import {convertToParamMap} from '@angular/router';
import {of} from 'rxjs';
import {vi} from 'vitest';
import {DocumentosVenta} from './documentosVenta';
import {DocumentoRegistroPdfService} from '../../../services/documento-registro-pdf.service';
import {DocumentoVenta} from '../../../interfaces/documento-venta.interface';
import {resumenDocumentos} from '../../../shared/utils/bienvenida-modulo.util';
describe('Navegación desde resúmenes de Ventas y Compras',()=>{
 beforeEach(()=>TestBed.configureTestingModule({providers:[{provide:DocumentoRegistroPdfService,useValue:{}}]}));
 const doc=(id:number,empresa=1,estado='PENDIENTE',fecha='2026-09-01',tipo:DocumentoVenta['dovTip']='PED')=>({dovId:id,empId:empresa,dovTip:tipo,dovEst:estado,dovFec:fecha,dovAct:true,dovNum:'DOC-'+id,perId:1,dovPag:false,dovIdOri:null,dovIdRai:null,dovUbi:'',dovFilMal:null,dovColMal:null,dovImpSub:0,dovImpDes:0,dovImpIva:0,dovImpTot:0,dovObs:'',dovUsuMov:'test',dovFecMov:fecha,detalles:[]} as DocumentoVenta);
 function crear(modulo:string,tipo:string,params:Record<string,string>,ds:DocumentoVenta[]){
 const router={navigate:vi.fn()},dialogos={avisar:vi.fn()};const api={configuracion:()=>of({mostrarAlbaranes:true}),consultar:()=>of(ds),historico:()=>of([])};
 const c=TestBed.runInInjectionContext(()=>new DocumentosVenta({snapshot:{data:{tipo,modulo,modoGestion:true},queryParamMap:convertToParamMap(params)}} as never,router as never,api as never,{obtenerPersonas:()=>of([])} as never,{obtenerProductos:()=>of([])} as never,{consultar:()=>of([])} as never,{} as never,dialogos as never));return {c,router,dialogos};
 }
 it.each(['ventas','compras'])('%s abre pendientes filtrados por antigüedad, sin malla',modulo=>{
 const ds=[doc(1,1,'PENDIENTE','2026-09-20'),doc(2,1,'RECIBIDO'),doc(3,1,'PARCIAL'),{...doc(4),dovAct:false}];
 const {c}=crear(modulo,'PED',{resumen:'1',filtro:'pendientes'},ds);expect(c.vista).toBe('tabla');expect(c.datos.map(d=>d.dovId)).toEqual([3,1]);c.quitarFiltroResumen();expect(c.datos.length).toBe(4);
 });
 it.each(['ventas','compras'])('%s abre la factura exacta en consulta y vuelve a su resumen',modulo=>{
 const {c,router}=crear(modulo,'FAC',{resumen:'1',documento:'8',empresa:'1'},[doc(8,2,'EMITIDO','2026-09-01','FAC'),doc(8,1,'EMITIDO','2026-09-01','FAC')]);expect(c.vista).toBe('registro');expect(c.modo).toBe('ver');expect(c.documento.empId).toBe(1);expect(c.documento.dovId).toBe(8);c.volver();expect(router.navigate).toHaveBeenCalledWith(['/'+modulo]);
 });
 it('no abre otro documento cuando el solicitado ha desaparecido o no está autorizado',()=>{
 const {c,dialogos}=crear('ventas','FAC',{resumen:'1',documento:'9',empresa:'1'},[doc(9,2)]);expect(c.vista).toBe('tabla');expect(c.seleccionado).toBeNull();expect(dialogos.avisar).toHaveBeenCalled();
 });
 it('inicia los pedidos de venta emitidos y conserva el borrador documental de facturas y compras',()=>{
 const pedido=crear('ventas','PED',{},[]).c;
 const factura=crear('ventas','FAC',{},[]).c;
 const compra=crear('compras','PED',{},[]).c;
 pedido.insertar();factura.insertar();compra.insertar();
 expect(pedido.documento.dovEst).toBe('EMITIDO');
 expect(factura.documento.dovEst).toBe('BORRADOR');
 expect(compra.documento.dovEst).toBe('BORRADOR');
 });
 it.each(['ventas','compras'] as const)('%s enlaza indicador filtrado y filas con identificador y empresa',modulo=>{
 const r=resumenDocumentos(modulo,[],[doc(7)],[],[doc(8,1,'EMITIDO','2026-09-01','FAC')]);expect(r.indicadores[1].parametros).toEqual({resumen:1,filtro:'pendientes'});expect(r.paneles[0].filas[0].parametros).toEqual({resumen:1,documento:7,empresa:1});expect(r.paneles[1].filas[0].parametros).toEqual({resumen:1,documento:8,empresa:1});
 });
});
