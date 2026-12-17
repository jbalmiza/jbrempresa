import {EmpresaRelacionService} from './empresa-relacion.service';
import {inject,Injectable} from '@angular/core';
import {forkJoin,map,Observable,throwError,switchMap,of} from 'rxjs';
import {BienvenidaResumen,ModuloResumen} from '../interfaces/bienvenida-modulo.interface';
import {ProductoService} from './producto.service';
import {ServicioService} from './servicio.service';
import {PersonaService} from './persona.service';
import {DomicilioService} from './domicilio.service';
import {UsuarioService} from './usuario.service';
import {AreaOrganizativaService} from './area-organizativa.service';
import {CatalogoService} from './catalogo.service';
import {ComunicacionService} from './comunicacion.service';
import {CajaService} from './caja.service';
import {DocumentoVentaService} from './documento-venta.service';
import {DocumentoCompraService} from './documento-compra.service';
import * as resumen from '../shared/utils/bienvenida-modulo.util';
@Injectable({providedIn:'root'})
export class BienvenidaModuloService {
 private relaciones=inject(EmpresaRelacionService);
 private productos=inject(ProductoService);private servicios=inject(ServicioService);private personas=inject(PersonaService);private domicilios=inject(DomicilioService);
 private usuarios=inject(UsuarioService);private areas=inject(AreaOrganizativaService);private catalogo=inject(CatalogoService);private comunicaciones=inject(ComunicacionService);
 private caja=inject(CajaService);private ventas=inject(DocumentoVentaService);private compras=inject(DocumentoCompraService);
 consultar(modulo:ModuloResumen):Observable<BienvenidaResumen>{
  const admin=(localStorage.getItem('perfil')||'').toUpperCase()==='ADMINISTRADOR';
  const empresa=Number(localStorage.getItem(admin?'contexto.empresaId':'empresaId'));
  if(!(empresa>0))return throwError(()=>new Error('Seleccione una empresa para consultar el resumen.'));
  // Las API mantienen su autorización. Acota también las consultas multempresa del administrador.
  const propias=<T extends {empId:number}>(rs:T[])=>rs.filter(r=>Number(r.empId)===empresa);
  switch(modulo){
   case 'productos':return this.productos.obtenerProductos().pipe(map(rs=>resumen.resumenProductos(propias(rs))));
   case 'servicios':return this.servicios.consultar().pipe(map(rs=>resumen.resumenServicios(propias(rs))));
   case 'personas':return this.personas.obtenerPersonas().pipe(map(rs=>resumen.resumenPersonas(propias(rs))));
   case 'territorio':return this.domicilios.obtenerDomicilios().pipe(map(rs=>resumen.resumenTerritorio(propias(rs))));
   case 'administracion':return forkJoin({usuarios:this.usuarios.obtenerUsuarios(),areas:this.areas.consultar(),relaciones:this.relaciones.listar()}).pipe(map(r=>resumen.resumenAdministracion(propias(r.usuarios),propias(r.areas),propias(r.relaciones))));
   // empId identifica aquí al proveedor: la API ya limita las relaciones de la compradora.
   case 'proveedores':return this.catalogo.datosProveedores().pipe(map(resumen.resumenProveedores));
   case 'comunicaciones':return forkJoin({conversaciones:this.comunicaciones.consultar(),entrada:this.comunicaciones.entrada(),contactos:this.comunicaciones.contactosSinIdentificar()}).pipe(map(r=>resumen.resumenComunicaciones(propias(r.conversaciones),propias(r.entrada),propias(r.contactos))));
   case 'caja':return forkJoin({cajas:this.caja.cajas(),sesiones:this.caja.sesiones()}).pipe(map(r=>resumen.resumenCaja(propias(r.cajas),propias(r.sesiones))));
   case 'ventas':case 'compras':{
    const api=modulo==='ventas'?this.ventas:this.compras;
    return api.configuracion().pipe(switchMap(config=>forkJoin({pre:config.mostrarPresupuestos?api.consultar('PRE'):of([]),ped:api.consultar('PED'),alb:config.mostrarAlbaranes?api.consultar('ALB'):of([]),fac:api.consultar('FAC'),personas:this.personas.obtenerPersonasSelector()}).pipe(map(r=>{
     const nombres=new Map(r.personas.map(p=>[p.perId,p.perNomCom]));
     const enriquecer=(rs:typeof r.ped)=>propias(rs).map(d=>({...d,personaNomCom:d.personaNomCom||nombres.get(d.perId)}));
     const vista=resumen.resumenDocumentos(modulo,enriquecer(r.pre),enriquecer(r.ped),enriquecer(r.alb),enriquecer(r.fac));
     vista.indicadores=vista.indicadores.filter(i=>(config.mostrarPresupuestos||i.titulo!=='Presupuestos')&&(config.mostrarAlbaranes||i.titulo!=='Albaranes'));
     return vista;
    }))));
   }
  }
 }
}
