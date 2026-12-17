import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Producto } from '../../interfaces/producto.interface';
import { TAMANOS_PRODUCTO } from '../../shared/utils/tamanos-producto.util';

@Component({
  selector:'preciosTamanosProducto', standalone:true, imports:[CommonModule,FormsModule],
  styleUrl:'../../styles/estiloGeneral.css',
  template:`<div class="form-grupo">
    <label class="titulo">Precios por tamaño (IVA incluido)</label>
    <div class="form-fila">
      <div class="form-campo-200" *ngFor="let tamano of tamanos">
        <label class="label" [for]="tamano.campo">{{tamano.nombre}}</label>
        <input type="number" min="0.01" max="999999999999.99" step="0.01"
          [id]="tamano.campo" [(ngModel)]="producto[tamano.campo]" [ngModelOptions]="{standalone:true}"
          [disabled]="deshabilitado" placeholder="No disponible">
      </div>
    </div>
  </div>`
})
export class PreciosTamanosProducto {
  @Input({required:true}) producto!:Producto;
  @Input() deshabilitado=false;
  readonly tamanos=TAMANOS_PRODUCTO;
}
