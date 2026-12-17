package com.jbrempresa.backend.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.dto.ventas.CatalogoDtos.TamanoPrecio;
import com.jbrempresa.backend.entity.Producto;

/** Tarifas finales de los tamaños de un producto, compartidas por catálogo y pedidos. */
public final class PreciosTamanoProducto {
    private PreciosTamanoProducto() {}

    private enum Tamano {
        PORCION("Porción", Producto::getProPrePorcion),
        MEDIA("Media", Producto::getProPreMedia),
        ENTERA("Entera", Producto::getProPreEntera),
        PEQUENA("Pequeña", Producto::getProPrePequena),
        MEDIANA("Mediana", Producto::getProPreMediana),
        GRANDE("Grande", Producto::getProPreGrande),
        XL("XL", Producto::getProPreXl);

        final String nombre;
        final Function<Producto, BigDecimal> precio;
        Tamano(String nombre, Function<Producto, BigDecimal> precio) {
            this.nombre = nombre;
            this.precio = precio;
        }
    }

    public static List<String> codigos() { return Arrays.stream(Tamano.values()).map(Enum::name).toList(); }

    public static void validar(Producto producto) {
        for (Tamano tamano : Tamano.values()) {
            BigDecimal precio = tamano.precio.apply(producto);
            if (precio != null && (precio.signum() <= 0 || precio.stripTrailingZeros().scale() > 2
                    || precio.compareTo(new BigDecimal("999999999999.99")) > 0)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El precio de " + tamano.nombre + " debe ser mayor que cero y tener como máximo dos decimales. Deje el campo vacío para no ofrecerlo.");
            }
        }
    }

    public static List<TamanoPrecio> opciones(Producto producto) {
        return Arrays.stream(Tamano.values())
                .filter(t -> t.precio.apply(producto) != null && t.precio.apply(producto).signum() > 0)
                .map(t -> new TamanoPrecio(t.name(), t.nombre, t.precio.apply(producto))).toList();
    }

    public static BigDecimal precioCatalogo(Producto producto) {
        return opciones(producto).stream().map(TamanoPrecio::precio).min(BigDecimal::compareTo)
                .orElse(producto.getProPreFin());
    }

    public static BigDecimal precioSeleccionado(Producto producto, String codigo) {
        List<TamanoPrecio> opciones = opciones(producto);
        if (codigo == null && opciones.isEmpty()) return producto.getProPreFin();
        return opciones.stream().filter(t -> t.codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Seleccione un tamaño con precio disponible para " + producto.getProNom() + ".")).precio();
    }

    public static String nombreSeleccionado(Producto producto, String codigo) {
        precioSeleccionado(producto, codigo);
        return codigo == null ? producto.getProNom() : producto.getProNom() + " · " + Tamano.valueOf(codigo).nombre;
    }
}
