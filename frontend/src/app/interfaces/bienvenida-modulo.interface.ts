import {IndicadorModulo} from '../components/resumenModulo/resumenModulo';
export type ModuloResumen='administracion'|'territorio'|'personas'|'productos'|'servicios'|'ventas'|'compras'|'comunicaciones'|'proveedores'|'caja';
export interface FilaResumen {titulo:string;detalle:string;fecha?:string|null;ruta:string;parametros?:Record<string,string|number>;}
export interface PanelResumen {titulo:string;filas:FilaResumen[];vacio:string;}
export interface BienvenidaResumen {indicadores:IndicadorModulo[];paneles:PanelResumen[];}
