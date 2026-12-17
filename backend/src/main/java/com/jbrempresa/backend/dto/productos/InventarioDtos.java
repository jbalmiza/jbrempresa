package com.jbrempresa.backend.dto.productos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class InventarioDtos {
    private InventarioDtos() {}

    /** Producto o componente con control de stock, tal como lo presenta Gestión de Inventario. */
    public record Articulo(
            Long empId, String clase, Long artId, Long artIdHis, String nombre, String tipo, String categoria,
            String unidad, String ubicacion, BigDecimal stockActual, BigDecimal stockMinimo, String estado,
            String tipMov, String cauMov, String usuMov,
            @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss") LocalDateTime fecMov, Boolean act) {}

    public record Operacion(
            @NotNull BigDecimal cantidad,
            @NotBlank @Size(max = 30) String causa,
            @Size(max = 500) String observaciones) {}

    public record Recuento(
            @NotNull BigDecimal stockContado,
            @Size(max = 500) String observaciones) {}
}
