export function puedeConsultarEmpresas(perfil:string):boolean{return ['ADMINISTRADOR','JEFE'].includes(perfil.trim().toUpperCase());}
export function puedeModificarEmpresas(perfil:string):boolean{return puedeConsultarEmpresas(perfil);}
export function puedeAdministrarEmpresas(perfil:string):boolean{return perfil.trim().toUpperCase()==='ADMINISTRADOR';}
