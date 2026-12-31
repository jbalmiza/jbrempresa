import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, of } from 'rxjs';
import { API_URL } from '../config/api-url.config';
import { DocumentoVentaService } from './documento-venta.service';
import { DocumentoVenta, DocumentoVentaMovimiento } from '../interfaces/documento-venta.interface';

/** Adaptador del contrato de Compras para el editor documental compartido. */
@Injectable({providedIn:'root'})
export class DocumentoCompraService extends DocumentoVentaService {
 private readonly base = API_URL + '/documentos-compra';
 constructor(private comprasHttp:HttpClient){super(comprasHttp);}
 override configuracion(){return of({mostrarPresupuestos:true,mostrarAlbaranes:true,tipoFacturaAutomatica:'NORMAL' as const,requerirClaveModificacionCadena:false});}
 override consultar(t:string,incluirBajas=false){return this.comprasHttp.get<any[]>(this.base+'/'+t,{params:{incluirBajas}}).pipe(map(ds=>ds.map(d=>this.adaptar(d))));}
 override guardar(t:string,d:DocumentoVenta){return this.comprasHttp.post<any>(this.base+'/'+t,this.entrada(d)).pipe(map(d=>this.adaptar(d)));}
 override actualizar(t:string,d:DocumentoVenta,_propagar=false,_clave=''){return this.comprasHttp.put<any>(this.base+'/'+t+'/'+d.dovId,this.entrada(d)).pipe(map(d=>this.adaptar(d)));}
 override eliminar(t:string,id:number){return this.comprasHttp.delete<void>(this.base+'/'+t+'/'+id);}
 override eliminarCompleto(t:string,id:number){return this.comprasHttp.delete<void>(this.base+'/'+t+'/'+id+'/completo');}
 override convertir(t:string,id:number){return this.operar(t,id,'convertir');}
 override baja(t:string,id:number){return this.operar(t,id,'baja');}
 override reactivar(t:string,id:number){return this.operar(t,id,'reactivar');}
 private operar(t:string,id:number,accion:string){return this.comprasHttp.post<any>(this.base+'/'+t+'/'+id+'/'+accion,{}).pipe(map(d=>this.adaptar(d)));}
 override historico(t:string,id:number){return this.comprasHttp.get<any[]>(this.base+'/'+t+'/'+id+'/historico').pipe(map(ms=>ms.map(m=>{const d=this.adaptar(JSON.parse(m.documento));return {...d,dvmId:m.id,dvmTipMov:m.tipo,dvmCauMov:m.causa,dvmUsuMov:m.usuario,dvmFecMov:m.fecha} as DocumentoVentaMovimiento;})));}
 recibidas(id:number){return this.comprasHttp.get<Record<number,number>>(this.base+'/PED/'+id+'/recibidas');}
 recibir(id:number,entrada:any){return this.comprasHttp.post(this.base+'/PED/'+id+'/recibir',entrada);}
 facturar(entrada:any){return this.comprasHttp.post(this.base+'/facturar',entrada);}
 cambios(id:number){return this.comprasHttp.get<any>(this.base+'/PED/'+id+'/cambios');}
 aceptar(id:number,revision:string){return this.comprasHttp.post(this.base+'/PED/'+id+'/aceptar',{revision});}
 private entrada(d:DocumentoVenta){return {perId:d.perId,fecha:d.dovFec,numeroProveedor:d.numeroProveedor,observaciones:d.dovObs,version:d.version,detalles:d.detalles.map(l=>({id:l.dvdId,proId:l.proId,serId:l.serId,cmpId:l.cmpId??null,nombre:l.dvdNom,observaciones:l.dvdObs,cantidad:l.dvdCan,precio:l.dvdPre,descuento:l.dvdDes,iva:l.dvdIva}))};}
 adaptar(c:any):DocumentoVenta{return {dovId:c.comId,empId:c.empId,dovTip:c.tipo||'PED',dovNum:c.numero||('PED-'+c.comId),perId:c.perIdVen||0,personaNomCom:c.proveedorNombre,dovFec:c.fecha||c.comFecPed,dovEst:c.estado||'PENDIENTE',dovPag:false,importePagado:Number(c.comImpPag||0),importePendiente:Number(c.comImpPen??c.comImpTot??0),dovIdOri:c.origenId,dovIdRai:c.raizId,dovUbi:'',dovFilMal:null,dovColMal:null,dovImpSub:c.comImpSub,dovImpDes:c.comImpDes,dovImpIva:c.comImpIva,dovImpTot:c.comImpTot,dovObs:c.observaciones||'',dovUsuMov:c.comUsuMov,dovFecMov:c.comFecMov,dovAct:c.comAct,numeroProveedor:c.numeroProveedor||'',version:c.version,proveedorEmpresaId:c.proveedorEmpresaId,pedidoVentaId:c.pedidoVentaId,pedidoVentaNumero:c.pedidoVentaNumero,albaranes:c.albaranes||[],detalles:(c.detalles||[]).map((l:any)=>({dvdId:l.comDetId,dovId:l.comId,dvdTipLin:l.cmpId?'C':l.serId?'S':'P',proId:l.proId,serId:l.serId,cmpId:l.cmpId??null,dvdNom:l.nombre,dvdObs:l.observaciones,dvdCan:l.comDetCan,dvdPre:l.comDetPre,dvdDes:l.comDetDes,dvdIva:l.comDetIva,dvdImp:l.comDetImp,dvdDurUni:0,dvdDurTot:0}))};}
}
