import { Producto } from '../../interfaces/producto.interface';

export const TAMANOS_PRODUCTO = [
  {codigo:'PORCION', nombre:'Porción', campo:'proPrePorcion'},
  {codigo:'MEDIA', nombre:'Media', campo:'proPreMedia'},
  {codigo:'ENTERA', nombre:'Entera', campo:'proPreEntera'},
  {codigo:'PEQUENA', nombre:'Pequeña', campo:'proPrePequena'},
  {codigo:'MEDIANA', nombre:'Mediana', campo:'proPreMediana'},
  {codigo:'GRANDE', nombre:'Grande', campo:'proPreGrande'},
  {codigo:'XL', nombre:'XL', campo:'proPreXl'}
] as const;
export type CodigoTamano = typeof TAMANOS_PRODUCTO[number]['codigo'];
export interface TamanoPrecio { codigo:CodigoTamano; nombre:string; precio:number; }
export const CAMPOS_PRECIOS_TAMANO = TAMANOS_PRODUCTO.map(t=>t.campo);
export const TITULOS_PRECIOS_TAMANO = Object.fromEntries(TAMANOS_PRODUCTO.map(t=>[t.campo,`Precio ${t.nombre} con IVA`]));
export function tienePreciosTamanos(producto:Producto):boolean {
  return TAMANOS_PRODUCTO.some(t=>Number(producto[t.campo])>0);
}
export function preciosTamanosValidos(producto:Producto):boolean {
  return TAMANOS_PRODUCTO.every(t=>{
    const precio=producto[t.campo];
    return precio==null || (Number.isFinite(precio) && precio>0 && precio<=999999999999.99 && Math.abs(precio*100-Math.round(precio*100))<0.000001);
  });
}
