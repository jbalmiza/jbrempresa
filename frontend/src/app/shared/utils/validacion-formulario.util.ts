import { avisarAplicacion } from '../../core/interaccion/dialogos.service';

const CAMPOS_PENDIENTES = [
  'input.ng-invalid', 'select.ng-invalid', 'textarea.ng-invalid', 'input:invalid', '[aria-invalid="true"]',
  'input.campo-obligatorio-pendiente', 'select.campo-obligatorio-pendiente', 'textarea.campo-obligatorio-pendiente',
  '.campo-obligatorio-pendiente input', '.campo-obligatorio-pendiente select',
].map(selector => selector + ':not(:disabled)').join(', ');

/** Lleva al usuario al primer control obligatorio pendiente después de que Angular aplique el resaltado. */
export function enfocarPrimerCampoInvalido(contenedor:HTMLElement|undefined):void {
  setTimeout(()=>{
    const campo=(contenedor ?? document).querySelector<HTMLElement>(CAMPOS_PENDIENTES);
    campo?.scrollIntoView({block:'center',behavior:'smooth'});
    campo?.focus({preventScroll:true});
  });
}

/** Aviso común cuando faltan campos obligatorios: lleva el cursor al primero pendiente y muestra el diálogo del sistema. */
export function avisarCamposObligatorios(contenedor?:HTMLElement):void {
  enfocarPrimerCampoInvalido(contenedor);
  avisarAplicacion('Debe rellenar todos los campos obligatorios');
}
