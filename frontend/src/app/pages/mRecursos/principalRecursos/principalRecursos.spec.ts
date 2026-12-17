import {of,throwError} from 'rxjs';
import {PrincipalRecursos} from './principalRecursos';
import {Recurso} from '../../../interfaces/recurso.interface';
import {Recursos} from '../recursos/recursos';
describe('Resumen de Recursos',()=>{
 beforeEach(()=>localStorage.clear());afterEach(()=>localStorage.clear());
 const recurso=(id:number,tipo:string,mov:string,ope=true,act=true)=>({reoId:id,reoTip:tipo,reoTipMov:mov,reoOpe:ope,reoAct:act} as Recurso);
 const datos=[recurso(1,'EMPLEADO','A'),recurso(2,'EMPLEADO','M',false),recurso(3,'EMPLEADO','B'),recurso(4,'MAQUINARIA','A'),recurso(5,'MAQUINARIA','B'),recurso(1,'EMPLEADO','A',true,false)];
 it('distingue vigencia, baja y operativo; agendas solo de empleados activos',()=>{
 const c=new PrincipalRecursos({consultar:()=>of(datos)} as never,{recursos:()=>of([{ragTip:'EMPLEADO',ragRefId:1},{ragTip:'EMPLEADO',ragRefId:3},{ragTip:'DOMICILIO',ragRefId:2}])} as never,{} as never);
 c.ngOnInit();expect(c.indicadores.map(i=>i.valor)).toEqual([2,1,2,2]);expect(c.conAgenda).toBe(1);expect(c.sinAgenda).toBe(1);
 });
 it('administrador sin empresa no consulta y un fallo no muestra ceros',()=>{
 localStorage.setItem('perfil','ADMINISTRADOR');let consultas=0,avisos=0;
 const api={consultar:()=>{consultas++;return throwError(()=>new Error('fallo'));}};
 const agendas={recursos:()=>of([])};const dialogos={error:()=>avisos++};
 new PrincipalRecursos(api as never,agendas as never,dialogos as never).ngOnInit();expect(consultas).toBe(0);
 localStorage.setItem('perfil','JEFE');const c=new PrincipalRecursos(api as never,agendas as never,dialogos as never);c.ngOnInit();expect(avisos).toBe(1);expect(c.actualizado).toBe('');expect(c.cargando).toBe(false);
 });
 it('los enlaces a bajas y operativos incluyen ambos tipos; quitar filtro recupera gestión',()=>{
 const route={snapshot:{data:{gestion:true},queryParamMap:new Map([['estado','BAJA']])}};
 const c=new Recursos({consultar:()=>of(datos.filter(r=>r.reoAct))} as never,{obtenerPersonasSelector:()=>of([])} as never,route as never,{} as never,{} as never);
 c.ngOnInit();expect(c.datosGestion.map(r=>r.reoId)).toEqual([3,5]);c.filtroResumen='OPERATIVO';expect(c.datosGestion.map(r=>r.reoId)).toEqual([1,4]);c.limpiarResumen();expect(c.todosTipos).toBe(false);expect(c.datosGestion.length).toBe(3);
 });
});
