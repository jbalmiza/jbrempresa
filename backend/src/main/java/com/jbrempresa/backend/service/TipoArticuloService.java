package com.jbrempresa.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.entity.TipoArticulo;
import com.jbrempresa.backend.repository.ProductoRepository;
import com.jbrempresa.backend.repository.TipoArticuloRepository;

@Service
public class TipoArticuloService {
    private static final BigDecimal PRECIO_INICIAL = new BigDecimal("10.00");
    private final TipoArticuloRepository tipos;
    private final ProductoRepository productos;
    private final ProductoService productoService;

    public TipoArticuloService(TipoArticuloRepository tipos, ProductoRepository productos, ProductoService productoService) {
        this.tipos = tipos;
        this.productos = productos;
        this.productoService = productoService;
    }

    @Transactional
    public TipoArticulo guardar(Long empresa, String usuario, LocalDateTime fecha, String clase, TipoArticulo entrada) {
        String nombre = entrada.getNombre() == null ? "" : entrada.getNombre().trim();
        if (nombre.isBlank() || nombre.length() > 80) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indique un nombre de tipo de hasta 80 caracteres.");
        TipoArticulo tipo;
        if (entrada.getId() == null) {
            tipo = tipos.findByEmpIdAndClaseAndNombreIgnoreCase(empresa, clase, nombre).stream().findFirst()
                    .orElseGet(TipoArticulo::new);
            if (Boolean.TRUE.equals(tipo.getActivo()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un tipo activo con ese nombre.");
            if (tipo.getId() != null) tipo.setProductoBaseId(null);
        } else {
            tipo = tipos.findByEmpIdAndIdAndClase(empresa, entrada.getId(), clase).orElseThrow();
        }
        if (tipo.getId() != null && !Boolean.TRUE.equals(tipo.getActivo()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El tipo está eliminado.");
        String nombreAnterior = tipo.getNombre();
        if ("PRODUCTO".equals(clase) && nombreAnterior != null && !nombreAnterior.equalsIgnoreCase(nombre)) {
            if (otrosProductos(empresa, nombreAnterior, tipo.getProductoBaseId()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El tipo tiene otros productos. Cambie su tipo antes de renombrarlo.");
        }
        tipo.setEmpId(empresa);
        tipo.setClase(clase);
        tipo.setNombre(nombre);
        tipo.setActivo(true);
        tipo.setUsuario(usuario);
        tipo.setFecha(fecha);
        tipos.saveAndFlush(tipo);
        if ("PRODUCTO".equals(clase)) {
            if (tipo.getProductoBaseId() == null) {
                Producto existente = productos.findByEmpIdAndProActTrueOrderByProId(empresa).stream()
                        .filter(p -> nombre.equalsIgnoreCase(p.getProTipPro()) && nombreBase(nombre).equalsIgnoreCase(p.getProNom()))
                        .findFirst().orElse(null);
                tipo.setProductoBaseId(existente == null ? crearBase(empresa, usuario, tipo).getProId() : existente.getProId());
            } else if (nombreAnterior != null && !nombreAnterior.equals(nombre)) {
                Producto actual = productoService.obtener(empresa, tipo.getProductoBaseId());
                Producto editado = new Producto();
                BeanUtils.copyProperties(actual, editado);
                editado.setProTipPro(nombre);
                if (nombreBase(nombreAnterior).equalsIgnoreCase(actual.getProNom())) editado.setProNom(nombreBase(nombre));
                productoService.actualizar(empresa, usuario, editado);
            }
        }
        return tipos.save(tipo);
    }

    @Transactional
    public void eliminar(Long empresa, String usuario, LocalDateTime fecha, String clase, Long id) {
        TipoArticulo tipo = tipos.findByEmpIdAndIdAndClase(empresa, id, clase).orElseThrow();
        if (!Boolean.TRUE.equals(tipo.getActivo())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo no encontrado.");
        if ("PRODUCTO".equals(clase)) {
            if (otrosProductos(empresa, tipo.getNombre(), tipo.getProductoBaseId()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El tipo tiene otros productos. Elimínelos o cambie su tipo antes de eliminarlo.");
            if (tipo.getProductoBaseId() != null) productoService.eliminar(empresa, tipo.getProductoBaseId());
        }
        tipo.setActivo(false);
        tipo.setUsuario(usuario);
        tipo.setFecha(fecha);
        tipos.save(tipo);
    }

    private boolean otrosProductos(Long empresa, String nombre, Long baseId) {
        return productos.findByEmpIdAndProActTrueOrderByProId(empresa).stream()
                .anyMatch(p -> nombre.equalsIgnoreCase(p.getProTipPro()) && !p.getProId().equals(baseId));
    }

    private Producto crearBase(Long empresa, String usuario, TipoArticulo tipo) {
        Producto base = new Producto();
        base.setProTipPro(tipo.getNombre());
        base.setProNom(nombreBase(tipo.getNombre()));
        base.setProCat(tipo.getNombre());
        base.setProSubCat(tipo.getNombre());
        base.setProMar("Propio");
        base.setProPreCom(BigDecimal.ZERO);
        base.setProIvaCom(BigDecimal.ZERO);
        base.setProPreVen(PRECIO_INICIAL);
        base.setProPreIva(BigDecimal.ZERO);
        base.setProPreFin(PRECIO_INICIAL);
        base.setProStoAct(0);
        base.setProStoMin(0);
        base.setProConSto(false);
        base.setProUniMed("unidad");
        // La Base nace oculta en el catálogo; cada empresa decide si la publica.
        base.setProVisCat(false);
        base.setProOrdCat(1);
        base.setProCauMov("Alta automática del producto Base del tipo " + tipo.getNombre());
        return productoService.guardar(empresa, usuario, base);
    }

    public static String nombreBase(String nombre) {
        String valor = nombre.trim().toLowerCase(Locale.ROOT);
        String singular = switch (valor) {
            case "pizzas" -> "pizza";
            case "hamburguesas" -> "hamburguesa";
            case "bocadillos" -> "bocadillo";
            case "ensaladas" -> "ensalada";
            case "guarniciones" -> "guarnición";
            case "pollos asados" -> "pollo asado";
            case "raciones" -> "ración";
            case "sandwiches" -> "sándwich";
            case "carnes" -> "carne";
            case "pescados" -> "pescado";
            case "entrantes" -> "entrante";
            case "postres" -> "postre";
            case "repuestos" -> "repuesto";
            case "ingredientes" -> "ingrediente";
            case "consumibles" -> "consumible";
            default -> valor.endsWith("s") && valor.length() > 1 ? valor.substring(0, valor.length() - 1) : valor;
        };
        return singular.substring(0, 1).toUpperCase(Locale.ROOT) + singular.substring(1) + " Base";
    }
}
