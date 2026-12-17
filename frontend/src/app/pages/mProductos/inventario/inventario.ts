import { CommonModule } from '@angular/common';
import { Component, ElementRef, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Sidebar } from '../../../components/sidebar/sidebar';
import { Supbar } from '../../../components/supbar/supbar';
import { Tabla } from '../../../components/tabla/tabla';
import { DatosIdentificacion } from '../../../components/datosIdentificacion/datosIdentificacion';
import { DatosMovimiento } from '../../../components/datosMovimiento/datosMovimiento';
import { BarraAcciones } from '../../../directives/barraAcciones/barraAcciones';
import { avisarAplicacion, confirmarAplicacion } from '../../../core/interaccion/dialogos.service';
import { enfocarPrimerCampoInvalido } from '../../../shared/utils/validacion-formulario.util';
import { InventarioService } from '../../../services/inventario.service';
import { ArticuloInventario, ClaseInventario, MovimientoInventario } from '../../../interfaces/inventario.interface';

type Conjunto = ClaseInventario | 'MOVIMIENTOS';
type Operacion = 'ENTRADA' | 'SALIDA' | 'RECUENTO';

const CAUSAS: Record<string, string> = {
  STOCK_INICIAL: 'Stock inicial', VENTA: 'Venta', ANULACION_VENTA: 'Anulación o reducción de venta',
  RECEPCION_COMPRA: 'Recepción de compra', REVERSION_COMPRA: 'Reversión de recepción', RECUENTO: 'Recuento',
  COMPRA_SIN_DOCUMENTO: 'Compra sin documento', DEVOLUCION_CLIENTE: 'Devolución de cliente', REGULARIZACION: 'Regularización',
  OTRA_ENTRADA: 'Otra entrada', MERMA: 'Merma', ROTURA: 'Rotura', CADUCIDAD: 'Caducidad', CONSUMO_INTERNO: 'Consumo interno', OTRA_SALIDA: 'Otra salida',
};
const CAUSAS_OPERACION: Record<'ENTRADA' | 'SALIDA', string[]> = {
  ENTRADA: ['COMPRA_SIN_DOCUMENTO', 'DEVOLUCION_CLIENTE', 'REGULARIZACION', 'OTRA_ENTRADA'],
  SALIDA: ['MERMA', 'ROTURA', 'CADUCIDAD', 'CONSUMO_INTERNO', 'REGULARIZACION', 'OTRA_SALIDA'],
};
const NOMBRES: Record<Conjunto, string> = { PRODUCTO: 'PRODUCTOS', COMPONENTE: 'COMPONENTES', MOVIMIENTOS: 'MOVIMIENTOS' };

/** Gestión de Inventario: stock de productos y componentes, sus movimientos y las operaciones de entrada, salida y recuento. */
@Component({
  selector: 'inventario',
  standalone: true,
  imports: [CommonModule, FormsModule, Sidebar, Supbar, Tabla, DatosIdentificacion, DatosMovimiento, BarraAcciones],
  templateUrl: './inventario.html',
  styleUrl: '../../../styles/estiloGeneral.css',
})
export class Inventario {
  @ViewChild('formularioInventario') formulario?: ElementRef<HTMLElement>;

  conjunto: Conjunto = 'PRODUCTO';
  vista: 'tabla' | 'formulario' | 'historico' = 'tabla';
  operacion: Operacion | null = null;
  articulos: any[] = [];
  movimientos: any[] = [];
  historicoArticulo: any[] = [];
  seleccionado: ArticuloInventario | null = null;
  cantidad: number | null = null;
  causa = '';
  observaciones = '';
  mostrarObligatorios = false;
  usuario = localStorage.getItem('usuario') || '';

