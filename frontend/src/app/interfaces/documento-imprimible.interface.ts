/** Contrato común para documentos imprimibles de cualquier módulo. */
export interface DocumentoImprimible {
 titulo:string;numero:string;metadatos:string[];
 partes:{titulo:string;lineas:string[]}[];
 columnas:string[];filas:string[][];
 totales:[string,string][];observaciones:string;pie:string;
}
