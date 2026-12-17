package com.jbrempresa.backend.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.dto.productos.InventarioDtos;
import com.jbrempresa.backend.entity.MovimientoInventario;
import com.jbrempresa.backend.security.AccesoPerfilService;
import com.jbrempresa.backend.service.InventarioService;
import jakarta.validation.Valid;

/** Gestión de Inventario del módulo Productos: consulta de stock, movimientos, entradas, salidas y recuentos. */
@RestController
@RequestMapping("/inventario")
public class InventarioController {
    private final InventarioService inventario;
    private final ContextoOperacion contexto;
    private final AccesoPerfilService accesos;

    public InventarioController(InventarioService inventario, ContextoOperacion contexto, AccesoPerfilService accesos) {
        this.inventario = inventario; this.contexto = contexto; this.accesos = accesos;
    }

    @GetMapping("/{clase}")
    public List<InventarioDtos.Articulo> articulos(@PathVariable String clase) {
        autorizar();
        return inventario.articulos(contexto.empresaConsulta(null), clase);
    }

    @GetMapping("/movimientos")
    public List<MovimientoInventario> movimientos() {
        autorizar();
        return inventario.movimientos(contexto.empresaConsulta(null));
    }

    @GetMapping("/{clase}/{id}/movimientos")
    public List<MovimientoInventario> movimientosArticulo(@PathVariable String clase, @PathVariable Long id) {
        return inventario.movimientos(empresaOperacion(), clase, id);
    }

    @PostMapping("/{clase}/{id}/entrada")
    public MovimientoInventario entrada(@PathVariable String clase, @PathVariable Long id, @Valid @RequestBody InventarioDtos.Operacion operacion) {
        return inventario.operar(empresaOperacion(), clase, id, InventarioService.ENTRADA, operacion, contexto.nombreUsuario());
    }

    @PostMapping("/{clase}/{id}/salida")
    public MovimientoInventario salida(@PathVariable String clase, @PathVariable Long id, @Valid @RequestBody InventarioDtos.Operacion operacion) {
        return inventario.operar(empresaOperacion(), clase, id, InventarioService.SALIDA, operacion, contexto.nombreUsuario());
    }

    @PostMapping("/{clase}/{id}/recuento")
    public MovimientoInventario recuento(@PathVariable String clase, @PathVariable Long id, @Valid @RequestBody InventarioDtos.Recuento recuento) {
        return inventario.recontar(empresaOperacion(), clase, id, recuento, contexto.nombreUsuario());
    }

    private void autorizar() {
        if (!accesos.permite(contexto.usuarioActual(), "PRODUCTOS"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso a Productos no permitido.");
    }

    // Las operaciones sobre un artículo requieren una empresa concreta; el Administrador debe seleccionarla.
    private Long empresaOperacion() {
        autorizar();
        if (contexto.administradorGlobal() && contexto.empresaSeleccionada() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccione una empresa para operar el inventario.");
        return contexto.empresaId();
    }
}
