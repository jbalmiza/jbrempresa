package com.jbrempresa.backend.controller;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.entity.TipoArticulo;
import com.jbrempresa.backend.repository.TipoArticuloRepository;
import com.jbrempresa.backend.service.ImagenService;
import com.jbrempresa.backend.service.TipoArticuloService;

@RestController
@RequestMapping("/tipos-articulo")
public class TipoArticuloController {
    private final TipoArticuloRepository repo;
    private final ContextoOperacion ctx;
    private final ImagenService imagenes;
    private final TipoArticuloService servicio;

    public TipoArticuloController(TipoArticuloRepository repo, ContextoOperacion ctx,
                                  ImagenService imagenes, TipoArticuloService servicio) {
        this.repo = repo;
        this.ctx = ctx;
        this.imagenes = imagenes;
        this.servicio = servicio;
    }

    @GetMapping("/{clase}")
    public List<TipoArticulo> listar(@PathVariable String clase) {
        String tipo = clase(clase);
        Long empresa = ctx.empresaConsulta(null);
        return empresa == null ? repo.findByClaseAndActivoTrueOrderByEmpIdAscNombreAsc(tipo)
                : repo.findByEmpIdAndClaseAndActivoTrueOrderByNombre(empresa, tipo);
    }

    @PostMapping("/{clase}")
    public TipoArticulo guardar(@PathVariable String clase, @RequestBody TipoArticulo entrada) {
        return servicio.guardar(ctx.empresaId(), ctx.nombreUsuario(), ctx.fechaActual(), clase(clase), entrada);
    }

    @DeleteMapping("/{clase}/{id}")
    public void eliminar(@PathVariable String clase, @PathVariable Long id) {
        servicio.eliminar(ctx.empresaId(), ctx.nombreUsuario(), ctx.fechaActual(), clase(clase), id);
    }

    @PostMapping("/{clase}/{id}/imagen")
    public TipoArticulo imagen(@PathVariable String clase, @PathVariable Long id, @RequestParam MultipartFile archivo) {
        TipoArticulo tipo = repo.findByEmpIdAndIdAndClase(ctx.empresaId(), id, clase(clase)).orElseThrow();
        tipo.setImagen(imagenes.guardar(ctx.empresaId(), "PRODUCTO".equals(clase(clase)) ? "PRODUCTOS" : "SERVICIOS",
                "tipos", "tipo-" + id, archivo));
        tipo.setUsuario(ctx.nombreUsuario());
        tipo.setFecha(ctx.fechaActual());
        return repo.save(tipo);
    }

    @GetMapping("/{clase}/{id}/imagen")
    public ResponseEntity<Resource> verImagen(@PathVariable String clase, @PathVariable Long id) {
        TipoArticulo tipo = repo.findByEmpIdAndIdAndClase(ctx.empresaId(), id, clase(clase)).orElseThrow();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(imagenes.cargar(ctx.empresaId(), "PRODUCTO".equals(clase(clase)) ? "PRODUCTOS" : "SERVICIOS",
                        "tipos", tipo.getImagen()));
    }

    private String clase(String valor) {
        String normalizada = valor.toUpperCase();
        if (!normalizada.matches("PRODUCTO|SERVICIO")) throw new IllegalArgumentException("Clase no válida");
        return normalizada;
    }
}
