export interface DocumentoResumen {
  id: string;
  titulo: string;
}

export interface GrupoDocumentacion {
  id: string;
  titulo: string;
  documentos: DocumentoResumen[];
}

export interface DocumentoContenido extends DocumentoResumen {
  contenido: string;
}
