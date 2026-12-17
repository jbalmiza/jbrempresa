package com.jbrempresa.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jbrempresa.backend.service.DocumentacionAplicacionService;
import com.jbrempresa.backend.service.DocumentacionAplicacionService.DocumentoContenido;
import com.jbrempresa.backend.service.DocumentacionAplicacionService.GrupoDocumentacion;

@RestController
@RequestMapping("/documentacion")
public class DocumentacionAplicacionController {

    private final DocumentacionAplicacionService documentacion;

    public DocumentacionAplicacionController(DocumentacionAplicacionService documentacion) {
        this.documentacion = documentacion;
    }

    @GetMapping("/indice")
    public List<GrupoDocumentacion> indice() {
        return documentacion.indice();
    }

    @GetMapping("/contenido")
    public DocumentoContenido contenido(@RequestParam String id) {
        return documentacion.contenido(id);
    }
}
