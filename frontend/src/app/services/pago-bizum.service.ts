import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../config/api-url.config';
export interface EstadoBizum {numero:string;total:number;estado:string;referencia:string;fecha:string;}
export interface GestionBizum extends EstadoBizum {id:number;empresa:number;pedido:number;creado:string;caduca:string;respuesta:string|null;comercio:string;terminal:string;}
export interface DevolucionBizum {id:number;empresa:number;pago:number;referencia:string;importe:number;motivo:string;estado:string;usuario:string;creado:string;fecha:string;respuesta:string|null;}
export interface ResumenDevolucionBizum {pago:number;cobrado:number;devuelto:number;comprometido:number;disponible:number;conciliacion:string;pruebasDisponibles:boolean;devoluciones:DevolucionBizum[];}
export interface CheckoutBizum {token:string;pago:EstadoBizum;redireccion:{url:string;campos:Record<string,string>}|null;}
export const estadosBizum:Record<string,string>={PENDIENTE:'Pendiente de pago',COBRADO_PENDIENTE:'Cobrado · preparando pedido',PAGADO:'Pagado',RECHAZADO:'Pago rechazado',CANCELADO:'Cancelado',CADUCADO:'Plazo de pago agotado',COBRADO_REVISION:'Cobrado · requiere revisión de la empresa'};
@Injectable({providedIn:'root'})
export class PagoBizumService {
 constructor(private http:HttpClient){}
 disponibilidad(token:string){return this.http.get<{disponible:boolean;obligatorio:boolean}>(API_URL+'/catalogo/publico/'+encodeURIComponent(token)+'/pago');}
 iniciar(token:string,clave:string,pedido:unknown){return this.http.post<CheckoutBizum>(API_URL+'/catalogo/publico/'+encodeURIComponent(token)+'/pedidos/bizum',{clave,pedido});}
 iniciarEmpleado(token:string,clave:string,pedido:unknown){return this.http.post<CheckoutBizum>(API_URL+'/catalogo/empleados/pedidos/bizum',{clave,pedido},{params:{token}});}
 consultar(token:string){return this.http.get<EstadoBizum>(API_URL+'/pagos/bizum/publico/'+encodeURIComponent(token));}
 cancelar(token:string){return this.http.post<EstadoBizum>(API_URL+'/pagos/bizum/publico/'+encodeURIComponent(token)+'/cancelar',{});}
 gestion(){return this.http.get<GestionBizum[]>(API_URL+'/pagos/bizum');}
 devoluciones(pago:number){return this.http.get<ResumenDevolucionBizum>(API_URL+'/pagos/bizum/'+pago+'/devoluciones');}
 solicitarDevolucion(pago:number,clave:string,importe:number,motivo:string){return this.http.post<DevolucionBizum>(API_URL+'/pagos/bizum/'+pago+'/devoluciones',{clave,importe,motivo});}
 cancelarDevolucion(id:number){return this.http.post<DevolucionBizum>(API_URL+'/pagos/bizum/devoluciones/'+id+'/cancelar',{});}
 enviarDevolucionPrueba(id:number){return this.http.post<DevolucionBizum>(API_URL+'/pagos/bizum/devoluciones/'+id+'/enviar-prueba',{});}
 redirigir(checkout:CheckoutBizum){
  if(!checkout.redireccion)return false;
  if(!['https://sis-t.redsys.es:25443/sis/realizarPago','https://sis.redsys.es/sis/realizarPago'].includes(checkout.redireccion.url))throw Error('Destino de pago no válido.');
  const form=document.createElement('form');form.method='POST';form.action=checkout.redireccion.url;form.hidden=true;
  for(const nombre of ['Ds_SignatureVersion','Ds_MerchantParameters','Ds_Signature']){const input=document.createElement('input');input.type='hidden';input.name=nombre;input.value=checkout.redireccion.campos[nombre];form.appendChild(input);}
  document.body.appendChild(form);form.submit();return true;
 }
}
