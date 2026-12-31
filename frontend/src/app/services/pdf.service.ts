import {DocumentoImprimible} from '../interfaces/documento-imprimible.interface';
// Permite que este servicio pueda ser utilizado
// desde cualquier componente Angular.
import { Injectable } from '@angular/core';

// jsPDF y jspdf-autotable se cargan bajo demanda al generar el primer documento
// para que no formen parte del paquete inicial de la aplicación.
import type jsPDF from 'jspdf';

// Indica que este servicio estará disponible
// en toda la aplicación.
@Injectable({
  providedIn: 'root'
})

// Servicio encargado de generar PDFs.
export class PdfService {
	
 /** Genera un documento para visualizarlo en PDF, con paginación automática. */
 async generarDocumento(datos:DocumentoImprimible):Promise<Blob> {
  const [{default:JsPDF},{default:autoTable}]=await Promise.all([import('jspdf'),import('jspdf-autotable')]);
  const doc=new JsPDF({orientation:'portrait',unit:'mm',format:'a4'});
  doc.setProperties({title:datos.titulo+' '+datos.numero,subject:datos.pie,creator:'JBR Empresa'});
  const estilos={font:'helvetica',fontSize:9,cellPadding:2.5,overflow:'linebreak' as const};
  const posicion=()=>((doc as jsPDF & {lastAutoTable?:{finalY:number}}).lastAutoTable?.finalY||20)+5;
  autoTable(doc,{startY:15,margin:{top:15,bottom:20},theme:'plain',styles:estilos,body:[[{content:datos.titulo+' '+datos.numero,styles:{fontSize:16,fontStyle:'bold'}}],[{content:datos.metadatos.join(' · ')}]]});
  autoTable(doc,{startY:posicion(),margin:{top:15,bottom:20},theme:'grid',styles:estilos,head:[datos.partes.map(p=>p.titulo)],body:[datos.partes.map(p=>p.lineas.filter(Boolean).join('\n'))],headStyles:{fillColor:[30,102,76]}});
  autoTable(doc,{startY:posicion(),margin:{top:15,bottom:20},theme:'striped',styles:estilos,head:[datos.columnas],body:datos.filas,headStyles:{fillColor:[30,102,76]},columnStyles:{0:{cellWidth:65}},rowPageBreak:'avoid'});
  autoTable(doc,{startY:posicion(),margin:{top:15,bottom:20,left:105},theme:'plain',styles:estilos,body:datos.totales,columnStyles:{1:{halign:'right'}},didParseCell:c=>{if(c.row.index===datos.totales.length-1)c.cell.styles.fontStyle='bold';}});
  if(datos.observaciones)autoTable(doc,{startY:posicion(),margin:{top:15,bottom:20},theme:'plain',styles:estilos,head:[['Observaciones']],body:[[datos.observaciones]]});
  const paginas=doc.getNumberOfPages();
  for(let i=1;i<=paginas;i++){doc.setPage(i);doc.setFontSize(8);doc.setTextColor(90);doc.text(datos.numero+' · '+i+' / '+paginas,196,289,{align:'right'});doc.text(doc.splitTextToSize(datos.pie,140),14,284);}
  return doc.output('blob');
 }
}
