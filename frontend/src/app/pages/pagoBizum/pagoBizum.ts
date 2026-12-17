import { Component,OnInit,OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute,RouterLink } from '@angular/router';
import { PagoBizumService,EstadoBizum,estadosBizum } from '../../services/pago-bizum.service';
import { DialogosService } from '../../core/interaccion/dialogos.service';
@Component({selector:'pago-bizum',standalone:true,imports:[CommonModule,RouterLink],styleUrl:'../../styles/estiloGeneral.css',templateUrl:'./pagoBizum.html'})
export class PagoBizumPage implements OnInit,OnDestroy {
 pago:EstadoBizum|null=null;estados=estadosBizum;cargando=false;token='';catalogo:string|null=null;private temporizador?:ReturnType<typeof setTimeout>;private consultas=0;private destruido=false;
 constructor(private route:ActivatedRoute,private api:PagoBizumService,private dialogos:DialogosService){}
 ngOnInit(){this.token=this.route.snapshot.paramMap.get('token')||'';this.catalogo=sessionStorage.getItem('bizumCatalogo:'+this.token);this.consultar();}
 ngOnDestroy(){this.destruido=true;clearTimeout(this.temporizador);}
 consultar(){if(this.cargando)return;clearTimeout(this.temporizador);this.cargando=true;this.api.consultar(this.token).subscribe({next:p=>{this.pago=p;this.cargando=false;if(!this.destruido&&['PENDIENTE','COBRADO_PENDIENTE'].includes(p.estado)&&this.consultas++<20)this.temporizador=setTimeout(()=>this.consultar(),3000);},error:e=>{this.cargando=false;this.dialogos.error(e);}});}
 async cancelar(){if(!await this.dialogos.confirmar('¿Cancelar este pedido y liberar su reserva de stock?'))return;clearTimeout(this.temporizador);this.cargando=true;this.api.cancelar(this.token).subscribe({next:p=>{this.pago=p;this.cargando=false;},error:e=>{this.cargando=false;this.dialogos.error(e);}});}
}