  columnasArticulos = ['empId', 'clase', 'artId', 'artIdHis', 'nombre', 'tipo', 'categoria', 'unidad', 'ubicacion',
    'stockActual', 'stockMinimo', 'estadoDes', 'tipMov', 'cauMov', 'usuMov', 'fecMov', 'act'];
  titulosArticulos = { empId: 'Id Empresa', clase: 'Clase', artId: 'Id Artículo', artIdHis: 'Id Histórico', nombre: 'Nombre', tipo: 'Tipo',
    categoria: 'Categoría', unidad: 'Unidad Medida', ubicacion: 'Ubicación', stockActual: 'Stock Actual', stockMinimo: 'Stock Mínimo',
    estadoDes: 'Estado', tipMov: 'Tipo Movimiento', cauMov: 'Causa Movimiento', usuMov: 'Usuario', fecMov: 'Fecha', act: 'Activo' };
  columnasMovimientos = ['empId', 'mviId', 'mviFecMov', 'claseDes', 'mviArtId', 'mviArtNom', 'mviTip', 'mviCau', 'causaDes', 'mviCan',
    'mviStoAnt', 'mviStoPos', 'mviDocTip', 'mviDocId', 'mviDocNum', 'mviObs', 'mviUsuMov'];
  titulosMovimientos = { empId: 'Id Empresa', mviId: 'Id Movimiento', mviFecMov: 'Fecha', claseDes: 'Clase', mviArtId: 'Id Artículo',
    mviArtNom: 'Artículo', mviTip: 'Tipo', mviCau: 'Código causa', causaDes: 'Causa', mviCan: 'Cantidad', mviStoAnt: 'Stock anterior',
    mviStoPos: 'Stock posterior', mviDocTip: 'Tipo documento', mviDocId: 'Id Documento', mviDocNum: 'Documento', mviObs: 'Observaciones', mviUsuMov: 'Usuario' };

  constructor(private api: InventarioService, private router: Router) {}

  get esMovimientos(): boolean { return this.conjunto === 'MOVIMIENTOS'; }
  get claseActual(): ClaseInventario { return this.conjunto === 'COMPONENTE' ? 'COMPONENTE' : 'PRODUCTO'; }
  get etiquetaArticulo(): string { return this.seleccionado?.clase === 'COMPONENTE' ? 'Componente' : 'Producto'; }
  get tituloTabla(): string { return this.esMovimientos ? 'MOVIMIENTOS DE INVENTARIO' : `TABLA DE GESTIÓN DE INVENTARIO DE ${NOMBRES[this.conjunto]}`; }
  get siguienteConjunto(): string { return { PRODUCTO: 'Ver componentes', COMPONENTE: 'Ver movimientos', MOVIMIENTOS: 'Ver productos' }[this.conjunto]; }
  get causasOperacion(): string[] { return this.operacion && this.operacion !== 'RECUENTO' ? CAUSAS_OPERACION[this.operacion] : []; }
  get esEntero(): boolean { return this.seleccionado?.clase === 'PRODUCTO'; }
  get tipoMovimiento(): string {
    if (!this.operacion) return this.seleccionado?.tipMov || '';
    return { ENTRADA: 'Entrada', SALIDA: 'Salida', RECUENTO: 'Recuento' }[this.operacion];
  }
  get causaMovimiento(): string { return this.operacion ? (this.operacion === 'RECUENTO' ? CAUSAS['RECUENTO'] : CAUSAS[this.causa] || '') : this.seleccionado?.cauMov || ''; }
  get stockResultante(): number | null {
    if (!this.seleccionado || this.cantidad === null || this.cantidad === undefined) return null;
    const actual = Number(this.seleccionado.stockActual), cantidad = Number(this.cantidad);
    return this.operacion === 'ENTRADA' ? actual + cantidad : this.operacion === 'SALIDA' ? actual - cantidad : cantidad;
  }
  causaTexto(codigo: string): string { return CAUSAS[codigo] || codigo; }

  cambiarConjunto(): void {
    this.conjunto = this.conjunto === 'PRODUCTO' ? 'COMPONENTE' : this.conjunto === 'COMPONENTE' ? 'MOVIMIENTOS' : 'PRODUCTO';
    this.vista = 'tabla';
    this.seleccionado = null;
    this.articulos = [];
    this.movimientos = [];
  }

