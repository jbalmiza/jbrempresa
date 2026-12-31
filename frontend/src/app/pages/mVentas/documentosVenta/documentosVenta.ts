import {filtrarDocumentosResumen} from '../../../shared/utils/documentos-resumen.util';
import {AccionesDocumento} from '../../../components/accionesDocumento/accionesDocumento';
import {DocumentoRegistroPdfService} from '../../../services/documento-registro-pdf.service';
import { Observable, finalize } from 'rxjs';
import {BarraAcciones} from '../../../directives/barraAcciones/barraAcciones';
import {avisarAplicacion,confirmarAplicacion,DialogosService} from '../../../core/interaccion/dialogos.service';
import { DatosIdentificacion } from '../../../components/datosIdentificacion/datosIdentificacion';
import { DatosPersonaRelacion } from '../../../components/datosPersonaRelacion/datosPersonaRelacion';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { DocumentoCompraService } from '../../../services/documento-compra.service';
import { DatosMovimiento } from '../../../components/datosMovimiento/datosMovimiento';
import { enfocarPrimerCampoInvalido } from '../../../shared/utils/validacion-formulario.util';
import { Component, inject, ViewChild, ElementRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Sidebar } from '../../../components/sidebar/sidebar';
import { Supbar } from '../../../components/supbar/supbar';
import { Tabla } from '../../../components/tabla/tabla';
import { TablaEdicion } from '../../../components/tablaEdicion/tablaEdicion';
import { SelectorBusqueda } from '../../../components/selectorBusqueda/selectorBusqueda';
import { TablaColumna } from '../../../directives/tablaColumna/tablaColumna';
import { DocumentacionAdjunta } from '../../../components/documentacionAdjunta/documentacionAdjunta';
import { MallaRegistros } from '../../../components/mallaRegistros/mallaRegistros';
import {
  DocumentoVenta,
  DocumentoVentaDetalle,
  DocumentoVentaMovimiento,
} from '../../../interfaces/documento-venta.interface';
import { Persona } from '../../../interfaces/persona.interface';
import { Producto } from '../../../interfaces/producto.interface';
import { Servicio } from '../../../interfaces/servicio.interface';
import { DocumentoVentaService } from '../../../services/documento-venta.service';
import { PersonaService } from '../../../services/persona.service';
import { ProductoService } from '../../../services/producto.service';
import { ServicioService } from '../../../services/servicio.service';
import { MallaService } from '../../../services/malla.service';
import { ComponenteService } from '../../../services/componente.service';
import { Componente } from '../../../interfaces/componente.interface';
@Component({
  selector: 'DocumentosVenta',
  providers: [{provide:DocumentoVentaService,useFactory:()=>inject(ActivatedRoute).snapshot.data['modulo']==='compras'?inject(DocumentoCompraService):new DocumentoVentaService(inject(HttpClient))}],
  standalone: true,
  imports:[
    CommonModule,
    FormsModule,
    Sidebar,
    Supbar,
    Tabla,
    TablaEdicion,
    SelectorBusqueda,
    TablaColumna,
    DocumentacionAdjunta,
    MallaRegistros,
    DatosIdentificacion, DatosMovimiento,
    DatosPersonaRelacion,
  BarraAcciones,AccionesDocumento],
  templateUrl: './documentosVenta.html',
  styleUrl: '../../../styles/estiloGeneral.css',
})
export class DocumentosVenta {
 filtroResumen='';private aperturaResumen:{id:number;empresa:number}|null=null;
 quitarFiltroResumen(){this.filtroResumen='';this.router.navigate([],{relativeTo:this.route,queryParams:{filtro:null,documento:null,empresa:null},queryParamsHandling:'merge',replaceUrl:true});this.consultar();}

