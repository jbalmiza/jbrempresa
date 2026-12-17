import { TestBed } from '@angular/core/testing';
import { DatosEmpresa } from './datosEmpresa';
describe('Ficha común de Empresa',()=>{
 it('deshabilita todos los datos en consulta y conserva la edición del maestro',async()=>{
  await TestBed.configureTestingModule({imports:[DatosEmpresa]}).compileComponents();
  const f=TestBed.createComponent(DatosEmpresa);
  f.componentRef.setInput('empresa',{empId:4,empNom:'Proveedor',empTel:'+34600111222'});
  f.componentRef.setInput('soloLectura',true);f.detectChanges();await f.whenStable();
  const controles=Array.from(f.nativeElement.querySelectorAll('input')) as HTMLInputElement[];
  expect(controles.length).toBe(7);expect(controles.every(c=>c.disabled)).toBe(true);
  f.componentRef.setInput('soloLectura',false);f.detectChanges();await f.whenStable();
  expect(controles.every(c=>!c.disabled)).toBe(true);
 });
});
