import {Component,Input,OnInit,OnDestroy} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute,RouterLink} from '@angular/router';
import {Subscription} from 'rxjs';
import {Supbar} from '../supbar/supbar';
import {Sidebar} from '../sidebar/sidebar';
import {ResumenModulo} from '../resumenModulo/resumenModulo';
import {DialogosService} from '../../core/interaccion/dialogos.service';
import {BienvenidaModuloService} from '../../services/bienvenida-modulo.service';
import {BienvenidaResumen,ModuloResumen} from '../../interfaces/bienvenida-modulo.interface';
@Component({selector:'bienvenidaModulo',standalone:true,imports:[CommonModule,RouterLink,Supbar,Sidebar,ResumenModulo],templateUrl:'./bienvenidaModulo.html',styleUrls:['../../styles/estiloGeneral.css','../../styles/estiloResumenModulo.css']})
export class BienvenidaModulo implements OnInit,OnDestroy {
 @Input() modulo!:ModuloResumen;
 resumen:BienvenidaResumen|null=null;actualizado='';cargando=false;private peticion?:Subscription;
 readonly necesitaEmpresa=(localStorage.getItem('perfil')||'').trim().toUpperCase()==='ADMINISTRADOR'&&!(Number(localStorage.getItem('contexto.empresaId'))>0);
 constructor(private api:BienvenidaModuloService,private dialogos:DialogosService,private route:ActivatedRoute){}
 ngOnInit(){this.modulo ||= this.route.snapshot.data['modulo'];if(!this.necesitaEmpresa)this.consultar();}
 consultar(){if(this.cargando||this.necesitaEmpresa)return;this.cargando=true;this.resumen=null;this.actualizado='';
  this.peticion=this.api.consultar(this.modulo).subscribe({next:r=>{this.resumen=r;this.actualizado=new Date().toISOString();this.cargando=false;},error:e=>{this.cargando=false;this.dialogos.error(e,'No se pudo consultar el resumen del módulo.');}});
 }
 ngOnDestroy(){this.peticion?.unsubscribe();}
}
