import { TestBed } from '@angular/core/testing';
import { PagoBizumService } from '../../services/pago-bizum.service';
import { of, Subject, throwError } from 'rxjs';
import { CatalogoPublico } from './catalogoPublico';

describe('Catálogo compartido de proveedores', () => {
  beforeEach(()=>TestBed.configureTestingModule({providers:[{provide:PagoBizumService,useValue:{}}]}));
  it('incluye los ingredientes anunciados en el precio y cobra solo los que exceden el cupo', () => {
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,{} as never,{} as never,{} as never));
    vista.catalogo={componentes:[{id:10,nombre:'Atún',precioAdicional:2},{id:11,nombre:'Gambas',precioAdicional:3}]} as never;
    const producto={id:1,tipo:'PRODUCTO',precio:10,componentes:[],componentesAdicionalesIncluidos:1,maxComponentesAdicionales:2} as never;
    vista.cesta=[{producto,tamano:null,cantidad:2,observaciones:'',componentes:[10,11],resumenComponentes:''}];
    expect(vista.precioLinea(vista.cesta[0])).toBe(26);
    expect(vista.total).toBe(26);
  });
  it('separa tamaños, acumula el mismo y envía su código con su importe en cesta', async () => {
    let elegido='MEDIA';let enviado:any;
    const api={pedir:(_token:string,entrada:any)=>{enviado=entrada;return throwError(()=>({status:409}));}};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,api as never,{solicitarOpcion:()=>Promise.resolve(elegido),error:()=>{}} as never,{} as never));
    const producto={id:1,tipo:'PRODUCTO',nombre:'Plato',precio:50,componentes:[],tamanos:[
      {codigo:'MEDIA',nombre:'Media',precio:6},{codigo:'GRANDE',nombre:'Grande',precio:10}
    ]} as const;
    await vista.agregar(producto as never);await vista.agregar(producto as never);
    elegido='GRANDE';await vista.agregar(producto as never);
    expect(vista.cesta.length).toBe(2);expect(vista.cesta[0].cantidad).toBe(2);
    expect(vista.total).toBe(22);
    vista.pagoCargado=true;vista.nombre='Cliente';vista.telefono='600000000';vista.enviar();
    expect(enviado.lineas.map((l:any)=>l.tamano)).toEqual(['MEDIA','GRANDE']);
    vista.quitar(producto as never);expect(vista.cestaAbierta).toBe(true);expect(vista.unidades).toBe(3);
  });

  it('cancelar la elección no incorpora el producto', async () => {
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,{} as never,{solicitarOpcion:()=>Promise.resolve(null)} as never,{} as never));
    await vista.agregar({tamanos:[{codigo:'MEDIA',nombre:'Media',precio:6}]} as never);
    expect(vista.cesta).toEqual([]);
  });

  const datos = {empresa:'Proveedor',productos:[],avisos:[],modalidad:'DOMICILIO'};

  it('al cambiar de proveedor descarta la cesta y las respuestas del anterior', () => {
    const anterior = new Subject<any>();
    const api = {proveedor:(id:number)=>id===4?anterior:of({...datos,empresa:'Otro proveedor'})};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,api as never,{} as never,{} as never));
    vista.proveedorId=4;vista.ngOnChanges();
    vista.cesta=[{producto:{id:1} as never,cantidad:1,observaciones:'',componentes:[],resumenComponentes:'',tamano:null}];
    vista.proveedorId=5;vista.ngOnChanges();
    anterior.next(datos);
    expect(vista.catalogo?.empresa).toBe('Otro proveedor');
    expect(vista.cesta.length).toBe(0);
    vista.ngOnDestroy();
  });

  it('envía por el endpoint protegido y presenta la denegación con el diálogo común', () => {
    let destino=0,avisos=0;
    const api={pedirProveedor:(id:number)=>{destino=id;return throwError(()=>({status:403}));}};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,api as never,{error:()=>avisos++} as never,{} as never));
    vista.proveedorId=4;vista.catalogo=datos as never;
    vista.nombre='Empresa compradora';vista.telefono='600000000';vista.direccion='Dirección';
    vista.enviar();
    expect(destino).toBe(4);expect(avisos).toBe(1);expect(vista.confirmando).toBe(false);
  });

  it('quitar un servicio no resta unidades a un producto con el mismo identificador', () => {
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,{} as never,{} as never,{} as never));
    const producto={id:1,tipo:'PRODUCTO'} as const;
    const servicio={id:1,tipo:'SERVICIO'} as const;
    vista.agregar(producto as never);vista.agregar(servicio as never);vista.quitar(servicio as never);
    expect(vista.cantidad(1,'PRODUCTO')).toBe(1);expect(vista.cantidad(1,'SERVICIO')).toBe(0);
  });

  it('reintenta Bizum con la misma clave y sin enviar un pedido normal', () => {
    const claves:string[]=[];let pedidosNormales=0;
    TestBed.overrideProvider(PagoBizumService,{useValue:{iniciar:(_token:string,clave:string)=>{claves.push(clave);return throwError(()=>({status:503}));}}});
    const api={pedir:()=>{pedidosNormales++;return of({});}};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico({} as never,api as never,{error:()=>{}} as never,{} as never));
    vista.token='catalogo-publico';vista.catalogo={modalidad:'DOMICILIO'} as never;vista.pagoCargado=true;vista.bizumDisponible=true;vista.pagarBizum=true;
    vista.nombre='Cliente';vista.telefono='600000000';vista.direccion='Calle de prueba';
    vista.enviar();vista.enviar();
    expect(claves).toHaveLength(2);expect(claves[0]).toBe(claves[1]);expect(pedidosNormales).toBe(0);
  });

  it('atribuye los pedidos del empleado mediante el endpoint autenticado',()=>{
    let propios=0,publicos=0;
    const api={pedirEmpleado:()=>{propios++;return throwError(()=>({status:409}));},pedir:()=>{publicos++;return of({});}};
    const ruta={snapshot:{data:{registroEmpleado:true}}};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico(ruta as never,api as never,{error:()=>{}} as never,{} as never));
    vista.token='catalogo-empresa';vista.catalogo={modalidad:'DOMICILIO'} as never;vista.pagoCargado=true;
    vista.nombre='Cliente';vista.telefono='600000000';vista.direccion='Calle de prueba';
    vista.enviar();
    expect(propios).toBe(1);expect(publicos).toBe(0);
  });

  it('usa también el inicio autenticado cuando el empleado paga con Bizum',()=>{
    let propios=0,publicos=0;
    TestBed.overrideProvider(PagoBizumService,{useValue:{iniciarEmpleado:()=>{propios++;return throwError(()=>({status:503}));},iniciar:()=>{publicos++;return of({});}}});
    const ruta={snapshot:{data:{registroEmpleado:true}}};
    const vista=TestBed.runInInjectionContext(()=>new CatalogoPublico(ruta as never,{} as never,{error:()=>{}} as never,{} as never));
    vista.token='catalogo-empresa';vista.catalogo={modalidad:'DOMICILIO'} as never;vista.pagoCargado=true;vista.bizumDisponible=true;vista.pagarBizum=true;
    vista.nombre='Cliente';vista.telefono='600000000';vista.direccion='Calle de prueba';
    vista.enviar();
    expect(propios).toBe(1);expect(publicos).toBe(0);
  });
});
