import {of} from 'rxjs';
import {vi} from 'vitest';
import {DocumentosVenta} from './documentosVenta';

describe('Eliminación de documentos comerciales',()=>{
 function preparar(registroEmpleado=false){
  const documento=vi.fn(()=>of(null));
  const cadena=vi.fn(()=>of(null));
  const solicitarOpcion=vi.fn<() => Promise<string|null>>();
  const confirmar=vi.fn(async()=>true);
  const consultar=vi.fn();
  const componente=Object.create(DocumentosVenta.prototype) as DocumentosVenta;
  Object.assign(componente,{seleccionado:{dovId:17},tipo:'PED',vista:'tabla',modoGestion:false,registroEmpleado,
   service:{eliminar:documento,eliminarCompleto:cadena},dialogos:{solicitarOpcion,confirmar},consultar});
  return {componente,documento,cadena,solicitarOpcion,confirmar,consultar};
 }

 it.each(['documento','cadena'] as const)('ofrece las dos opciones y ejecuta solo %s tras confirmar',async opcion=>{
  const caso=preparar();caso.solicitarOpcion.mockResolvedValue(opcion);
  await caso.componente.eliminar();
  expect(caso.solicitarOpcion).toHaveBeenCalledWith('¿Qué desea eliminar?',[
   {valor:'documento',etiqueta:'Solo este documento'},
   {valor:'cadena',etiqueta:'Toda la cadena documental'},
  ]);
  expect(caso.confirmar).toHaveBeenCalledWith(expect.stringContaining('¿Eliminar'),true);
  expect(caso.documento).toHaveBeenCalledTimes(opcion==='documento'?1:0);
  expect(caso.cadena).toHaveBeenCalledTimes(opcion==='cadena'?1:0);
  expect(caso.consultar).toHaveBeenCalledTimes(1);
 });

 it('cancelar la elección o la confirmación no borra nada',async()=>{
  const caso=preparar();caso.solicitarOpcion.mockResolvedValue(null);
  await caso.componente.eliminar();
  expect(caso.confirmar).not.toHaveBeenCalled();
  caso.solicitarOpcion.mockResolvedValue('cadena');caso.confirmar.mockResolvedValue(false);
  await caso.componente.eliminar();
  expect(caso.documento).not.toHaveBeenCalled();expect(caso.cadena).not.toHaveBeenCalled();
 });

 it('el registro de empleado conserva solo la eliminación de cadena',async()=>{
  const caso=preparar(true);
  await caso.componente.eliminar();
  expect(caso.solicitarOpcion).not.toHaveBeenCalled();
  expect(caso.documento).not.toHaveBeenCalled();
  expect(caso.cadena).toHaveBeenCalledWith('PED',17);
 });

 it('no ejecuta eliminaciones desde Gestión',async()=>{
  const caso=preparar();caso.componente.modoGestion=true;
  await caso.componente.eliminar();
  expect(caso.solicitarOpcion).not.toHaveBeenCalled();
  expect(caso.cadena).not.toHaveBeenCalled();
 });
});
