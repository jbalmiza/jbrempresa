import {Injectable} from '@angular/core';
import {DocumentoContenido,GrupoDocumentacion} from '../interfaces/documentacion-aplicacion.interface';
import {PAGINAS_MANUAL} from '../manual/manual-uso.generado';

const NOMBRES:Record<string,string>={
 accesoModulos:'Inicio',administracion:'Administración',territorio:'Territorio',personas:'Personas',
 productos:'Productos',servicios:'Servicios',ventas:'Ventas',compras:'Compras',recursos:'Recursos',
 caja:'Caja',comunicaciones:'Comunicaciones',empleados:'Empleados',clientes:'Clientes',proveedores:'Proveedores',
};

@Injectable({providedIn:'root'})
export class ManualUsoService {
 grupos():GrupoDocumentacion[]{
  return Object.entries(NOMBRES).map(([id,titulo])=>({
   id,titulo,documentos:PAGINAS_MANUAL.filter(p=>p.modulo===id).map(p=>({id:p.id,titulo:p.titulo})),
  })).filter(grupo=>grupo.documentos.length>0);
 }
 contenido(id:string):DocumentoContenido|null{
  const pagina=PAGINAS_MANUAL.find(p=>p.id===id);
  return pagina?{id:pagina.id,titulo:pagina.titulo,contenido:pagina.contenido}:null;
 }
 apartado(ruta:string,vista:string):string|null{
  const normalizada=ruta.replace(/^\//,'').split('?')[0];
  return PAGINAS_MANUAL.find(p=>p.ruta===normalizada&&p.id.endsWith(`#${vista}`))?.id
   ||PAGINAS_MANUAL.find(p=>p.ruta===normalizada)?.id||null;
 }
}
