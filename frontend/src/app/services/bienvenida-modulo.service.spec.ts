import {TestBed} from '@angular/core/testing';
import {provideHttpClient} from '@angular/common/http';
import {provideHttpClientTesting,HttpTestingController} from '@angular/common/http/testing';
import {BienvenidaModuloService} from './bienvenida-modulo.service';
describe('Ámbito de las bienvenidas',()=>{
 let api:BienvenidaModuloService,http:HttpTestingController;
 beforeEach(()=>{localStorage.clear();TestBed.configureTestingModule({providers:[provideHttpClient(),provideHttpClientTesting()]});api=TestBed.inject(BienvenidaModuloService);http=TestBed.inject(HttpTestingController);});
 afterEach(()=>{http.verify();localStorage.clear();});
 it('administrador exige seleccionar empresa antes de consultar',()=>{
 localStorage.setItem('perfil','ADMINISTRADOR');let fallo=false;api.consultar('productos').subscribe({error:()=>fallo=true});expect(fallo).toBe(true);http.expectNone(()=>true);
 });
 it('acota respuestas globales de administración a la empresa seleccionada',()=>{
 localStorage.setItem('perfil','ADMINISTRADOR');localStorage.setItem('contexto.empresaId','3');let valores:number[]=[];let nombres:string[]=[];
 api.consultar('administracion').subscribe(r=>{valores=r.indicadores.map(i=>i.valor);nombres=r.paneles[2].filas.map(f=>f.titulo);});
 http.expectOne(r=>r.url.endsWith('/usuarios')).flush([{empId:1,usuAct:true},{empId:3,usuAct:true}]);
 http.expectOne(r=>r.url.endsWith('/areas-organizativas')).flush([{empId:1,areAct:true},{empId:3,areAct:true}]);http.expectOne(r=>r.url.endsWith('/empresas-relaciones')).flush([{empId:1,empresaRelacionada:'Otra empresa'},{empId:3,empresaRelacionada:'Proveedor propio'}]);expect(valores).toEqual([1,0,1,1]);expect(nombres).toEqual(['Proveedor propio']);
 });
 it('Jefe usa su empresa aunque haya otra selección almacenada',()=>{
 localStorage.setItem('perfil','JEFE');localStorage.setItem('empresaId','1');localStorage.setItem('contexto.empresaId','3');let total=-1;
 api.consultar('servicios').subscribe(r=>total=r.indicadores[0].valor);
 http.expectOne(r=>r.url.endsWith('/servicios')).flush([{empId:1,serAct:true},{empId:3,serAct:true}]);expect(total).toBe(1);
 });
 it('proveedores no confunde empresa proveedora con compradora',()=>{
 localStorage.setItem('perfil','JEFE');localStorage.setItem('empresaId','1');let total=-1;
 api.consultar('proveedores').subscribe(r=>total=r.indicadores[0].valor);
 http.expectOne(r=>r.url.endsWith('/catalogo/proveedores/datos')).flush([{empId:9,empNom:'Proveedor'}]);expect(total).toBe(1);
 });
 it('propaga el error sin fabricar contadores cero',()=>{
 localStorage.setItem('perfil','JEFE');localStorage.setItem('empresaId','1');let fallo=false,recibido=false;
 api.consultar('personas').subscribe({next:()=>recibido=true,error:()=>fallo=true});http.expectOne(r=>r.url.endsWith('/personas')).flush('fallo',{status:500,statusText:'Error'});expect(fallo).toBe(true);expect(recibido).toBe(false);
 });
 it('Ventas no consulta ni enlaza tipos deshabilitados por configuración',()=>{
 localStorage.setItem('perfil','JEFE');localStorage.setItem('empresaId','1');let titulos:string[]=[];
 api.consultar('ventas').subscribe(r=>titulos=r.indicadores.map(i=>i.titulo));
 http.expectOne(r=>r.url.endsWith('/documentos-venta/configuracion')).flush({mostrarPresupuestos:false,mostrarAlbaranes:false});
 http.expectNone(r=>r.url.endsWith('/PRE')||r.url.endsWith('/ALB'));
 http.expectOne(r=>r.url.endsWith('/documentos-venta/PED')).flush([]);http.expectOne(r=>r.url.endsWith('/documentos-venta/FAC')).flush([]);http.expectOne(r=>r.url.includes('/personas/')).flush([]);
 expect(titulos).toEqual(['Pedidos por tramitar','Facturas']);
 });
});
