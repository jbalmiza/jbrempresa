package com.jbrempresa.backend.dto.compras;
import java.math.BigDecimal;import java.time.LocalDate;import java.util.List;import jakarta.validation.Valid;import jakarta.validation.constraints.*;
public final class DocumentoCompraDtos {
 private DocumentoCompraDtos(){}
 public record Linea(Long id,Long proId,Long serId,Long cmpId,@Size(max=200) String nombre,@Size(max=250) String observaciones,@NotNull @Positive Integer cantidad,@NotNull @PositiveOrZero BigDecimal precio,@NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal descuento,@NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal iva){}
 public record Entrada(@NotNull @Positive Long perId,@NotNull LocalDate fecha,@Size(max=100) String numeroProveedor,@Size(max=500) String observaciones,Long version,@NotEmpty List<@Valid Linea> detalles){}
 public record RecepcionLinea(@NotNull Long lineaId,@NotNull @Positive Integer cantidad,Long productoDestinoId,Long componenteDestinoId){}
 public record Recepcion(@NotNull LocalDate fecha,@Size(max=100) String numeroProveedor,@NotEmpty List<@Valid RecepcionLinea> lineas){}
 public record Factura(@NotNull LocalDate fecha,@NotBlank @Size(max=100) String numeroProveedor,@NotEmpty List<@NotNull Long> albaranes){}
 public record Aceptacion(@NotBlank String revision){}
}
