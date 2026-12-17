import {Component,OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterLink} from '@angular/router';
import {forkJoin} from 'rxjs';
import {Sidebar} from '../../../components/sidebar/sidebar';
import {Supbar} from '../../../components/supbar/supbar';
import {ResumenModulo,IndicadorModulo} from '../../../components/resumenModulo/resumenModulo';
import {RecursoService} from '../../../services/recurso.service';
import {AgendaService} from '../../../services/agenda.service';
import {DialogosService} from '../../../core/interaccion/dialogos.service';
import {Recurso} from '../../../interfaces/recurso.interface';
@Component({selector:'PrincipalRecursos',standalone:true,imports:[CommonModule,RouterLink,Sidebar,Supbar,ResumenModulo],templateUrl:'./principalRecursos.html',styleUrls:['../../../styles/estiloGeneral.css','../../../styles/estiloResumenModulo.css']})
export class PrincipalRecursos implements OnInit {
 cargando=false;actualizado='';recursos:Recurso[]=[];conAgenda=0;sinAgenda=0;
 readonly necesitaEmpresa=(localStorage.getItem('perfil')||'').trim().toUpperCase()==='ADMINISTRADOR'&&!(Number(localStorage.getItem('contexto.empresaId'))>0);
 constructor(private api:RecursoService,private agendas:AgendaService,private dialogos:DialogosService){}
 ngOnInit(){if(!this.necesitaEmpresa)this.consultar();}
 consultar(){
  if(this.cargando||this.necesitaEmpresa)return;
  this.cargando=true;this.actualizado='';
  forkJoin({recursos:this.api.consultar(),agendas:this.agendas.recursos()}).subscribe({next:({recursos,agendas})=>{
   this.recursos=recursos.filter(r=>r.reoAct);
   const empleados=this.recursos.filter(r=>r.reoTip==='EMPLEADO'&&r.reoTipMov!=='B');
   const ids=new Set(agendas.filter(a=>a.ragTip==='EMPLEADO').map(a=>a.ragRefId));
   this.conAgenda=empleados.filter(r=>ids.has(r.reoId!)).length;this.sinAgenda=empleados.length-this.conAgenda;
   this.actualizado=new Date().toISOString();this.cargando=false;
  },error:e=>{this.cargando=false;this.dialogos.error(e,'No se pudo consultar el resumen de Recursos.');}});
 }
 get tipos(){return (['EMPLEADO','MAQUINARIA'] as const).map(tipo=>{const rs=this.recursos.filter(r=>r.reoTip===tipo);return{tipo,nombre:tipo==='EMPLEADO'?'Empleados':'Maquinaria',activos:rs.filter(r=>r.reoTipMov!=='B').length,bajas:rs.filter(r=>r.reoTipMov==='B').length,operativos:rs.filter(r=>r.reoTipMov!=='B'&&r.reoOpe).length};});}
 get indicadores():IndicadorModulo[]{const ts=this.tipos;const ruta='/recursos/gestionRecursos';return[
 {titulo:'Empleados activos',valor:ts[0].activos,detalle:'Gestión de empleados',ruta,parametros:{tipo:'EMPLEADO',estado:'ACTIVO'}},
 {titulo:'Maquinaria activa',valor:ts[1].activos,detalle:'Gestión de maquinaria',ruta,parametros:{tipo:'MAQUINARIA',estado:'ACTIVO'}},
 {titulo:'Recursos operativos',valor:ts.reduce((n,t)=>n+t.operativos,0),detalle:'Empleados y maquinaria',ruta,parametros:{estado:'OPERATIVO'}},
 {titulo:'Recursos de baja',valor:ts.reduce((n,t)=>n+t.bajas,0),detalle:'Consultar bajas',ruta,parametros:{estado:'BAJA'}}];}
}
