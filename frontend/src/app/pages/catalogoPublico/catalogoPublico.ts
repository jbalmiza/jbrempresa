import { inject } from '@angular/core';
import { avisarCamposObligatorios } from '../../shared/utils/validacion-formulario.util';
import { PagoBizumService } from '../../services/pago-bizum.service';
import { TamanoPrecio } from '../../shared/utils/tamanos-producto.util';
import { ImagenHttp } from '../../directives/imagenHttp/imagenHttp';
import { DialogosService } from '../../core/interaccion/dialogos.service';
import { Subscription } from 'rxjs';
import { CommonModule } from '@angular/common';
import { Component, OnInit, OnChanges, OnDestroy, Input, Output, EventEmitter } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogoComponente, CatalogoProducto, CatalogoPromocion, CatalogoPublico as CatalogoDatos, CatalogoService } from '../../services/catalogo.service';
import { AvisosVentana } from '../../components/avisosVentana/avisosVentana';
import { abrirManualUso } from '../../shared/utils/manual-uso-navigation.util';

interface LineaCesta { producto:CatalogoProducto; tamano:TamanoPrecio|null; cantidad:number; observaciones:string; componentes:number[]; resumenComponentes:string; }
@Component({selector:'catalogo-publico',standalone:true,imports:[CommonModule,FormsModule,ImagenHttp,AvisosVentana],templateUrl:'./catalogoPublico.html',styleUrl:'./catalogoPublico.css'})
export class CatalogoPublico implements OnInit, OnChanges, OnDestroy {
  mostrarObligatorios = false;
  readonly CATEGORIA_PROMOCIONES='__PROMOCIONES__';
  @Input() proveedorId=0;
  @Output() cerrado=new EventEmitter<void>();
  private carga?:Subscription;
  private pedido?:Subscription;
  ngOnChanges(){if(this.proveedorId)this.cargarProveedor();}
  ngOnDestroy(){this.carga?.unsubscribe();this.pedido?.unsubscribe();}
  private cargarProveedor(){
    this.carga?.unsubscribe();this.pedido?.unsubscribe();
    this.catalogo=null;this.cesta=[];this.cestaAbierta=false;this.confirmacion=null;this.confirmando=false;this.error='';this.cargando=true;this.avisosOcultos.clear();
    this.carga=this.service.proveedor(this.proveedorId).subscribe({next:c=>{this.catalogo=c;this.categoria=this.categorias[0]||'';this.cargando=false;},error:e=>this.mostrarError(e)});
  }
  token=''; modoMovil=false; catalogoSesion=false; catalogo:CatalogoDatos|null=null; cargando=true; error=''; categoria=''; cesta:LineaCesta[]=[]; cestaAbierta=false; confirmando=false;
  documentacionAbierta=false;
  get esRegistroEmpleado(){return this.route.snapshot?.data?.['registroEmpleado']===true;}
  abrirManual(){abrirManualUso(this.router,{modulo:this.router.url.startsWith('/empleados')?'empleados':'clientes'});}
  avisosOcultos=new Set<object>();
  productoAlergenos:CatalogoProducto|null=null;
  lineaPersonalizada:LineaCesta|null=null;componentesTemporales=new Set<number>();buscarComponente='';
  private pagosBizum=inject(PagoBizumService);
  bizumDisponible=false;bizumObligatorio=false;pagarBizum=false;pagoCargado=false;
  private intentoBizum:{clave:string;contenido:string}|null=null;
  nombre='';telefono='';correo='';direccion='';observaciones='';confirmacion:any=null;
  constructor(private route:ActivatedRoute,public service:CatalogoService,private dialogos:DialogosService,private router:Router){}
  ngOnInit(){
    this.catalogoSesion=!!this.route.snapshot.data['catalogoSesion'];
    this.token=this.route.snapshot.paramMap.get('token')||'';
    this.modoMovil=this.route.snapshot.queryParamMap.get('vista')==='movil'||window.matchMedia('(max-width: 430px)').matches;
    if(this.proveedorId)return;
    if(this.token){this.cargarCatalogo();return;}
    if(this.route.snapshot.data['catalogoSesion']){
      this.service.configuracion().subscribe({
        next:c=>{this.token=c.alias||c.tokenGeneral;this.cargarCatalogo();},
        error:e=>this.mostrarError(e)
      });
      return;
    }
    this.error='El catálogo no está disponible.';this.cargando=false;
  }
  private cargarCatalogo(){this.pagosBizum.disponibilidad(this.token).subscribe({next:p=>{this.bizumDisponible=p.disponible;this.bizumObligatorio=p.obligatorio;this.pagarBizum=p.obligatorio;this.pagoCargado=true;},error:e=>{this.dialogos.error(e,'No se pudo consultar la disponibilidad del pago.');}});this.service.publico(this.token).subscribe({next:c=>{this.catalogo=c;this.categoria=this.categorias[0]||'';this.cargando=false;},error:e=>this.mostrarError(e)});}
  private mostrarError(e:any){this.error=e.error?.detail||e.error?.message||'El catálogo no está disponible.';this.cargando=false;this.dialogos.error(e);}
  get categorias(){
    const conceptos=this.catalogo?.productos||[];
    const productos=conceptos.filter(p=>p.tipo==='PRODUCTO').map(p=>p.categoria);
    const servicios=conceptos.filter(p=>p.tipo==='SERVICIO').map(p=>p.categoria);
    return [...new Set(productos),...(this.catalogo?.promociones?.length?[this.CATEGORIA_PROMOCIONES]:[]),...new Set(servicios)];
  }
  get productos(){return (this.catalogo?.productos||[]).filter(p=>p.categoria===this.categoria);}
  get promociones(){return this.catalogo?.promociones||[];}
  etiquetaCategoria(categoria:string){return categoria===this.CATEGORIA_PROMOCIONES?'Promociones':categoria;}
  textoPromocion(p:CatalogoPromocion){const valor=Number(p.valor||0);switch(p.tipo){case'PRECIO_FIJO':return `${p.cantidad} unidades por ${valor.toFixed(2)} €`;case'PORCENTAJE':return `${valor}% de descuento`;case'IMPORTE':return `${valor.toFixed(2)} € de descuento`;case'UNIDADES_GRATIS':return `${valor} unidades gratis`;}}
  get avisosVisibles(){return (this.catalogo?.avisos||[]).filter(a=>!this.avisosOcultos.has(a));}
  cerrarAviso(aviso:object){this.avisosOcultos.add(aviso);}
  verAlergenos(producto:CatalogoProducto,event:Event){event.stopPropagation();this.productoAlergenos=producto;}
  esCategoriaServicio(categoria:string){return categoria!==this.CATEGORIA_PROMOCIONES&&(this.catalogo?.productos||[]).some(p=>p.categoria===categoria&&p.tipo==='SERVICIO');}
  cerrar(){if(this.proveedorId){this.cerrado.emit();return;}const volverA=this.route.snapshot.data['volverA'];if(volverA){this.router.navigate([volverA]);return;}if(window.opener&&!window.opener.closed)window.opener.focus();window.close();}
  cantidad(id:number,tipo?:string){return this.cesta.filter(x=>x.producto.id===id&&(!tipo||x.producto.tipo===tipo)).reduce((n,x)=>n+x.cantidad,0);}
  async agregar(p:CatalogoProducto){
    if(p.agotado)return;
    const opciones=p.tamanos||[];
    let tamano:TamanoPrecio|null=null;
    if(opciones.length){
      const catalogoActual=this.catalogo;
      const elegido=await this.dialogos.solicitarOpcion(p.nombre,opciones.map(t=>({valor:t.codigo,etiqueta:t.nombre+' · '+new Intl.NumberFormat('es-ES',{style:'currency',currency:'EUR'}).format(t.precio)})));
      if(!elegido || this.catalogo!==catalogoActual)return;
      tamano=opciones.find(t=>t.codigo===elegido)||null;
      if(!tamano)return;
    }
    const x=this.cesta.find(l=>l.producto.id===p.id&&l.producto.tipo===p.tipo&&l.tamano?.codigo===tamano?.codigo&&!l.resumenComponentes&&this.mismosComponentes(l.componentes,p.componentes||[]));
    if(x)x.cantidad++;else this.cesta.push({producto:p,tamano,cantidad:1,observaciones:'',componentes:[...(p.componentes||[])],resumenComponentes:''});
  }
  quitar(p:CatalogoProducto){if(p.tamanos?.length){this.cestaAbierta=true;return;}const lineas=this.cesta.filter(l=>l.producto.id===p.id&&l.producto.tipo===p.tipo),x=lineas.find(l=>!l.resumenComponentes&&this.mismosComponentes(l.componentes,p.componentes||[]))||lineas.at(-1);if(x)this.quitarLinea(x);}
  agregarLinea(linea:LineaCesta){linea.cantidad++;}
  quitarLinea(linea:LineaCesta){if(--linea.cantidad<=0)this.cesta=this.cesta.filter(l=>l!==linea);}
  get unidades(){return this.cesta.reduce((n,l)=>n+l.cantidad,0);}
  get subtotalPedido(){return this.cesta.reduce((n,l)=>n+this.precioLinea(l),0);}
  get calculoPromociones(){
    const candidatas=(this.catalogo?.promociones||[]).map(p=>({p,ahorro:this.ahorroPromocion(p)})).filter(x=>x.ahorro>0);
    const noAcumulable=candidatas.filter(x=>!x.p.acumulable).sort((a,b)=>b.ahorro-a.ahorro)[0];
    const acumulables=candidatas.filter(x=>x.p.acumulable),ahorroAcumulable=acumulables.reduce((n,x)=>n+x.ahorro,0);
    const elegidas=noAcumulable&&noAcumulable.ahorro>ahorroAcumulable?[noAcumulable]:acumulables;
    return{ahorro:Math.min(this.cesta.reduce((n,l)=>n+this.precioBaseLinea(l)*l.cantidad,0),elegidas.reduce((n,x)=>n+x.ahorro,0)),nombres:elegidas.map(x=>x.p.nombre)};
  }
  get total(){return Math.max(0,this.subtotalPedido-this.calculoPromociones.ahorro);}
  private ahorroPromocion(p:CatalogoPromocion){
    const unidades:number[]=[];for(const l of this.cesta)if(this.aplicaPromocion(p,l.producto)){const precioUnitario=this.precioBaseLinea(l)+this.suplementoComponentes(l);for(let i=0;i<l.cantidad;i++)unidades.push(precioUnitario);}
    const grupo=Math.max(1,p.cantidad||1),grupos=p.repetible?Math.floor(unidades.length/grupo):Math.min(1,Math.floor(unidades.length/grupo)),usadas=grupos*grupo;if(!usadas)return 0;
    const seleccion=unidades.sort((a,b)=>b-a).slice(0,usadas),suma=seleccion.reduce((n,v)=>n+v,0),valor=Number(p.valor)||0;
    if(p.tipo==='PRECIO_FIJO')return Math.max(0,suma-grupos*valor);
    if(p.tipo==='PORCENTAJE')return suma*Math.min(100,valor)/100;
    if(p.tipo==='IMPORTE')return Math.min(suma,grupos*valor);
    return seleccion.sort((a,b)=>a-b).slice(0,Math.max(0,Math.trunc(valor))*grupos).reduce((n,v)=>n+v,0);
  }
  private aplicaPromocion(p:CatalogoPromocion,producto:CatalogoProducto){if(producto.tipo!=='PRODUCTO')return false;if(p.ambito==='TODOS')return true;if(p.ambito==='TIPOS')return p.tiposProducto.some(t=>t.toLocaleLowerCase()===producto.categoria.toLocaleLowerCase());return p.referencias.split(',').map(x=>Number(x.trim())).includes(producto.id);}
  precioBaseLinea(l:LineaCesta){return Number(l.tamano?.precio??l.producto.precio)||0;}
  precioLinea(l:LineaCesta){return l.cantidad*(this.precioBaseLinea(l)+this.suplementoComponentes(l));}
  suplementoComponentes(l:LineaCesta){return this.componentesAnadidos(l).slice(Math.max(0,l.producto.componentesAdicionalesIncluidos||0)).reduce((n,c)=>n+(Number(c.precioAdicional)||0),0);}
  componentesAnadidos(l:LineaCesta):CatalogoComponente[]{const base=new Set(l.producto.componentes||[]);return this.componentes.filter(c=>l.componentes.includes(c.id)&&!base.has(c.id));}
  componentesEliminados(l:LineaCesta):CatalogoComponente[]{const elegidos=new Set(l.componentes);return this.componentes.filter(c=>(l.producto.componentes||[]).includes(c.id)&&!elegidos.has(c.id));}
  get componentes(){return this.catalogo?.componentes||[];}
  get componentesFiltrados(){const texto=this.buscarComponente.trim().toLocaleLowerCase();return texto?this.componentes.filter(c=>c.nombre.toLocaleLowerCase().includes(texto)):this.componentes;}
  abrirPersonalizacion(l:LineaCesta){this.lineaPersonalizada=l;this.componentesTemporales=new Set(l.componentes);this.buscarComponente='';}
  alternarComponente(id:number){if(this.componentesTemporales.has(id)){this.componentesTemporales.delete(id);return;}const producto=this.lineaPersonalizada?.producto,base=new Set(producto?.componentes||[]),adicionales=[...this.componentesTemporales].filter(x=>!base.has(x)).length,limite=producto?.maxComponentesAdicionales;if(limite!=null&&!base.has(id)&&adicionales>=limite){this.dialogos.avisar(`Este producto permite añadir un máximo de ${limite} componentes.`);return;}this.componentesTemporales.add(id);}
  restablecerComponentes(){if(this.lineaPersonalizada)this.componentesTemporales=new Set(this.lineaPersonalizada.producto.componentes||[]);}
  aplicarComponentes(){if(!this.lineaPersonalizada)return;let linea=this.lineaPersonalizada;const elegidos=[...this.componentesTemporales];if(linea.cantidad>1&&!this.mismosComponentes(linea.componentes,elegidos)){linea.cantidad--;linea={...linea,cantidad:1,componentes:[...linea.componentes]};this.cesta.splice(this.cesta.indexOf(this.lineaPersonalizada)+1,0,linea);}if(linea.resumenComponentes)linea.observaciones=linea.observaciones.replace(linea.resumenComponentes,'').replace(/^\s*[|·]\s*|\s*[|·]\s*$/g,'').trim();linea.componentes=elegidos;const sin=this.componentesEliminados(linea).map(c=>c.nombre),con=this.componentesAnadidos(linea).map(c=>c.nombre);linea.resumenComponentes=[sin.length?'Sin: '+sin.join(', '):'',con.length?'Añadir: '+con.join(', '):''].filter(Boolean).join(' · ');linea.observaciones=[linea.observaciones,linea.resumenComponentes].filter(Boolean).join(' | ');this.lineaPersonalizada=null;}
  private mismosComponentes(a:number[],b:number[]){return a.length===b.length&&a.every(id=>b.includes(id));}
  enviar(){if(this.confirmando)return;if(!this.proveedorId&&(!this.pagoCargado||(this.bizumObligatorio&&!this.bizumDisponible))){this.dialogos.avisar('El pago no está disponible. Inténtalo más tarde.');return;}this.mostrarObligatorios=true;if(!this.nombre.trim()||!this.telefono.trim()||(this.catalogo?.modalidad==='DOMICILIO'&&!this.direccion.trim())){avisarCamposObligatorios();return;}this.mostrarObligatorios=false;this.error='';this.confirmando=true;const entrada={nombre:this.nombre,telefono:this.telefono,correo:this.correo,modalidad:this.catalogo?.modalidad,direccionEnvio:this.direccion,observaciones:this.observaciones,lineas:this.cesta.map(l=>({tipo:l.producto.tipo,productoId:l.producto.id,tamano:l.tamano?.codigo??null,cantidad:l.cantidad,observaciones:l.observaciones,componentes:l.producto.tipo==='PRODUCTO'?l.componentes:[]}))};if(!this.proveedorId&&(this.pagarBizum||this.bizumObligatorio)){
      const contenido=JSON.stringify(entrada);
      if(!this.intentoBizum||this.intentoBizum.contenido!==contenido)this.intentoBizum={clave:crypto.randomUUID(),contenido};
      this.pedido=(this.esRegistroEmpleado?this.pagosBizum.iniciarEmpleado(this.token,this.intentoBizum.clave,entrada):this.pagosBizum.iniciar(this.token,this.intentoBizum.clave,entrada)).subscribe({next:r=>{
        this.confirmando=false;
        try{sessionStorage.setItem('bizumCatalogo:'+r.token,this.token);if(!this.pagosBizum.redirigir(r))this.router.navigate(['/pago/bizum',r.token]);}catch(e){this.dialogos.error(e,'No se pudo abrir el pago. Puedes volver a intentarlo.');}
      },error:e=>{this.confirmando=false;this.dialogos.error(e,'No se pudo iniciar el pago. Reintenta con los mismos datos.');}});return;
    }this.pedido=(this.proveedorId?this.service.pedirProveedor(this.proveedorId,entrada):this.esRegistroEmpleado?this.service.pedirEmpleado(this.token,entrada):this.service.pedir(this.token,entrada)).subscribe({next:r=>{this.confirmacion=r;this.cesta=[];this.confirmando=false;scrollTo({top:0,behavior:'smooth'});},error:e=>{this.dialogos.error(e,'No se pudo enviar el pedido.');this.confirmando=false;}});}
}
