export type ClaseInventario = 'PRODUCTO' | 'COMPONENTE';

/** Producto o componente con control de stock presentado en Gestión de Inventario. */
export interface ArticuloInventario {
  empId: number;
  clase: ClaseInventario;
  artId: number;
  artIdHis: number;
  nombre: string;
  tipo: string | null;
  categoria: string | null;
  unidad: string | null;
  ubicacion: string | null;
  stockActual: number;
  stockMinimo: number | null;
  estado: 'CORRECTO' | 'BAJO' | 'AGOTADO';
  tipMov?: string;
  cauMov?: string;
  usuMov?: string;
  fecMov?: string;
  act?: boolean;
}

export interface MovimientoInventario {
  mviId: number;
  empId: number;
  mviCla: ClaseInventario;
  mviArtId: number;
  mviArtNom: string;
  mviTip: 'ENTRADA' | 'SALIDA' | 'RECUENTO';
  mviCau: string;
  mviCan: number;
  mviStoAnt: number;
  mviStoPos: number;
  mviDocTip: string | null;
  mviDocId: number | null;
  mviDocNum: string | null;
  mviObs: string | null;
  mviUsuMov: string;
  mviFecMov: string;
}

export interface OperacionInventario { cantidad: number | null; causa: string; observaciones: string; }
export interface RecuentoInventario { stockContado: number | null; observaciones: string; }
