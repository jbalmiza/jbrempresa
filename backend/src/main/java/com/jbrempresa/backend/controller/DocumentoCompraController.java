package com.jbrempresa.backend.controller;
import java.util.*;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;
import com.jbrempresa.backend.service.DocumentoCompraService;import com.jbrempresa.backend.entity.*;import com.jbrempresa.backend.dto.compras.DocumentoCompraDtos.*;
@RestController @RequestMapping("/documentos-compra")
public class DocumentoCompraController {
 private final DocumentoCompraService servicio;public DocumentoCompraController(DocumentoCompraService servicio){this.servicio=servicio;}
 @GetMapping("/{tipo}") public List<Compra> consultar(@PathVariable String tipo,@RequestParam(defaultValue="false") boolean incluirBajas){return servicio.consultar(tipo,incluirBajas);}
 @PostMapping("/{tipo}") public Compra guardar(@PathVariable String tipo,@Valid @RequestBody Entrada e){return servicio.guardar(tipo,null,e);}
 @PutMapping("/{tipo}/{id}") public Compra actualizar(@PathVariable String tipo,@PathVariable Long id,@Valid @RequestBody Entrada e){return servicio.guardar(tipo,id,e);}
 @DeleteMapping("/{tipo}/{id}") public void eliminar(@PathVariable String tipo,@PathVariable Long id){servicio.eliminar(id,false);}
 @DeleteMapping("/{tipo}/{id}/completo") public void eliminarCompleto(@PathVariable String tipo,@PathVariable Long id){servicio.eliminar(id,true);}
 @PostMapping("/{tipo}/{id}/convertir") public Compra convertir(@PathVariable Long id){return servicio.convertir(id);}
 @PostMapping("/{tipo}/{id}/baja") public Compra baja(@PathVariable Long id){return servicio.cambiarActivo(id,false);}
 @PostMapping("/{tipo}/{id}/reactivar") public Compra reactivar(@PathVariable Long id){return servicio.cambiarActivo(id,true);}
 @GetMapping("/{tipo}/{id}/historico") public List<CompraMovimiento> historico(@PathVariable Long id){return servicio.historico(id);}
 @GetMapping("/PED/{id}/recibidas") public Map<Long,Integer> recibidas(@PathVariable Long id){return servicio.recibidas(id);}
 @PostMapping("/PED/{id}/recibir") public Compra recibir(@PathVariable Long id,@Valid @RequestBody Recepcion e){return servicio.recibir(id,e);}
 @PostMapping("/facturar") public Compra facturar(@Valid @RequestBody Factura e){return servicio.facturar(e);}
 @GetMapping("/PED/{id}/cambios") public Map<String,Object> cambios(@PathVariable Long id){return servicio.cambios(id);}
 @PostMapping("/PED/{id}/aceptar") public Compra aceptar(@PathVariable Long id,@Valid @RequestBody Aceptacion e){return servicio.aceptar(id,e.revision());}
}
