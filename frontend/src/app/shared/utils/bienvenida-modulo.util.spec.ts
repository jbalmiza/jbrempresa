import {EmpresaRelacion} from '../../interfaces/empresa-relacion.interface';
import * as resumen from './bienvenida-modulo.util';
import {ordenarResumen} from './orden-resumen.util';
import {DocumentoVenta} from '../../interfaces/documento-venta.interface';
import {Producto} from '../../interfaces/producto.interface';
import {Servicio} from '../../interfaces/servicio.interface';
import {Persona} from '../../interfaces/persona.interface';
import {Domicilio} from '../../interfaces/domicilio.interface';
import {Usuario} from '../../interfaces/usuario.interface';
import {AreaOrganizativa} from '../../interfaces/area-organizativa.interface';
import {Caja,CajaSesion} from '../../interfaces/caja.interface';
import {Comunicacion,Mensaje} from '../../interfaces/comunicacion.interface';
import {EmpresaConsulta} from '../../interfaces/empresa.interface';
describe('Bienvenidas de módulos',()=>{
 it('ordena antes de limitar: pendiente antiguo, resto reciente, sin fecha al final',()=>{
 const datos=[{f:null},...['07','01','06','03','02','05','04'].map(d=>({f:'2026-09-'+d}))];
 expect(ordenarResumen(datos,r=>r.f,true).slice(0,5).map(r=>r.f?.slice(-2))).toEqual(['01','02','03','04','05']);
 expect(ordenarResumen(datos,r=>r.f).map(r=>r.f?.slice(-2))).toEqual(['07','06','05','04','03','02','01',undefined]);expect(datos[0].f).toBeNull();
 });
 it('stock solo de productos activos con control; el mínimo incluido y versiones antiguas excluidas',()=>{
 const base={proAct:true,proTipMov:'A',proConSto:true,proStoAct:2,proStoMin:2,proNom:'Producto',proFecMov:'2026-09-01'};
 const r=resumen.resumenProductos([base,{...base,proTipMov:'B'},{...base,proAct:false},{...base,proConSto:false},{...base,proStoAct:4}] as Producto[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([3,0,1,1]);expect(r.paneles[0].filas.length).toBe(1);
 });
 it('servicios: bajas no son visibles ni cuentan entre tipos activos',()=>{
 const r=resumen.resumenServicios([{serAct:true,serTipMov:'A',serTipSer:'A',serVisCat:true},{serAct:true,serTipMov:'B',serTipSer:'B',serVisCat:true}] as Servicio[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([1,1,1,1]);
 });
 it('personas: datos por completar exige no tener teléfono ni correo',()=>{
 const r=resumen.resumenPersonas([{perAct:true,perTipMov:'A',perTipPer:'FISICA',perEma:'a@test'},{perAct:true,perTipMov:'A',perTipPer:'JURIDICA'},{perAct:true,perTipMov:'B'}] as Persona[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([2,1,1,1]);expect(r.paneles[0].filas.length).toBe(1);
 });
 it('territorio: municipio se distingue por provincia, coordenadas vacías no cuentan',()=>{
 const r=resumen.resumenTerritorio([{domAct:true,domTipMov:'A',domMun:'A',domPro:'X',domCoX:0,domCoY:0},{domAct:true,domTipMov:'A',domMun:'A',domPro:'Y',domCoX:123,domCoY:234}] as Domicilio[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([2,1,2,0]);
 });
 it('administración separa usuarios desactivados y áreas principales',()=>{
 const r=resumen.resumenAdministracion([{usuAct:true},{usuAct:false}] as Usuario[],[{areAct:true,areIdPad:null},{areAct:true,areIdPad:1}] as AreaOrganizativa[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([1,1,2,1]);
 });
 it('proveedores mantiene relaciones sin contacto y no inventa fechas',()=>{
 const r=resumen.resumenProveedores([{empId:9,empNom:'P',empTel:' ',empEma:''},{empId:10,empNom:'Q',empTel:'123',empEma:'a@test',domDirFiscal:'Calle'}] as EmpresaConsulta[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([2,1,1,1]);expect(r.paneles[0].filas[0].fecha).toBeUndefined();
 });
 it('comunicaciones ordena conjuntamente entrada y revisión; recientes excluye pendientes',()=>{
 const r=resumen.resumenComunicaciones([{comAct:true,comAsu:'Revisión',comEst:'ERROR',comFecMov:'2026-09-20'},{comAct:true,comAsu:'Resuelta',comEst:'CERRADA',comFecUlt:'2026-09-21'}] as unknown as Comunicacion[],[{menAsu:'Entrada',menFecRec:'2026-09-01'}] as Mensaje[],[]);
 expect(r.paneles[0].filas.map(f=>f.titulo)).toEqual(['Entrada','Revisión']);expect(r.paneles[1].filas.map(f=>f.titulo)).toEqual(['Resuelta']);
 });
 it('caja: abiertas antiguas primero y cierres recientes primero; diferencias positivas o negativas',()=>{
 const r=resumen.resumenCaja([{cajId:1,cajNom:'Caja',cajAct:true}] as Caja[],[{cajId:1,casEst:'ABIERTA',casFecApe:'2026-09-20'},{cajId:1,casEst:'ABIERTA',casFecApe:'2026-09-01'},{cajId:1,casEst:'CERRADA',casFecCie:'2026-09-02',casImpDif:-2},{cajId:1,casEst:'CERRADA',casFecCie:'2026-09-10',casImpDif:3}] as CajaSesion[]);
 expect(r.indicadores.map(i=>i.valor)).toEqual([1,2,2,2]);expect(r.paneles[0].filas[0].fecha).toBe('2026-09-01');expect(r.paneles[1].filas[0].fecha).toBe('2026-09-10');
 });
 it.each(['ventas','compras'] as const)('%s: pedidos parciales pendientes, recibidos y bajas excluidos',modulo=>{
 const ps=['PARCIAL','RECIBIDO','CONVERTIDO','PENDIENTE'].map((estado,i)=>({dovTip:'PED',dovAct:true,dovEst:estado,dovFec:'2026-09-0'+(4-i),dovNum:estado} as DocumentoVenta));
 ps.push({...ps[0],dovAct:false});const r=resumen.resumenDocumentos(modulo,[],ps,[],[]);
 expect(r.indicadores[1].valor).toBe(2);expect(r.paneles[0].filas.map(f=>f.titulo)).toEqual(['PENDIENTE','PARCIAL']);expect(r.paneles[0].filas.every(f=>f.ruta.startsWith('/'+modulo+'/'))).toBe(true);
 });
 it('todos los módulos vacíos tienen cuatro indicadores y bloques sin datos ficticios',()=>{
 const rs=[resumen.resumenProductos([]),resumen.resumenServicios([]),resumen.resumenPersonas([]),resumen.resumenTerritorio([]),resumen.resumenAdministracion([],[]),resumen.resumenProveedores([]),resumen.resumenComunicaciones([],[],[]),resumen.resumenCaja([],[]),resumen.resumenDocumentos('ventas',[],[],[],[]),resumen.resumenDocumentos('compras',[],[],[],[])];
 for(const r of rs){expect(r.indicadores.map(i=>i.valor)).toEqual([0,0,0,0]);expect(r.paneles.length).toBeGreaterThanOrEqual(2);}
 });
 it('relaciones muestran empresa, tipo y estado, con movimientos recientes primero',()=>{
 const relaciones=[{empresaRelacionada:'Proveedor antiguo',tipo:'PROVEEDOR',activa:true,fechaMovimiento:'2026-09-01'},{empresaRelacionada:'Cliente reciente',tipo:'CLIENTE',activa:false,fechaMovimiento:'2026-09-27'}] as EmpresaRelacion[];
 const p=resumen.resumenAdministracion([],[],relaciones).paneles[2];expect(p.filas.map(f=>f.titulo)).toEqual(['Cliente reciente','Proveedor antiguo']);expect(p.filas[0].detalle).toBe('Cliente · De baja');expect(p.filas[1].detalle).toBe('Proveedor · Activa');expect(p.filas[0].ruta).toBe('/administracion/gestionRelacionesEmpresa');
 });
});
