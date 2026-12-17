import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../config/api-url.config';
import { ArticuloInventario, ClaseInventario, MovimientoInventario, OperacionInventario, RecuentoInventario } from '../interfaces/inventario.interface';

/** Contrato REST de Gestión de Inventario (/inventario). */
@Injectable({ providedIn: 'root' })
export class InventarioService {
  private url = `${API_URL}/inventario`;
  constructor(private http: HttpClient) {}

  articulos(clase: ClaseInventario) { return this.http.get<ArticuloInventario[]>(`${this.url}/${clase}`); }
  movimientos() { return this.http.get<MovimientoInventario[]>(`${this.url}/movimientos`); }
  movimientosArticulo(clase: ClaseInventario, id: number) { return this.http.get<MovimientoInventario[]>(`${this.url}/${clase}/${id}/movimientos`); }
  entrada(clase: ClaseInventario, id: number, operacion: OperacionInventario) { return this.http.post<MovimientoInventario>(`${this.url}/${clase}/${id}/entrada`, operacion); }
  salida(clase: ClaseInventario, id: number, operacion: OperacionInventario) { return this.http.post<MovimientoInventario>(`${this.url}/${clase}/${id}/salida`, operacion); }
  recuento(clase: ClaseInventario, id: number, recuento: RecuentoInventario) { return this.http.post<MovimientoInventario>(`${this.url}/${clase}/${id}/recuento`, recuento); }
}
