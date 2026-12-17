import {inject,Injectable} from '@angular/core';
import {firstValueFrom,forkJoin} from 'rxjs';
import {PdfService} from './pdf.service';
import {EmpresaService} from './empresa.service';
import {PersonaService} from './persona.service';
import {DomicilioService} from './domicilio.service';
import {DocumentoVenta} from '../interfaces/documento-venta.interface';
import {documentoComercialPdf} from '../shared/utils/documento-comercial-pdf.util';
@Injectable({providedIn:'root'})
export class DocumentoRegistroPdfService {
 private pdf=inject(PdfService);private empresas=inject(EmpresaService);private personas=inject(PersonaService);private domicilios=inject(DomicilioService);
 async generar(d:DocumentoVenta,compra:boolean):Promise<Blob>{
  const datos=await firstValueFrom(forkJoin({empresas:this.empresas.obtenerEmpresas(true),personas:this.personas.obtenerPersonas(),domicilios:this.domicilios.obtenerDomicilios()}));
  const empresa=datos.empresas.find(e=>Number(e.empId)===Number(d.empId));
  if(!empresa)throw new Error('No se han podido consultar los datos de la empresa del documento.');
  const persona=datos.personas.find(p=>Number(p.empId)===Number(d.empId)&&Number(p.perId)===Number(d.perId)&&p.perAct);
  return this.pdf.generarDocumento(documentoComercialPdf(d,compra,empresa,persona,datos.domicilios));
 }
}
