import {Component,Input} from '@angular/core';import {CommonModule} from '@angular/common';import {RouterLink} from '@angular/router';
export interface IndicadorModulo {titulo:string;valor:number;detalle:string;ruta:string;parametros?:Record<string,string|number>;}
@Component({selector:'resumenModulo',standalone:true,imports:[CommonModule,RouterLink],templateUrl:'./resumenModulo.html',styleUrl:'./resumenModulo.css'})
export class ResumenModulo {@Input() indicadores:IndicadorModulo[]=[];@Input() actualizado='';}