 private pdfRegistro=inject(DocumentoRegistroPdfService);
 private componenteService=inject(ComponenteService);
 componentesDestino: Componente[] = [];
 // En Compras las líneas pueden ser componentes; su referencia en el editor se desplaza para no coincidir con productos.
 private static readonly REF_COMPONENTE = 1_000_000_000;
 get documentoImprimible():DocumentoVenta|null {
  if(this.registroEmpleado||this.operacionCompra)return null;
  if(this.vista==='tabla')return this.seleccionado?.dovId?this.seleccionado:null;
  return this.vista==='registro'&&this.modo==='ver'&&this.documento?.dovId?this.documento:null;
 }
 generarPdf=()=>{const d=this.documentoImprimible;if(!d)return Promise.reject(new Error('Seleccione un documento guardado.'));return this.pdfRegistro.generar(structuredClone(d),this.esCompra);};

  tipo: 'PRE' | 'PED' | 'ALB' | 'FAC';
  nombre = '';
  modoGestion = false;
  esCompra = false;
  @ViewChild('formularioDocumento') formularioDocumento?:ElementRef<HTMLElement>;
  @ViewChild('formularioOperacion') formularioOperacion?:ElementRef<HTMLElement>;
  validacionActiva=false;
  guardando=false;
  get camposIdentificacion(){return [{etiqueta:'Id Empresa',valor:this.documento.empId},{etiqueta:this.esCompra?'Id Compra':'Id Venta',valor:this.documento.dovId},...(this.esCompra&&this.modoGestion?[{etiqueta:'Id Histórico',valor:this.movimientoActual?.dvmId||''}]:[])];}
  private ejecutarOperacionCompra(op:Observable<unknown>){if(this.guardando)return;this.guardando=true;op.pipe(finalize(()=>this.guardando=false)).subscribe({next:()=>this.consultar(),error:e=>this.error(e)});}

  movimientoActual:any=null;
  private validarFormulario(operacion=false){this.validacionActiva=true;const el=(operacion?this.formularioOperacion:this.formularioDocumento)?.nativeElement;if(el?.querySelector('input.ng-invalid, select.ng-invalid, input:invalid, select:invalid, [aria-invalid="true"]')){enfocarPrimerCampoInvalido(el);avisarAplicacion('Revise los campos obligatorios y sus valores.');return false;}return true;}

  operacionCompra: ''|'recepcion'|'factura'|'cambios' = '';
  recepcionLineas: any[] = [];
  albaranesFactura: any[] = [];
  propuestaCompra: any = null;
  fechaOperacion = new Date().toISOString().slice(0,10);
  numeroProveedorOperacion = '';
  get apiCompras(){return this.service as DocumentoCompraService;}

