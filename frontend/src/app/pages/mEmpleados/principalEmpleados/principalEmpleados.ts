import {Component,OnInit} from '@angular/core';import {CommonModule} from '@angular/common';import {RouterLink} from '@angular/router';
import {Supbar} from '../../../components/supbar/supbar';import {Sidebar} from '../../../components/sidebar/sidebar';import {ResumenModulo,IndicadorModulo} from '../../../components/resumenModulo/resumenModulo';import {AgendaService} from '../../../services/agenda.service';import {DialogosService} from '../../../core/interaccion/dialogos.service';import {ResumenEmpleados,ActividadResumen} from '../../../interfaces/resumen-empleados.interface';
@Component({selector:'principal-empleados',standalone:true,imports:[CommonModule,RouterLink,Supbar,Sidebar,ResumenModulo],templateUrl:'./principalEmpleados.html',styleUrls:['../../../styles/estiloGeneral.css','../../../styles/estiloResumenModulo.css']})
export class PrincipalEmpleados implements OnInit {
 resumen:ResumenEmpleados|null=null;cargando=false;
 readonly necesitaEmpresa=(localStorage.getItem('perfil')||'').trim().toUpperCase()==='ADMINISTRADOR'&&!(Number(localStorage.getItem('contexto.empresaId'))>0);
 constructor(private api:AgendaService,private dialogos:DialogosService){}
 ngOnInit(){if(!this.necesitaEmpresa)this.consultar();}
 consultar(){if(this.cargando||this.necesitaEmpresa)return;this.cargando=true;this.resumen=null;this.api.resumenEmpleados().subscribe({next:r=>{this.resumen=r;this.cargando=false;},error:e=>{this.cargando=false;this.dialogos.error(e,'No se pudo consultar el resumen de Empleados.');}});}
 get indicadores():IndicadorModulo[]{const r=this.resumen;if(!r)return[];const ruta=r.equipo?'/recursos/gestionAgendas':'/empleados/agenda';const hoy=r.actualizado.slice(0,10);
 if(r.equipo)return[
 {titulo:'Empleados activos',valor:r.recursos.find(t=>t.tipo==='EMPLEADO')?.activos||0,detalle:'Recursos del equipo',ruta:'/recursos/gestionRecursos'},
 {titulo:'Recursos operativos',valor:r.recursos.reduce((a,t)=>a+t.operativos,0),detalle:'Empleados y maquinaria',ruta:'/recursos/gestionRecursos'},
 {titulo:'Tareas de hoy',valor:r.tareasHoy,detalle:'Agendas del equipo',ruta},
 {titulo:'Pendientes',valor:r.pendientes,detalle:'Todas las fechas',ruta}];
 return[{titulo:'Tareas de hoy',valor:r.tareasHoy,detalle:'Tu agenda de hoy',ruta,parametros:{fecha:hoy}},
 {titulo:'Pendientes',valor:r.pendientes,detalle:'Todas las fechas',ruta,parametros:{estado:'PENDIENTE'}},
 {titulo:'En curso',valor:r.enCurso,detalle:'Todas las fechas',ruta,parametros:{estado:'EN_CURSO'}},
 {titulo:'Finalizadas de hoy',valor:r.finalizadasHoy,detalle:'Programadas para hoy',ruta,parametros:{estado:'FINALIZADO',fecha:hoy}}];}
 parametros(a:ActividadResumen){return{recursoAgendaId:a.agendaId,fecha:a.inicio?.slice(0,10)||this.resumen?.actualizado.slice(0,10)};}
 estado(v:string){return v==='EN_CURSO'?'En curso':v==='PENDIENTE'?'Pendiente':v==='CONFIRMADA'?'Confirmada':v;}
 tipo(v:string){return v==='EMPLEADO'?'Empleados':v==='MAQUINARIA'?'Maquinaria':v;}
 anchoCarga(minutos:number){const max=Math.max(1,...(this.resumen?.carga.map(c=>c.minutosHoy)||[]));return 100*minutos/max;}
}
