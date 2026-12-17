import {Component,Input,inject} from '@angular/core';
import {DialogosService} from '../../core/interaccion/dialogos.service';
@Component({selector:'accionesDocumento',standalone:true,template:'<button type="button" class="boton boton-accion accion-imprimir" [disabled]="ocupado" (click)="abrir()">Imprimir</button>',styleUrls:['../../styles/estiloGeneral.css'],styles:[':host{order:97;display:inline-flex;gap:10px;flex-wrap:wrap}']})
export class AccionesDocumento {
 @Input({required:true}) generar!:()=>Promise<Blob>;
 ocupado=false;private dialogos=inject(DialogosService);
 async abrir(){
  if(this.ocupado)return;
  const ventana=window.open('','_blank');
  if(!ventana){this.dialogos.avisar('Permite abrir ventanas emergentes para ver el documento.');return;}
  ventana.opener=null;ventana.document.title='Preparando documento';ventana.document.body.textContent='Preparando documento…';this.ocupado=true;
  try{const blob=await this.generar();if(ventana.closed)return;const url=URL.createObjectURL(blob);ventana.location.replace(url);
   const limpieza=window.setInterval(()=>{if(ventana.closed){URL.revokeObjectURL(url);window.clearInterval(limpieza);}},1000);
  }catch(e){ventana.close();this.dialogos.error(e,'No se pudo generar el documento.');}finally{this.ocupado=false;}
 }
}
