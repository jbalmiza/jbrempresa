package com.jbrempresa.backend.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentacionAplicacionService {

    private static final Map<String, String> AMBITOS = Map.of(
            "general", "Documentación general",
            "frontend", "Frontend",
            "backend", "Backend");

    private final PathMatchingResourcePatternResolver recursos = new PathMatchingResourcePatternResolver();

    public record DocumentoResumen(String id, String titulo) {}
    public record GrupoDocumentacion(String id, String titulo, List<DocumentoResumen> documentos) {}
    public record DocumentoContenido(String id, String titulo, String contenido) {}

    public List<GrupoDocumentacion> indice() {
        return List.of(
                grupo("general"),
                grupo("frontend"),
                grupo("backend"));
    }

    public DocumentoContenido contenido(String id) {
        String idSeguro = validarId(id);
        Resource recurso = recursos.getResource("classpath:documentacion/" + idSeguro);
        if (!recurso.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El documento solicitado no existe.");
        }
        String contenido = leer(recurso);
        return new DocumentoContenido(idSeguro, titulo(contenido, recurso.getFilename()), contenido);
    }

    private GrupoDocumentacion grupo(String ambito) {
        List<DocumentoResumen> documentos = new ArrayList<>();
        try {
            for (Resource recurso : recursos.getResources("classpath*:documentacion/" + ambito + "/*.md")) {
                String nombre = recurso.getFilename();
                if (nombre == null) continue;
                String contenido = leer(recurso);
                documentos.add(new DocumentoResumen(ambito + "/" + nombre, titulo(contenido, nombre)));
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo construir el índice documental.", ex);
        }
        documentos.sort(Comparator
                .comparing((DocumentoResumen d) -> !d.id().toUpperCase(Locale.ROOT).endsWith("/README.MD"))
                .thenComparing(DocumentoResumen::titulo, String.CASE_INSENSITIVE_ORDER));
        return new GrupoDocumentacion(ambito, AMBITOS.get(ambito), List.copyOf(documentos));
    }

    private String validarId(String id) {
        if (id == null || !id.matches("(?:general|frontend|backend)/[A-Za-z0-9._-]+\\.md")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La referencia documental no es válida.");
        }
        return id;
    }

    private String leer(Resource recurso) {
        try (var entrada = recurso.getInputStream()) {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo leer la documentación.", ex);
        }
    }

    private String titulo(String contenido, String nombre) {
        return contenido.lines()
                .map(String::trim)
                .filter(linea -> linea.startsWith("# "))
                .map(linea -> linea.substring(2).trim())
                .findFirst()
                .orElseGet(() -> nombre == null ? "Documento" : nombre.replaceFirst("(?i)\\.md$", "").replace('_', ' '));
    }
}
