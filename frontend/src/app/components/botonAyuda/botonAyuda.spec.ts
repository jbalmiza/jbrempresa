import {Router} from '@angular/router';
import {Subject} from 'rxjs';
import {vi} from 'vitest';
import {ManualUsoService} from '../../services/manual-uso.service';
import {BotonAyuda} from './botonAyuda';

describe('Ayuda de la vista abierta',()=>{
 const crear=()=>new BotonAyuda(
  {url:'/administracion/gestionEmpresas',events:new Subject()} as unknown as Router,
  {apartado:()=> 'administracion/gestionEmpresas#tabla'} as unknown as ManualUsoService);
 const mostrar=(elemento:HTMLElement)=>vi.spyOn(elemento,'getClientRects').mockReturnValue({length:1} as DOMRectList);
 afterEach(()=>{document.body.innerHTML='';vi.restoreAllMocks()});

 it('reconoce el histórico cuando el título procede de la tabla común',()=>{
  document.body.innerHTML='<div class="tabla-contenedor"><tabla><strong class="tabla-titulo">HISTÓRICO DE EMPRESA</strong></tabla></div>';
  mostrar(document.querySelector('.tabla-contenedor')!);
  mostrar(document.querySelector('tabla')!);
  const ayuda=crear();
  expect((ayuda as unknown as {vista:()=>string}).vista()).toBe('historico');
  ayuda.ngOnDestroy();
 });

 it('prioriza la sección concreta de una ventana con varios estados',()=>{
  document.body.innerHTML='<section data-ayuda-vista="qr"><input></section><tabla></tabla>';
  mostrar(document.querySelector('section')!);
  mostrar(document.querySelector('tabla')!);
  const ayuda=crear();
  expect((ayuda as unknown as {vista:()=>string}).vista()).toBe('qr');
  ayuda.ngOnDestroy();
 });

 it('detecta un formulario aunque sus controles no usen el grupo visual común',()=>{
  document.body.innerHTML='<section class="form-contenedor"><label>Intervalo<select></select></label></section>';
  mostrar(document.querySelector('select')!);
  const ayuda=crear();
  expect((ayuda as unknown as {vista:()=>string}).vista()).toBe('formulario');
  ayuda.ngOnDestroy();
 });

 it('distingue la agenda del mapa y de la malla',()=>{
  document.body.innerHTML='<agendaRegistros></agendaRegistros>';
  mostrar(document.querySelector('agendaRegistros')!);
  const ayuda=crear();
  expect((ayuda as unknown as {vista:()=>string}).vista()).toBe('agenda');
  ayuda.ngOnDestroy();
 });
});
