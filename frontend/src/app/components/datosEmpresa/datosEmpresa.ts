import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DatosFichaEmpresa } from '../../interfaces/empresa.interface';
@Component({selector:'datosEmpresa',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./datosEmpresa.html',styleUrl:'../../styles/estiloGeneral.css'})
export class DatosEmpresa {
  @Input({required:true}) empresa!: DatosFichaEmpresa;
  @Input() soloLectura = false;
  @Input() mostrarObligatorios = false;
}
