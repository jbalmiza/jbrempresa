/** Lleva al usuario al primer control inválido después de actualizar sus validadores. */
export function enfocarPrimerCampoInvalido(contenedor:HTMLElement|undefined):void {
  setTimeout(()=>{
    const campo=contenedor?.querySelector<HTMLElement>('input.ng-invalid:not(:disabled), select.ng-invalid:not(:disabled), textarea.ng-invalid:not(:disabled), input:invalid:not(:disabled), [aria-invalid="true"]:not(:disabled)');
    campo?.scrollIntoView({block:'center',behavior:'smooth'});
    campo?.focus({preventScroll:true});
  });
}
