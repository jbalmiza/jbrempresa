import {CommonModule} from '@angular/common';
import {Component,OnDestroy} from '@angular/core';
import {NavigationEnd,Router} from '@angular/router';
import {Subscription,filter} from 'rxjs';
import {ManualUsoService} from '../../services/manual-uso.service';
import {abrirManualUso} from '../../shared/utils/manual-uso-navigation.util';

/** Acceso contextual común para todas las ventanas documentadas. */
@Component({
 selector:'botonAyuda',standalone:true,imports:[CommonModule],
 template:'<button *ngIf="disponible" type="button" class="ayuda-ventana" (click)="abrir()" aria-label="Ayuda de esta ventana">? Ayuda</button>',
 styles:['.ayuda-ventana{position:fixed;right:24px;bottom:24px;z-index:10010;padding:11px 17px;border:1px solid #86a7d0;border-radius:9px;background:#e7f1ff;color:#163d69;font:600 15px Calibri,Arial,sans-serif;box-shadow:0 3px 12px #1a3a562b;cursor:pointer}.ayuda-ventana:hover{background:#d8eafa}.ayuda-ventana:focus-visible{outline:3px solid #4489dc;outline-offset:2px}']
})
export class BotonAyuda implements OnDestroy {
 disponible=false;
 private readonly navegacion:Subscription;
 constructor(private router:Router,private manual:ManualUsoService){
  this.actualizar();
  this.navegacion=router.events.pipe(filter(e=>e instanceof NavigationEnd)).subscribe(()=>this.actualizar());
 }
 ngOnDestroy(){this.navegacion.unsubscribe()}
 private actualizar(){this.disponible=!!this.manual.apartado(this.router.url,'general')}
 private vista():string{
  const visible=(selector:string)=>Array.from(document.querySelectorAll<HTMLElement>(selector)).some(e=>e.getClientRects().length>0);
  for(const vista of ['configuracion','qr','preview','nueva','mensajeEntrada','detalle','sesion','capacidades','formulario','agenda'])if(visible(`[data-ayuda-vista="${vista}"]`))return vista;
  if(visible('[data-ayuda-vista="movimiento"]'))return 'movimiento';
  if(visible('documentacionAdjunta'))return 'adjuntos';
  if(visible('selectorMalla .fondo, mallaRegistros'))return 'malla';
  if(visible('selectorMapa .fondo, mapaRegistros'))return 'mapa';
  if(visible('arbolRegistros'))return 'arbol';
  if(visible('agendaRegistros'))return 'agenda';
  if(Array.from(document.querySelectorAll<HTMLElement>('.tabla-contenedor')).some(e=>e.getClientRects().length>0&&/hist[oó]rico/i.test(e.querySelector('.titulo, .tabla-titulo')?.textContent||'')))return 'historico';
  if(visible('tabla'))return 'tabla';
  if(visible('.form-contenedor input, .form-contenedor select, .form-contenedor textarea, .form-grupo input, .form-grupo select, .form-grupo textarea, form input, form select, form textarea'))return 'formulario';
  if(visible('table'))return 'tabla';
  return 'general';
 }
 abrir(){
  const origen=this.router.url;
  const apartado=this.manual.apartado(origen,this.vista());
  if(apartado)abrirManualUso(this.router,{solo:1,apartado});
 }
}
