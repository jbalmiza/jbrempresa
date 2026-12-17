import { Producto } from '../../interfaces/producto.interface';
import { preciosTamanosValidos, tienePreciosTamanos } from './tamanos-producto.util';

export function errorFormularioProducto(producto:Producto):string|null {
  const faltan:string[]=[];
  for(const [campo,etiqueta] of [['proTipPro','Tipo Producto'],['proNom','Nombre'],['proCat','Categoría'],['proMar','Marca']] as const){
    if(!producto[campo]?.trim())faltan.push(etiqueta);
  }
  if(producto.proPreCom==null)faltan.push('Precio Compra sin IVA');
  if(producto.proPreVen==null&&!tienePreciosTamanos(producto))faltan.push('Precio Venta sin IVA');
  if(producto.proIvaCom==null)faltan.push('IVA Compra');
  if(producto.proPreIva==null)faltan.push('IVA Venta');
  if(producto.proConSto&&producto.proStoAct==null)faltan.push('Stock Actual');
  if(faltan.length)return `Debe rellenar los campos obligatorios: ${faltan.join(', ')}.`;
  if(producto.proConSto&&(!Number.isInteger(producto.proStoAct)||producto.proStoAct<0)){
    return 'El Stock Actual debe ser un número entero mayor o igual que cero cuando está activado Control Stock.';
  }
  if(!preciosTamanosValidos(producto))return 'Los precios por tamaño deben ser mayores que cero y tener como máximo dos decimales. Deje vacías las opciones que no ofrece.';
  if(!Number.isFinite(producto.proPreCom)||producto.proPreCom<=0)return 'El Precio Compra sin IVA debe ser mayor que cero.';
  if(!tienePreciosTamanos(producto)&&(!Number.isFinite(producto.proPreVen)||producto.proPreVen<=0))return 'El Precio Venta sin IVA debe ser mayor que cero.';
  for(const [campo,etiqueta] of [['proIvaCom','IVA Compra'],['proPreIva','IVA Venta'],['proPreDes','Descuento Venta'],['proDesCom','Descuento Compra']] as const){
    const valor=producto[campo]??0;
    if(!Number.isFinite(valor)||valor<0||valor>100)return `${etiqueta} debe estar entre 0 y 100.`;
  }
  if(producto.proDurMin!=null&&(!Number.isInteger(producto.proDurMin)||producto.proDurMin<0||producto.proDurMin%5!==0))return 'La duración del producto debe ser cero o múltiplo de 5 minutos.';
  return null;
}
