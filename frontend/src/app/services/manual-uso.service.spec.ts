import {routes} from '../app.routes';
import {MENUS_MODULOS} from '../config/menu-modulos.config';
import {ManualUsoService} from './manual-uso.service';

describe('Manual de uso único',()=>{
 const manual=new ManualUsoService();

 it('cubre todas las rutas de los menús de módulos',()=>{
  for(const [modulo,menu] of Object.entries(MENUS_MODULOS)){
   expect(manual.grupos().some(grupo=>grupo.id===modulo)).toBe(true);
   for(const grupo of menu.grupos)for(const opcion of grupo.opciones){
    if(!opcion.ruta)continue;
    expect(manual.apartado(`/${modulo}/${opcion.ruta}`,'tabla'),`${modulo}/${opcion.ruta}`).not.toBeNull();
   }
  }
 });

 it('documenta todas las rutas internas con componente y conserva el apartado de cada vista',()=>{
  const excluidas=new Set(['accesoLogin','documentacion','documentacion/manual','pago/bizum/:token','catalogo/:token']);
  for(const ruta of routes){
   if(!ruta.path||!ruta.component||excluidas.has(ruta.path))continue;
   expect(manual.apartado(`/${ruta.path}`,'general'),ruta.path).not.toBeNull();
  }
  const formulario=manual.apartado('/ventas/pedidos','formulario');
  expect(formulario).toBe('ventas/pedidos#formulario');
  expect(manual.contenido(formulario!)?.contenido).toContain('Planificación del pedido');
  expect(manual.grupos().find(g=>g.id==='ventas')?.documentos.some(d=>d.id===formulario)).toBe(true);
  expect(manual.apartado('/recursos/gestionAgendas','agenda')).toBe('recursos/gestionAgendas#agenda');
  expect(manual.contenido('recursos/gestionAgendas#agenda')?.contenido).toContain('Interacciones con la agenda');
  expect(manual.apartado('/productos/productos','malla')).toBe('productos/productos#malla');
  expect(manual.apartado('/territorio/gestionDomicilios','mapa')).toBe('territorio/gestionDomicilios#mapa');
  expect(manual.apartado('/productos/productos','adjuntos')).toBe('productos/productos#adjuntos');
  expect(manual.apartado('/productos/gestionProductos','historico')).toBe('productos/gestionProductos#historico');
  expect(manual.contenido('recursos/gestionAgendas#formulario')?.contenido).toContain('Horario semanal');
  expect(manual.contenido('recursos/gestionAgendas#formulario')?.contenido).not.toContain('**Capacidad:**');
  expect(manual.contenido('administracion/mensajes#general')?.contenido).toContain('Destinatario');
  expect(manual.apartado('/productos/catalogo','configuracion')).toBe('productos/catalogo#configuracion');
  expect(manual.contenido('productos/catalogo#configuracion')?.contenido).toContain('Catálogo publicado');
  expect(manual.contenido('productos/catalogo#qr')?.contenido).toContain('Descargar QR');
  expect(manual.apartado('/comunicaciones/bandeja','nueva')).toBe('comunicaciones/bandeja#nueva');
  expect(manual.contenido('comunicaciones/bandeja#nueva')?.contenido).toContain('Identidad del canal');
  expect(manual.contenido('administracion/gestionEmpresas#movimiento')?.contenido).toContain('Causa del movimiento');
  expect(manual.contenido('administracion/gestionEmpresas#formulario')?.contenido).not.toContain('Causa del movimiento');
  expect(manual.contenido('caja/gestionCaja#sesion')?.contenido).toContain('Histórico de sesiones');
  expect(manual.contenido('recursos/gestionRecursos#capacidades')?.contenido).toContain('Recurso operativo');
 });
});
