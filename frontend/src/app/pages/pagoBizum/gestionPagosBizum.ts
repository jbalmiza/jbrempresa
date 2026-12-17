import { Component,ElementRef,OnInit,ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Supbar } from '../../components/supbar/supbar';
import { Sidebar } from '../../components/sidebar/sidebar';
import { Tabla } from '../../components/tabla/tabla';
import { BarraAcciones } from '../../directives/barraAcciones/barraAcciones';
import { PagoBizumService,GestionBizum,DevolucionBizum,ResumenDevolucionBizum,estadosBizum } from '../../services/pago-bizum.service';
import { DialogosService } from '../../core/interaccion/dialogos.service';

const estadosDevolucion:Record<string,string>={SOLICITADA:'Preparada',ENVIANDO:'Enviando',ACEPTADA:'Aceptada por Redsys',RECHAZADA:'Rechazada',INCIERTA:'Respuesta incierta · contrastar con Redsys',CANCELADA:'Cancelada'};

@Component({selector:'gestion-pagos-bizum',standalone:true,
  imports:[CommonModule,FormsModule,Supbar,Sidebar,Tabla,BarraAcciones],
  styleUrl:'../../styles/estiloGeneral.css',templateUrl:'./gestionPagosBizum.html'})
export class GestionPagosBizum implements OnInit {
 @ViewChild('campoImporte') campoImporte?:ElementRef<HTMLInputElement>;
 @ViewChild('campoMotivo') campoMotivo?:ElementRef<HTMLInputElement>;
 datos:(GestionBizum&{estadoVista:string})[]=[];
 devolucionesDatos:(DevolucionBizum&{estadoVista:string})[]=[];
 seleccionado:GestionBizum|null=null;
 resumen:ResumenDevolucionBizum|null=null;
 devolucionSeleccionada:DevolucionBizum|null=null;
 importe:number|null=null;motivo='';validacion=false;cargando=false;operando=false;
 private intento:{clave:string;importe:number;motivo:string}|null=null;
 columnas=['numero','total','estadoVista','referencia','creado','fecha','caduca','respuesta','comercio','terminal','id','empresa','pedido','estado'];
 titulos={id:'Id Pago',empresa:'Empresa',pedido:'Id Pedido',creado:'Creado',caduca:'Caducidad',respuesta:'Respuesta bancaria',comercio:'Comercio',terminal:'Terminal',numero:'Pedido',total:'Importe (€)',estado:'Código de estado',estadoVista:'Estado',referencia:'Referencia bancaria',fecha:'Actualizado'};
 columnasDevolucion=['creado','importe','estadoVista','motivo','respuesta','usuario','id','empresa','pago','referencia','fecha','estado'];
 titulosDevolucion={id:'Id Devolución',empresa:'Empresa',pago:'Id Pago',referencia:'Referencia bancaria',importe:'Importe (€)',estado:'Código de estado',estadoVista:'Estado',motivo:'Motivo',usuario:'Usuario',creado:'Creado',fecha:'Actualizado',respuesta:'Respuesta Redsys'};
 readonly estados=estadosBizum;
 constructor(private api:PagoBizumService,private dialogos:DialogosService){}
 ngOnInit(){this.consultar();}
 consultar(){if(this.cargando)return;this.cargando=true;
   this.api.gestion().subscribe({next:r=>{this.datos=r.map(p=>({...p,estadoVista:estadosBizum[p.estado]||p.estado}));this.cargando=false;
      if(this.seleccionado){this.seleccionado=this.datos.find(p=>p.id===this.seleccionado?.id)||null;if(this.seleccionado)this.cargarDevoluciones();else this.resumen=null;}
   },error:e=>{this.cargando=false;this.dialogos.error(e);}});
 }
 seleccionar(pago:GestionBizum){this.seleccionado=pago;this.devolucionSeleccionada=null;this.resumen=null;this.importe=null;this.motivo='';this.validacion=false;this.intento=null;this.cargarDevoluciones();}
 cargarDevoluciones(){if(!this.seleccionado)return;const id=this.seleccionado.id;this.api.devoluciones(id).subscribe({next:r=>{if(this.seleccionado?.id===id){this.resumen=r;this.devolucionesDatos=r.devoluciones.map(d=>({...d,estadoVista:estadosDevolucion[d.estado]||d.estado}));this.devolucionSeleccionada=this.devolucionesDatos.find(d=>d.id===this.devolucionSeleccionada?.id)||null;}},error:e=>this.dialogos.error(e)});}
 get puedeSolicitar(){return !!this.seleccionado&&['PAGADO','COBRADO_PENDIENTE','COBRADO_REVISION'].includes(this.seleccionado.estado)&&!!this.resumen?.disponible;}
 solicitar(){if(!this.seleccionado||!this.resumen||this.operando)return;
   if(this.importe===null||!Number.isFinite(this.importe)||this.importe<=0||Math.abs(Math.round(this.importe*100)-this.importe*100)>0.000001||this.importe>this.resumen.disponible){this.validacion=true;this.campoImporte?.nativeElement.focus();this.dialogos.avisar('Indica un importe válido que no supere el saldo disponible.');return;}
   if(!this.motivo.trim()||this.motivo.trim().length>300){this.validacion=true;this.campoMotivo?.nativeElement.focus();this.dialogos.avisar('Indica el motivo de la devolución.');return;}
   const importe=this.importe,motivo=this.motivo.trim();if(!this.intento||this.intento.importe!==importe||this.intento.motivo!==motivo)this.intento={clave:crypto.randomUUID(),importe,motivo};
   this.operando=true;this.api.solicitarDevolucion(this.seleccionado.id,this.intento.clave,importe,motivo).subscribe({next:()=>{this.operando=false;this.importe=null;this.motivo='';this.validacion=false;this.intento=null;this.cargarDevoluciones();this.dialogos.exito('Devolución preparada. Aún no se ha enviado al banco.');},error:e=>{this.operando=false;this.dialogos.error(e);}});
 }
 async enviar(){const d=this.devolucionSeleccionada;if(!d||this.operando||!this.resumen?.pruebasDisponibles||d.estado!=='SOLICITADA')return;
   if(!await this.dialogos.confirmar(`¿Enviar a Redsys de PRUEBAS la devolución de ${d.importe.toFixed(2)} € del pedido ${this.seleccionado?.numero}?`))return;
   this.operando=true;this.api.enviarDevolucionPrueba(d.id).subscribe({next:r=>{this.operando=false;this.devolucionSeleccionada=r;this.cargarDevoluciones();this.dialogos.avisar(r.estado==='ACEPTADA'?'Redsys aceptó la devolución de prueba.':r.estado==='INCIERTA'?'Resultado incierto. Contrasta la operación en Redsys antes de cualquier otra acción.':'Redsys rechazó la devolución.');},error:e=>{this.operando=false;this.dialogos.error(e);this.cargarDevoluciones();}});
 }
 async cancelar(){const d=this.devolucionSeleccionada;if(!d||this.operando||d.estado!=='SOLICITADA')return;
   if(!await this.dialogos.confirmar('¿Cancelar esta solicitud de devolución que todavía no se ha enviado?'))return;
   this.operando=true;this.api.cancelarDevolucion(d.id).subscribe({next:r=>{this.operando=false;this.devolucionSeleccionada=r;this.cargarDevoluciones();},error:e=>{this.operando=false;this.dialogos.error(e);}});
 }
}
