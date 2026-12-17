import {convertToParamMap} from '@angular/router';
import {DocumentacionAplicacion} from './documentacionAplicacion';
import {ManualUsoService} from '../../services/manual-uso.service';

describe('Visor del manual de uso',()=>{
 it('la ayuda contextual abre un apartado sin permitir cambiarlo',()=>{
  const ruta={snapshot:{data:{manual:true},queryParamMap:convertToParamMap({solo:'1',apartado:'ventas/pedidos#formulario'})}};
  const visor=new DocumentacionAplicacion({} as never,{} as never,ruta as never,new ManualUsoService());
  visor.ngOnInit();
  expect(visor.esManual).toBe(true);
  expect(visor.soloVentana).toBe(true);
  expect(visor.documento?.id).toBe('ventas/pedidos#formulario');
  visor.abrir('ventas/pedidos#tabla');
  expect(visor.documento?.id).toBe('ventas/pedidos#formulario');
 });

 it('el acceso desde menú usa el mismo manual y permite recorrerlo',()=>{
  const ruta={snapshot:{data:{manual:true},queryParamMap:convertToParamMap({modulo:'compras'})}};
  const visor=new DocumentacionAplicacion({} as never,{} as never,ruta as never,new ManualUsoService());
  visor.ngOnInit();
  expect(visor.soloVentana).toBe(false);
  expect(visor.documento?.id.startsWith('compras')).toBe(true);
  visor.abrir('ventas/pedidos#tabla');
  expect(visor.documento?.id).toBe('ventas/pedidos#tabla');
 });
});
