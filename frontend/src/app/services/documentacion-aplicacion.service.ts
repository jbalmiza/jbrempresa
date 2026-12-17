import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {API_URL} from '../config/api-url.config';
import {DocumentoContenido,GrupoDocumentacion} from '../interfaces/documentacion-aplicacion.interface';

@Injectable({providedIn:'root'})
export class DocumentacionAplicacionService {
  private readonly url=`${API_URL}/documentacion`;

  constructor(private readonly http:HttpClient){}

  indice(){return this.http.get<GrupoDocumentacion[]>(`${this.url}/indice`)}
  contenido(id:string){return this.http.get<DocumentoContenido>(`${this.url}/contenido`,{params:{id}})}
}