  readonly registroEmpleado: boolean;
  vista: 'tabla' | 'registro' | 'adjuntos' | 'historico' | 'malla' = 'tabla';
  modo: 'insertar' | 'modificar' | 'ver' = 'insertar';
  datos: DocumentoVenta[] = [];
  datosHistorico: DocumentoVentaMovimiento[] = [];
  seleccionado: DocumentoVenta | null = null;
  documento!: DocumentoVenta;
  personas: Persona[] = [];
  productos: Producto[] = [];
  servicios: Servicio[] = [];
  conceptos: any[] = [];
  tipoFacturaPorDefecto: 'NORMAL' | 'SIMPLIFICADA' = 'NORMAL';
  albaranesHabilitados = false;
  requerirClaveModificacionCadena = false;
  propagarCadena = false;
  claveModificacionCadena = '';
  columnas = [
    'empId',
    'dovId',
    'dovNum',
    'personaNomCom',
    'dovFec',
    'dovEst',
    'dovOri',
    'dovMod',
    'dovUbi',
    'dovIdOri',
    'dovIdRai',
    'dovImpSub',
    'dovImpDes',
    'dovImpIva',
    'dovImpTot',
    'dovUsuMov',
    'dovFecMov',
  ];
  titulos: any = {
    empId: 'Empresa',
    dovId: 'Id',
    dovNum: 'Número',
    personaNomCom: 'Persona',
    dovFec: 'Fecha',
    dovEst: 'Estado',
    dovPag: 'Pagado',
    dovOri: 'Origen',
    dovMod: 'Modalidad',
    dovUbi: 'Ubicación',
    dovIdOri: 'Documento Origen',
    dovIdRai: 'Cadena',
    dovImpSub: 'Subtotal',
    dovImpDes: 'Descuento',
    dovImpIva: 'IVA',
    dovImpTot: 'Total',
    dovUsuMov: 'Usuario',
    dovFecMov: 'Fecha Movimiento',
  };
  columnasDetalle = [
    'dvdTipLin',
    'referencia',
    'dvdNom',
    'dvdObs',
    'dvdCan',
    'dvdPre',
    'dvdDes',
    'dvdIva',
    'dvdImp',
    'dvdDurTot',
    'accion',
  ];
  titulosDetalle: any = {
    dvdTipLin: 'Tipo',
    referencia: 'Producto / Servicio',
    dvdNom: 'Descripción',
    dvdObs: 'Observaciones',
    dvdCan: 'Cantidad',
    dvdPre: 'Precio',
    dvdDes: '% Descuento',
    dvdIva: '% IVA',
    dvdImp: 'Importe',
    dvdDurTot: 'Duración',
    accion: 'Acción',
  };
  columnasHistorico = ['dvmId','dovNum','dvmTipMov','dvmCauMov','dovEst','dovImpTot','dvmUsuMov','dvmFecMov'];
  titulosHistorico: any = {dvmId:'Movimiento',dovNum:'Número',dvmTipMov:'Tipo movimiento',dvmCauMov:'Causa',dovEst:'Estado',dovImpTot:'Total',dvmUsuMov:'Usuario',dvmFecMov:'Fecha'};
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private service: DocumentoVentaService,
    private personaService: PersonaService,
    private productoService: ProductoService,
    private servicioService: ServicioService,
    private mallaService: MallaService,
    private dialogos: DialogosService,
  ) {
    this.esCompra = this.route.snapshot.data['modulo']==='compras';
    this.tipo = this.route.snapshot.data['tipo'];
    if(!this.esCompra)this.columnas.splice(this.columnas.indexOf('dovEst') + 1, 0, 'dovPag');
    if(this.esCompra){this.columnas.push('importePagado','importePendiente');Object.assign(this.titulos,{importePagado:'Importe pagado',importePendiente:'Importe pendiente'});}
    if(this.esCompra){this.columnas=this.columnas.filter(c=>!['dovOri','dovMod','dovUbi'].includes(c));this.columnas.push('numeroProveedor','proveedorEmpresaId','pedidoVentaId','pedidoVentaNumero','albaranes','dovObs','dovAct','version');Object.assign(this.titulos,{personaNomCom:'Proveedor',numeroProveedor:'Número proveedor',proveedorEmpresaId:'Empresa proveedora',pedidoVentaId:'Id Pedido del proveedor',pedidoVentaNumero:'Pedido del proveedor',version:'Versión',albaranes:'Albaranes incluidos',dovObs:'Observaciones',dovAct:'Activo'});this.columnasDetalle=this.columnasDetalle.filter(c=>c!=='dvdDurTot');}

    this.registroEmpleado = this.route.snapshot.data['registroEmpleado'] === true;
    this.modoGestion = this.route.snapshot.data['modoGestion'] === true;
    this.nombre = { PRE: 'PRESUPUESTOS', PED: 'PEDIDOS', ALB: 'ALBARANES', FAC: 'FACTURAS' }[
      this.tipo
    ];
    this.documento = this.vacio();
    if (!this.esCompra && this.tipo === 'FAC') {
      this.columnas.splice(6, 0, 'dovTipFac');
      this.titulos.dovTipFac = 'Tipo factura';
      this.columnasHistorico.splice(4, 0, 'dovTipFac');
      this.titulosHistorico.dovTipFac = 'Tipo factura';
    }
    if (!this.esCompra && this.tipo === 'PED') {
      this.columnas.splice(5, 0, 'dovPlanIni', 'dovPlanFin');
      this.titulos.dovPlanIni = 'Preparación desde';
      this.titulos.dovPlanFin = 'Preparación hasta';
    }
    this.service.configuracion().subscribe({next: c => {
      this.tipoFacturaPorDefecto = c.tipoFacturaAutomatica;
      this.albaranesHabilitados = c.mostrarAlbaranes;
      this.requerirClaveModificacionCadena = c.requerirClaveModificacionCadena;
      if (this.tipo === 'FAC' && !this.documento.dovId) this.documento.dovTipFac = c.tipoFacturaAutomatica;
    }, error: e => this.error(e)});
    this.cargarAuxiliares();
    const parametros=this.route.snapshot.queryParamMap;
    const desdeResumen=parametros?.get('resumen')==='1';
    if(desdeResumen){
      const filtro=parametros.get('filtro');this.filtroResumen=filtro==='activos'||filtro==='pendientes'&&this.tipo==='PED'?filtro:'';
      const id=Number(parametros.get('documento')),empresa=Number(parametros.get('empresa'));
      if(Number.isSafeInteger(id)&&id>0&&Number.isSafeInteger(empresa)&&empresa>0)this.aperturaResumen={id,empresa};
      this.consultar();
    }
    if (this.registroEmpleado&&!desdeResumen) this.consultar();
    if (!desdeResumen && !this.esCompra && !this.registroEmpleado && this.modoGestion && this.tipo === 'PED') {
      this.consultar();
      this.malla();
    }
  }
  consultar() {
    this.operacionCompra='';this.validacionActiva=false;
    if (this.vista === 'malla') {
      this.vista = 'tabla';
      this.seleccionado = null;
      this.datos = [];
      return;
    }
    this.vista = 'tabla';
    this.seleccionado = null;
    this.service
      .consultar(this.tipo, this.modoGestion)
      .subscribe({next:r=>{
        this.datos=filtrarDocumentosResumen(this.enriquecerPersonas(r),this.filtroResumen);
        const abrir=this.aperturaResumen;this.aperturaResumen=null;
        if(abrir){this.seleccionado=this.datos.find(d=>d.dovId===abrir.id&&d.empId===abrir.empresa)||null;if(this.seleccionado)this.ver();else this.dialogos.avisar('El documento ya no está disponible en esta consulta.');}
      },error:e=>{this.aperturaResumen=null;this.error(e);}});
  }
  malla() { if(this.registroEmpleado)return;this.vista = 'malla'; this.seleccionado = null; }
  obtenerMallas = () => this.mallaService.obtenerMallas();
  obtenerPedidos = () => this.service.consultar('PED', true);
  formatearPedidoMalla = (pedido: DocumentoVenta) => `${pedido.dovNum} · ${pedido.personaNomCom || this.nombrePersona(pedido.perId)} · ${pedido.dovEst}`;
  abrirPedidoDesdeMalla(registro: any) {
    this.seleccionado = this.datos.find(d => Number(d.dovId) === Number(registro.malRefId)) || null;
    if (this.seleccionado) this.ver();
  }
  insertar() {
    if(this.registroEmpleado){this.router.navigate(['/empleados/catalogo']);return;}
    this.modo = 'insertar';
    this.documento = this.vacio();
    this.vista = 'registro';
  }
  ver() {
    if (!this.seleccionado) return;
    this.modo = 'ver';
    this.cargarDocumentoSeleccionado();
  }
  async modificar() {
    if (!this.seleccionado || this.seleccionado.dovEst === 'CONVERTIDO') return;
    this.propagarCadena = false;
    this.claveModificacionCadena = '';
    if (!this.esCompra && this.tipo === 'PED') {
      const documentos = this.albaranesHabilitados ? 'el albarán, si existe, y la factura' : 'la factura';
      const confirmado = await confirmarAplicacion(`El pedido y ${documentos} se modificarán conjuntamente. ¿Desea continuar?`);
      if (!confirmado) {
        avisarAplicacion('No se puede modificar el pedido sin modificar los documentos asociados.');
        return;
      }
      if (this.requerirClaveModificacionCadena) {
        const clave = await this.dialogos.solicitarTexto('Introduzca la clave definida por el jefe para modificar la cadena documental.','Clave de modificación','password');
        if (clave === null) return;
        this.claveModificacionCadena = clave;
      }
      this.propagarCadena = true;
    }
    this.modo = 'modificar';
    this.cargarDocumentoSeleccionado();
  }
  convertirFacturaNormal() {
    if (!this.seleccionado || this.seleccionado.dovTipFac !== 'SIMPLIFICADA') return;
    this.modo = 'modificar';
    this.cargarDocumentoSeleccionado();
    this.documento.dovTipFac = 'NORMAL';
    this.documento.dovEst = 'BORRADOR';
  }
  private cargarDocumentoSeleccionado() {
    if (!this.seleccionado) return;
    this.documento = {
      ...this.seleccionado,
      detalles: (this.seleccionado.detalles || []).map((l) => ({
        ...l,
        referencia: l.dvdTipLin === 'S' ? -(l.serId || 0) : l.dvdTipLin === 'C' ? DocumentosVenta.REF_COMPONENTE + (l.cmpId || 0) : l.proId || 0,
      })),
    };
    this.vista = 'registro';
    this.movimientoActual=null;
    if(this.esCompra&&this.modoGestion)this.service.historico(this.tipo,this.documento.dovId).subscribe({next:r=>this.movimientoActual=r[0],error:e=>this.error(e)});
  }
  guardar() {
    if(!this.validarFormulario())return;
    if (!this.documento.perId || !this.documento.detalles.length) {
      avisarAplicacion((this.esCompra?'Proveedor':'Cliente')+' y al menos una línea son obligatorios.');
      return;
    }
    if (this.documento.detalles.some((linea) => !linea.dvdTipLin || (!linea.proId && !linea.serId && !linea.cmpId))) {
      avisarAplicacion('Seleccione un producto o servicio en todas las líneas.');
      return;
    }
    if(this.esCompra && this.tipo==='FAC' && !this.documento.numeroProveedor?.trim()){avisarAplicacion('El número de factura del proveedor es obligatorio.');return;}
    const op =
      this.modo === 'insertar'
        ? this.service.guardar(this.tipo, this.documento)
        : this.service.actualizar(this.tipo, this.documento, this.propagarCadena, this.claveModificacionCadena);
    op.subscribe({ next: () => this.consultar(), error: (e) => this.error(e) });
  }
  async eliminar() {
    if (!this.seleccionado || this.modoGestion || this.vista !== 'tabla') return;
    const id = this.seleccionado.dovId;
    const opcion = this.registroEmpleado ? 'cadena' : await this.dialogos.solicitarOpcion('¿Qué desea eliminar?', [
      {valor: 'documento', etiqueta: 'Solo este documento'},
      {valor: 'cadena', etiqueta: 'Toda la cadena documental'},
    ]);
    if (!opcion) return;
    const mensaje = opcion === 'documento'
      ? '¿Eliminar únicamente este documento?'
      : '¿Eliminar toda la cadena documental relacionada?';
    if (!await this.dialogos.confirmar(mensaje, true)) return;
    const operacion = opcion === 'documento'
      ? this.service.eliminar(this.tipo, id)
      : this.service.eliminarCompleto(this.tipo, id);
    operacion.subscribe({ next: () => this.consultar(), error: (e) => this.error(e) });
  }
  async baja() {
    if (!this.seleccionado || !this.seleccionado.dovAct || !await confirmarAplicacion('¿Dar de baja el documento seleccionado?',true)) return;
    this.service.baja(this.tipo, this.seleccionado.dovId).subscribe({next:()=>this.consultar(),error:e=>this.error(e)});
  }
  async reactivar() {
    if (!this.seleccionado || this.seleccionado.dovAct || !await confirmarAplicacion('¿Reactivar el documento seleccionado?')) return;
    this.service.reactivar(this.tipo, this.seleccionado.dovId).subscribe({next:()=>this.consultar(),error:e=>this.error(e)});
  }
  adjuntos() { if (this.seleccionado) this.vista = 'adjuntos'; }
  historico() {
    if (!this.seleccionado) return;
    this.service.historico(this.tipo,this.seleccionado.dovId).subscribe({next:r=>{this.datosHistorico=r;this.vista='historico';},error:e=>this.error(e)});
  }
  async convertir() {
    if (
      !this.seleccionado ||
      !await confirmarAplicacion(`¿Convertir este ${this.nombre.toLowerCase().slice(0, -1)} al siguiente documento?`)
    )
      return;
    this.service.convertir(this.tipo, this.seleccionado.dovId).subscribe({
      next: (d) => {
        avisarAplicacion(`Documento ${d.dovNum} creado correctamente.`);
        this.consultar();
      },
      error: (e) => this.error(e),
    });
  }
  insertarLinea() {
    this.documento.detalles.push({
      dvdId: 0,
      dovId: 0,
      dvdTipLin: '',
      proId: null,
      serId: null,
      dvdNom: '',
      dvdCan: 1,
      dvdPre: 0,
      dvdDes: 0,
      dvdIva: 0,
      dvdImp: 0,
      dvdDurUni: 0,
      dvdDurTot: 0,
      referencia: 0,
    });
  }
  eliminarLinea(i: number) {
    this.documento.detalles.splice(i, 1);
    this.totales();
  }
  seleccionarConcepto(l: DocumentoVentaDetalle, ref: number) {
    const c = this.conceptos.find((x) => x.ref === ref);
    if (!c) return;
    l.referencia = ref;
    l.dvdTipLin = c.tipo;
    l.proId = c.tipo === 'P' ? c.id : null;
    l.serId = c.tipo === 'S' ? c.id : null;
    l.cmpId = c.tipo === 'C' ? c.id : null;
    l.dvdNom = c.nombre;
    l.dvdPre = c.precio;
    l.dvdDes = c.descuento;
    l.dvdIva = c.iva;
    l.dvdDurUni = c.duracion;
    // Un artículo nuevo parte de su receta completa y sin tamaño elegido.
    l.dvdTam = null;
    l.dvdCmpSel = null;
    this.linea(l);
  }
  linea(l: DocumentoVentaDetalle) {
    const base = (l.dvdCan || 0) * (l.dvdPre || 0);
    const descuento = (base * (l.dvdDes || 0)) / 100;
    const neto = base - descuento;
    l.dvdImp = this.redondear(neto + (neto * (l.dvdIva || 0)) / 100);
    l.dvdDurTot = (l.dvdCan || 0) * (l.dvdDurUni || 0);
    this.totales();
  }
  volver() {
    this.router.navigate([this.registroEmpleado ? '/empleados' : this.esCompra ? '/compras' : '/ventas']);
  }
  private totales() {
    let sub = 0,
      des = 0,
      iva = 0,
      total = 0;
    for (const l of this.documento.detalles) {
      const base = l.dvdCan * l.dvdPre;
      const d = (base * l.dvdDes) / 100;
      const n = base - d;
      const i = (n * l.dvdIva) / 100;
      sub += base;
      des += d;
      iva += i;
      total += n + i;
    }
    Object.assign(this.documento, {
      dovImpSub: this.redondear(sub),
      dovImpDes: this.redondear(des),
      dovImpIva: this.redondear(iva),
      dovImpTot: this.redondear(total),
    });
  }
  private cargarAuxiliares() {
    this.personaService.obtenerPersonas().subscribe({next:(r) => {this.personas = r.filter((p: Persona) => p.perTipMov !== 'B');this.datos=this.enriquecerPersonas(this.datos);},error:(e)=>this.error(e)});
    this.productoService.obtenerProductos().subscribe({next:(r) => {
      this.productos = r;
      this.construirConceptos();
    },error:(e)=>this.error(e)});
    if (this.esCompra) this.componenteService.listar().subscribe({next:(r) => {
      this.componentesDestino = r.filter((c) => c.cmpTipMov !== 'B');
      this.construirConceptos();
    },error:(e)=>this.error(e)});
    this.servicioService.consultar().subscribe({next:(r) => {
      this.servicios = r;
      this.construirConceptos();
    },error:(e)=>this.error(e)});
  }
  private construirConceptos() {
    this.conceptos = [
      ...this.productos
        .filter((p) => p.proTipMov !== 'B')
        .map((p) => ({
          ref: p.proId,
          tipo: 'P',
          id: p.proId,
          etiqueta: `Producto · ${p.proNom}`,
          nombre: p.proNom,
          precio: (this.esCompra ? p.proPreCom : p.proPreVen) || 0,
          descuento: this.esCompra ? 0 : p.proPreDes || 0,
          iva: (this.esCompra ? p.proIvaCom : p.proPreIva) || 0,
          duracion: p.proDurMin || 0,
        })),
      ...this.servicios
        .filter((s) => s.serTipMov !== 'B')
        .map((s) => ({
          ref: -s.serId,
          tipo: 'S',
          id: s.serId,
          etiqueta: `Servicio · ${s.serNom}`,
          nombre: s.serNom,
          precio: this.esCompra ? 0 : s.serPreVen || 0,
          descuento: s.serPreDes || 0,
          iva: s.serPreIva || 0,
          duracion: s.serDurMin,
        })),
      ...(this.esCompra ? this.componentesDestino : []).map((c) => ({
        ref: DocumentosVenta.REF_COMPONENTE + c.cmpId,
        tipo: 'C',
        id: c.cmpId,
        etiqueta: `Componente · ${c.cmpNom}${c.cmpUniMed ? ' (' + c.cmpUniMed + ')' : ''}`,
        nombre: c.cmpNom,
        precio: 0,
        descuento: 0,
        iva: c.cmpIva || 0,
        duracion: 0,
      })),
    ];
  }
  private vacio(): DocumentoVenta {
    return {
      dovId: 0,
      empId: Number(localStorage.getItem('empresaId')) || 0,
      dovTip: this.tipo,
      dovNum: '',
      perId: 0,
      dovFec: new Date().toISOString().slice(0, 10),
      dovPlanIni: null,
      dovPlanFin: null,
      dovEst: !this.esCompra && this.tipo === 'PED' ? 'EMITIDO' : 'BORRADOR',
      dovPag: false,
      dovTipFac: this.tipo === 'FAC' ? this.tipoFacturaPorDefecto : null,
      dovIdOri: null,
      dovIdRai: null,
      dovUbi: '',
      dovOri: 'INTERNO',
      dovMod: 'EN_POSICION',
      dovDirEnv: '',
      dovFilMal: null,
      dovColMal: null,
      dovImpSub: 0,
      dovImpDes: 0,
      dovImpIva: 0,
      dovImpTot: 0,
      dovObs: '',
      dovUsuMov: localStorage.getItem('usuario') || '',
      dovFecMov: '',
      dovAct: true,
      detalles: [],
    };
  }
  seleccionarPersona(id: number) {
    this.documento.perId = id;
  }
  private nombrePersona(id: number): string { return this.personas.find(p => Number(p.perId) === Number(id))?.perNomCom || ''; }
  private enriquecerPersonas(documentos: DocumentoVenta[]): DocumentoVenta[] { return documentos.map(documento => ({...documento, personaNomCom: documento.personaNomCom || this.nombrePersona(documento.perId)})); }
  prepararRecepcion(){
    if(!this.seleccionado)return;const d=this.seleccionado;
    this.componenteService.listar().subscribe({next:c=>this.componentesDestino=c.filter(x=>x.cmpTipMov!=='B'),error:e=>this.error(e)});
    this.apiCompras.recibidas(d.dovId).subscribe({next:r=>{this.recepcionLineas=d.detalles.map(l=>({...l,pendiente:l.dvdCan-(r[l.dvdId]||0),cantidad:0,destinoStock:!d.proveedorEmpresaId&&l.proId?'P:'+l.proId:null}));this.numeroProveedorOperacion='';this.operacionCompra='recepcion';},error:e=>this.error(e)});
  }
  // El destino de stock de una línea recibida se codifica como 'P:<producto>' o 'C:<componente>'.
  private destino(valor:string|null,clase:'P'|'C'):number|null{return valor?.startsWith(clase+':')?Number(valor.slice(2)):null;}
  guardarRecepcion(){
    if(!this.validarFormulario(true))return;
    if(!this.seleccionado)return;const lineas=this.recepcionLineas.filter(l=>l.cantidad>0).map(l=>({lineaId:l.dvdId,cantidad:l.cantidad,productoDestinoId:this.destino(l.destinoStock,'P'),componenteDestinoId:this.destino(l.destinoStock,'C')}));
    if(!lineas.length){avisarAplicacion('Indique al menos una cantidad recibida.');return;}
    this.ejecutarOperacionCompra(this.apiCompras.recibir(this.seleccionado.dovId,{fecha:this.fechaOperacion,numeroProveedor:this.numeroProveedorOperacion,lineas}));
  }
  prepararFacturaCompra(){
    this.apiCompras.consultar('ALB').subscribe({next:r=>{this.albaranesFactura=r.filter(a=>a.dovEst!=='FACTURADO').map(a=>({...a,incluir:false}));this.numeroProveedorOperacion='';this.operacionCompra='factura';},error:e=>this.error(e)});
  }
  guardarFacturaCompra(){
    if(!this.validarFormulario(true))return;
    const albaranes=this.albaranesFactura.filter(a=>a.incluir).map(a=>a.dovId);
    if(!this.numeroProveedorOperacion.trim()||!albaranes.length){avisarAplicacion('Número de factura y al menos un albarán son obligatorios.');return;}
    this.ejecutarOperacionCompra(this.apiCompras.facturar({fecha:this.fechaOperacion,numeroProveedor:this.numeroProveedorOperacion,albaranes}));
  }
  revisarCambiosCompra(){if(this.seleccionado)this.apiCompras.cambios(this.seleccionado.dovId).subscribe({next:r=>{if(!r.pendientes){avisarAplicacion('No hay cambios pendientes del proveedor.');return;}this.propuestaCompra=r;this.operacionCompra='cambios';},error:e=>this.error(e)});}
  async aceptarCambiosCompra(){if(!this.seleccionado||!await confirmarAplicacion('¿Aceptar las cantidades y los precios propuestos por el proveedor?'))return;this.ejecutarOperacionCompra(this.apiCompras.aceptar(this.seleccionado.dovId,this.propuestaCompra.revision));}
  importe(valor: number): string {
    return this.redondear(valor || 0).toFixed(2);
  }
  private redondear(valor: number): number {
    return Math.round((valor + Number.EPSILON) * 100) / 100;
  }
  private error(e: any) {
    console.error(e);
    avisarAplicacion(e?.error?.detail || e?.error?.message || 'No se pudo completar la operación.');
  }
}
