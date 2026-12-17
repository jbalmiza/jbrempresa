import {DocumentoVenta} from '../../interfaces/documento-venta.interface';
import {ordenarResumen} from './orden-resumen.util';
export const pedidoPorTramitar=(d:DocumentoVenta)=>d.dovAct&&d.dovTip==='PED'&&['BORRADOR','EMITIDO','PENDIENTE','PARCIAL','EN_CURSO','CONFIRMADO'].includes(d.dovEst);
export function filtrarDocumentosResumen(ds:DocumentoVenta[],filtro:string){return filtro?ordenarResumen(ds.filter(d=>filtro==='pendientes'?pedidoPorTramitar(d):d.dovAct),d=>d.dovFec,filtro==='pendientes'):ds;}
