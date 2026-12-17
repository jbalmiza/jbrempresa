import {of} from 'rxjs';
import {vi} from 'vitest';
import {routes} from '../../../app.routes';
import {MENUS_MODULOS} from '../../../config/menu-modulos.config';
import {DocumentosVenta} from './documentosVenta';

describe('Registro y Gestión de ventas del empleado',()=>{
 it('ofrece rutas separadas y nombres coherentes en el menú',()=>{
  const registro=routes.find(r=>r.path==='empleados/pedidos');
  const gestion=routes.find(r=>r.path==='empleados/gestionVentas');
  expect(registro?.title).toBe('Registro de ventas');
  expect(registro?.data?.['registroEmpleado']).toBe(true);
  expect(registro?.data?.['modoGestion']).not.toBe(true);
  expect(gestion?.title).toBe('Gestión de ventas');
  expect(gestion?.data?.['registroEmpleado']).toBe(true);
  expect(gestion?.data?.['modoGestion']).toBe(true);
  const grupos=MENUS_MODULOS['empleados'].grupos;
  expect(grupos.find(g=>g.texto==='Registro')?.opciones).toContainEqual({texto:'Registro de ventas',ruta:'pedidos'});
  expect(grupos.find(g=>g.texto==='Gestión')?.opciones).toContainEqual({texto:'Gestión de ventas',ruta:'gestionVentas'});
 });

 it('consulta según la vista y abre el catálogo para registrar pedidos',()=>{
  const consultar=vi.fn(()=>of([]));
  const navegar=vi.fn();
  const componente=Object.create(DocumentosVenta.prototype) as DocumentosVenta;
  Object.assign(componente,{tipo:'PED',vista:'tabla',modoGestion:false,registroEmpleado:true,service:{consultar},
   router:{navigate:navegar},filtroResumen:'',datos:[],aperturaResumen:null});
  componente.consultar();
  expect(consultar).toHaveBeenLastCalledWith('PED',false);
  componente.insertar();
  expect(navegar).toHaveBeenCalledWith(['/empleados/catalogo']);
  componente.modoGestion=true;
  componente.consultar();
  expect(consultar).toHaveBeenLastCalledWith('PED',true);
 });
});
