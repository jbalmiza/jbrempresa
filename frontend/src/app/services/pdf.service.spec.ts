import {PdfService} from './pdf.service';
import {DocumentoImprimible} from '../interfaces/documento-imprimible.interface';
const leer=(b:Blob)=>new Promise<string>((resolve,reject)=>{const f=new FileReader();f.onload=()=>resolve(f.result as string);f.onerror=reject;f.readAsText(b);});
describe('PDF reutilizable',()=>{
 const datos:DocumentoImprimible={titulo:'Factura',numero:'FAC-1',metadatos:['Fecha: 27/09/2026'],partes:[{titulo:'Empresa',lineas:['Empresa de prueba']},{titulo:'Cliente',lineas:['Cliente de prueba']}],columnas:['Concepto','Cantidad','Precio','Dto. %','IVA %','Importe'],filas:Array.from({length:90},(_,i)=>['Concepto '+i+' con descripción larga '.repeat(6),'2','10,00','0','21','24,20']),totales:[['TOTAL','2178,00']],observaciones:'Observaciones '.repeat(200),pie:'Factura'};
 it('genera un PDF multipágina con todas las líneas y paginación',async()=>{
 const blob=await new PdfService().generarDocumento(datos);expect(blob.type).toBe('application/pdf');const pdf=await leer(blob);expect(pdf.startsWith('%PDF-')).toBe(true);expect((pdf.match(/\/Type \/Page\b/g)||[]).length).toBeGreaterThan(1);expect(pdf).toContain('Concepto 89');expect(pdf).toContain('2178,00');
 });
 it('no incluye una orden automática de impresión',async()=>{
 const pdf=await leer(await new PdfService().generarDocumento({...datos,filas:[datos.filas[0]],observaciones:''}));expect(pdf).not.toContain('/Print');expect(pdf).toContain('FAC-1');expect(pdf).toContain('2178,00');
 });
});
