import {CommonModule} from '@angular/common';
import {Component,OnInit,ViewEncapsulation} from '@angular/core';
import {ActivatedRoute,Router} from '@angular/router';
import {DocumentoContenido,GrupoDocumentacion} from '../../interfaces/documentacion-aplicacion.interface';
import {DocumentacionAplicacionService} from '../../services/documentacion-aplicacion.service';
import {ManualUsoService} from '../../services/manual-uso.service';
import {avisarAplicacion} from '../../core/interaccion/dialogos.service';
import {renderizarMarkdown} from '../../shared/utils/markdown.util';

@Component({
  selector:'DocumentacionAplicacion',
  standalone:true,
  imports:[CommonModule],
  templateUrl:'./documentacionAplicacion.html',
  styleUrl:'./documentacionAplicacion.css',
  encapsulation:ViewEncapsulation.None
})
export class DocumentacionAplicacion implements OnInit {
  grupos:GrupoDocumentacion[]=[];
  documento:DocumentoContenido|null=null;
  contenidoHtml='';
  cargando=true;
  readonly esManual:boolean;
  readonly soloVentana:boolean;

  constructor(private readonly api:DocumentacionAplicacionService,private readonly router:Router,
    private readonly route:ActivatedRoute,private readonly manual:ManualUsoService){
    this.esManual=route.snapshot.data['manual']===true;
    this.soloVentana=this.esManual&&route.snapshot.queryParamMap.get('solo')==='1';
  }

  ngOnInit(){
    if(this.esManual){
      this.grupos=this.manual.grupos();
      const solicitado=this.route.snapshot.queryParamMap.get('apartado');
      const modulo=this.route.snapshot.queryParamMap.get('modulo');
      const inicial=(solicitado&&this.manual.contenido(solicitado)?solicitado:null)
        ||this.grupos.find(g=>g.id===modulo)?.documentos[0]?.id
        ||this.grupos[0]?.documentos[0]?.id;
      if(inicial)this.abrir(inicial);else this.cargando=false;
      return;
    }
    this.api.indice().subscribe({
      next:grupos=>{
        this.grupos=grupos;
        const inicial=grupos.flatMap(grupo=>grupo.documentos).find(documento=>documento.id==='general/README.md')||grupos.flatMap(grupo=>grupo.documentos)[0];
        if(inicial)this.abrir(inicial.id);else this.cargando=false;
      },
      error:()=>{this.cargando=false;avisarAplicacion('No se pudo cargar el índice de documentación.')}
    });
  }

  abrir(id:string){
    if(this.esManual){
      if(this.soloVentana&&this.documento&&this.documento.id!==id)return;
      const contenido=this.manual.contenido(id);
      if(!contenido){avisarAplicacion('No se encontró el apartado del manual.');this.cargando=false;return;}
      this.documento=contenido;this.contenidoHtml=renderizarMarkdown(contenido.contenido);this.cargando=false;
      document.querySelector('.documento-contenido')?.scrollTo({top:0});return;
    }
    this.cargando=true;
    this.api.contenido(id).subscribe({
      next:documento=>{this.documento=documento;this.contenidoHtml=renderizarMarkdown(documento.contenido);this.cargando=false;document.querySelector('.documento-contenido')?.scrollTo({top:0})},
      error:()=>{this.cargando=false;avisarAplicacion('No se pudo abrir el documento seleccionado.')}
    });
  }

  navegarDesdeContenido(evento:MouseEvent){
    if(this.esManual)return;
    const enlace=(evento.target as HTMLElement).closest<HTMLAnchorElement>('a[data-enlace-doc]');
    if(!enlace||!this.documento)return;
    evento.preventDefault();
    const destino=this.resolverReferencia(this.documento.id,enlace.dataset['enlaceDoc']||'');
    if(destino&&this.grupos.some(grupo=>grupo.documentos.some(documento=>documento.id===destino)))this.abrir(destino);
    else avisarAplicacion('El enlace apunta a un documento que no forma parte del visor.')
  }

  volver(){
    if(this.esManual){
      if(window.opener&&!window.opener.closed){window.opener.focus();window.close();return;}
      const origen=this.route.snapshot.queryParamMap.get('origen');
      this.router.navigateByUrl(origen?.startsWith('/')&&!origen.startsWith('//')?origen:'/accesoModulos');
      return;
    }
    if(window.opener&&!window.opener.closed)window.opener.focus();
    window.close();
    setTimeout(()=>{if(!window.closed)this.router.navigate(['/accesoModulos'])},100);
  }

  private resolverReferencia(actual:string,referencia:string):string|null {
    const sinAncla=referencia.split('#')[0].split('?')[0];
    if(!sinAncla)return actual;
    const [ambito,nombre]=actual.split('/');
    const base=ambito==='general'?['docs',nombre]:[ambito,'docs',nombre];
    const partes=[...base.slice(0,-1),...sinAncla.replace(/\\/g,'/').split('/')];
    const normalizadas:string[]=[];
    for(const parte of partes){if(!parte||parte==='.')continue;if(parte==='..')normalizadas.pop();else normalizadas.push(parte)}
    const ruta=normalizadas.join('/');
    if(ruta.startsWith('docs/')&&!ruta.slice(5).includes('/'))return `general/${ruta.slice(5)}`;
    if(ruta.startsWith('frontend/docs/')&&!ruta.slice(14).includes('/'))return `frontend/${ruta.slice(14)}`;
    if(ruta.startsWith('backend/docs/')&&!ruta.slice(13).includes('/'))return `backend/${ruta.slice(13)}`;
    return null;
  }
}
