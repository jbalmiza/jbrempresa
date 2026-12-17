import {TestBed} from '@angular/core/testing';
import {vi} from 'vitest';
import {AccionesDocumento} from './accionesDocumento';
import {DialogosService} from '../../core/interaccion/dialogos.service';
describe('Acciones de documento',()=>{
 const dialogos={avisar:vi.fn(),error:vi.fn()};
 beforeEach(()=>{vi.clearAllMocks();TestBed.configureTestingModule({providers:[{provide:DialogosService,useValue:dialogos}]});});afterEach(()=>{vi.restoreAllMocks();vi.useRealTimers();vi.unstubAllGlobals();});
 it('ventana bloqueada avisa y no genera',async()=>{vi.spyOn(window,'open').mockReturnValue(null);const c=TestBed.runInInjectionContext(()=>new AccionesDocumento());c.generar=vi.fn();await c.abrir();expect(dialogos.avisar).toHaveBeenCalled();expect(c.generar).not.toHaveBeenCalled();});
 it('muestra un único botón Imprimir con icono de impresora',()=>{const c=TestBed.createComponent(AccionesDocumento);c.componentInstance.generar=async()=>new Blob();c.detectChanges();const botones=c.nativeElement.querySelectorAll('button');expect(botones.length).toBe(1);expect(botones[0].textContent).toContain('Imprimir');expect(botones[0].classList.contains('accion-imprimir')).toBe(true);});
 it('abre dentro del clic y libera el PDF al cerrar',async()=>{
 vi.useFakeTimers();const ventana={closed:false,opener:{},document:{title:'',body:{textContent:''}},location:{replace:vi.fn()},close:vi.fn()};vi.spyOn(window,'open').mockReturnValue(ventana as never);
 const crear=vi.fn(()=> 'blob:documento'),revocar=vi.fn();vi.stubGlobal('URL',{createObjectURL:crear,revokeObjectURL:revocar});
 const c=TestBed.runInInjectionContext(()=>new AccionesDocumento());c.generar=vi.fn(async()=>new Blob(['pdf'],{type:'application/pdf'}));await c.abrir();expect(c.generar).toHaveBeenCalledWith();expect(ventana.location.replace).toHaveBeenCalledWith('blob:documento');expect(c.ocupado).toBe(false);ventana.closed=true;vi.advanceTimersByTime(1000);expect(revocar).toHaveBeenCalledWith('blob:documento');
 });
 it('cierra la ventana y permite reintentar tras un error',async()=>{
 const ventana={closed:false,document:{body:{textContent:''}},close:vi.fn()};vi.spyOn(window,'open').mockReturnValue(ventana as never);const c=TestBed.runInInjectionContext(()=>new AccionesDocumento());c.generar=()=>Promise.reject(new Error('fallo'));await c.abrir();expect(ventana.close).toHaveBeenCalled();expect(dialogos.error).toHaveBeenCalled();expect(c.ocupado).toBe(false);
 });
});
