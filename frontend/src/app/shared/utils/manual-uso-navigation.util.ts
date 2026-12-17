import {Router} from '@angular/router';

/** Conserva la vista activa mientras se consulta el manual en otra ventana. */
export function abrirManualUso(router:Router,parametros:Record<string,string|number>):void{
 const url=router.serializeUrl(router.createUrlTree(['/documentacion/manual'],{queryParams:{...parametros,origen:router.url}}));
 if(!window.open(url,'_blank'))void router.navigateByUrl(url);
}
