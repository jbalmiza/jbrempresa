import { of } from 'rxjs';
import { GestionPagosBizum } from './gestionPagosBizum';

describe('Gestión de devoluciones Bizum',()=>{
  const pago={id:7,empresa:1,pedido:4,numero:'PED-4',total:12.5,estado:'PAGADO',referencia:'000000000007',fecha:'',creado:'',caduca:'',respuesta:'0000',comercio:'999008881',terminal:'1'};
  const resumen={pago:7,cobrado:12.5,devuelto:0,comprometido:0,disponible:12.5,conciliacion:'SIN_CONTRASTE_BANCARIO',pruebasDisponibles:false,devoluciones:[]};
  it('enfoca el importe obligatorio y no prepara una solicitud inválida',()=>{
    let solicitudes=0,avisos=0;
    const vista=new GestionPagosBizum({solicitarDevolucion:()=>{solicitudes++;return of({});}} as never,{avisar:()=>avisos++} as never);
    vista.seleccionado=pago;vista.resumen=resumen;
    vista.solicitar();
    expect(vista.validacion).toBe(true);expect(avisos).toBe(1);expect(solicitudes).toBe(0);
    vista.importe=13;vista.motivo='Incidencia';vista.solicitar();expect(solicitudes).toBe(0);
  });
  it('prepara una devolución parcial sin ejecutar el envío bancario',()=>{
    let solicitud:{pago:number;importe:number;motivo:string}|null=null;
    const api={solicitarDevolucion:(id:number,_clave:string,importe:number,motivo:string)=>{solicitud={pago:id,importe,motivo};return of({});},devoluciones:()=>of(resumen),enviarDevolucionPrueba:()=>{throw Error('No debe enviarse al preparar');}};
    const vista=new GestionPagosBizum(api as never,{exito:()=>{}} as never);
    vista.seleccionado=pago;vista.resumen=resumen;vista.importe=0.29;vista.motivo='  Incidencia  ';
    vista.solicitar();
    expect(solicitud).toEqual({pago:7,importe:0.29,motivo:'Incidencia'});expect(vista.operando).toBe(false);
  });
});