  consultar(): void {
    this.vista = 'tabla';
    this.seleccionado = null;
    if (this.esMovimientos) {
      this.api.movimientos().subscribe({ next: r => this.movimientos = r.map(m => this.describirMovimiento(m)), error: e => this.error(e, 'No se pudieron cargar los movimientos de inventario.') });
      return;
    }
    this.api.articulos(this.claseActual).subscribe({ next: r => this.articulos = r.map(a => this.describirArticulo(a)), error: e => this.error(e, 'No se pudo cargar el inventario.') });
  }

  ver(): void { if (this.seleccionado) this.abrir(null); }
  entrada(): void { this.abrir('ENTRADA'); }
  salida(): void { this.abrir('SALIDA'); }
  recuento(): void { this.abrir('RECUENTO'); }

  historico(): void {
    if (!this.seleccionado) return;
    this.api.movimientosArticulo(this.seleccionado.clase, this.seleccionado.artId).subscribe({
      next: r => { this.historicoArticulo = r.map(m => this.describirMovimiento(m)); this.vista = 'historico'; },
      error: e => this.error(e, 'No se pudo consultar el histórico de inventario.'),
    });
  }

  async guardar(): Promise<void> {
    if (!this.seleccionado || !this.operacion) return;
    this.mostrarObligatorios = true;
    const cantidadValida = this.cantidad !== null && this.cantidad !== undefined && (this.operacion === 'RECUENTO' ? this.cantidad >= 0 : this.cantidad > 0);
    if (!cantidadValida || (this.operacion !== 'RECUENTO' && !this.causa)) {
      enfocarPrimerCampoInvalido(this.formulario?.nativeElement);
      avisarAplicacion('Debe rellenar todos los campos obligatorios');
      return;
    }
    if (this.esEntero && !Number.isInteger(Number(this.cantidad))) { avisarAplicacion('El stock de los productos se expresa en unidades enteras.'); return; }
    if (this.operacion === 'SALIDA' && (this.stockResultante ?? 0) < 0) { avisarAplicacion(`No hay stock suficiente de ${this.seleccionado.nombre}.`); return; }
    if (!await confirmarAplicacion(`¿Registrar ${this.tipoMovimiento.toLowerCase()} de ${this.seleccionado.nombre}? El stock pasará a ${this.stockResultante}.`)) return;
    const { clase, artId } = this.seleccionado;
    const peticion: Observable<unknown> = this.operacion === 'RECUENTO'
      ? this.api.recuento(clase, artId, { stockContado: this.cantidad, observaciones: this.observaciones })
      : this.operacion === 'ENTRADA'
        ? this.api.entrada(clase, artId, { cantidad: this.cantidad, causa: this.causa, observaciones: this.observaciones })
        : this.api.salida(clase, artId, { cantidad: this.cantidad, causa: this.causa, observaciones: this.observaciones });
    peticion.subscribe({ next: () => { avisarAplicacion('Movimiento de inventario registrado correctamente.'); this.consultar(); }, error: e => this.error(e, 'No se pudo registrar el movimiento de inventario.') });
  }

  cancelar(): void { this.vista = 'tabla'; this.operacion = null; }
  volverAConsulta(): void { this.vista = 'tabla'; }
  volver(): void { this.router.navigate(['/productos']); }

  private abrir(operacion: Operacion | null): void {
    if (!this.seleccionado) { avisarAplicacion('Debe seleccionar un registro'); return; }
    this.operacion = operacion;
    this.cantidad = operacion === 'RECUENTO' ? Number(this.seleccionado.stockActual) : null;
    this.causa = '';
    this.observaciones = '';
    this.mostrarObligatorios = false;
    this.vista = 'formulario';
  }

  private describirArticulo(a: ArticuloInventario) {
    return { ...a, estadoDes: { CORRECTO: 'Correcto', BAJO: 'Stock bajo', AGOTADO: 'Agotado' }[a.estado] || a.estado };
  }

  private describirMovimiento(m: MovimientoInventario) {
    return { ...m, claseDes: m.mviCla === 'COMPONENTE' ? 'Componente' : 'Producto', causaDes: this.causaTexto(m.mviCau) };
  }

  private error(e: any, texto: string): void {
    console.error(e);
    avisarAplicacion(e?.error?.mensaje || e?.error?.message || e?.error?.detail || texto);
  }
}
