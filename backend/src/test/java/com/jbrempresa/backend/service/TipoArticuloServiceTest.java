package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.entity.TipoArticulo;
import com.jbrempresa.backend.repository.ProductoRepository;
import com.jbrempresa.backend.repository.TipoArticuloRepository;

class TipoArticuloServiceTest {
    private final TipoArticuloRepository tipos = mock(TipoArticuloRepository.class);
    private final ProductoRepository productos = mock(ProductoRepository.class);
    private final ProductoService productoService = mock(ProductoService.class);
    private final TipoArticuloService servicio = new TipoArticuloService(tipos, productos, productoService);
    private final LocalDateTime fecha = LocalDateTime.of(2026, 9, 28, 12, 0);

    @Test
    void altaCreaBaseActivaYVisibleConDiezEuros() {
        TipoArticulo entrada = new TipoArticulo();
        entrada.setNombre("PIZZAS");
        when(tipos.findByEmpIdAndClaseAndNombreIgnoreCase(1L, "PRODUCTO", "PIZZAS")).thenReturn(List.of());
        when(tipos.saveAndFlush(any())).thenAnswer(inv -> {
            TipoArticulo tipo = inv.getArgument(0);
            tipo.setId(50L);
            return tipo;
        });
        when(productos.findByEmpIdAndProActTrueOrderByProId(1L)).thenReturn(List.of());
        when(productoService.guardar(eq(1L), eq("jefe"), any())).thenAnswer(inv -> {
            Producto base = inv.getArgument(2);
            assertThat(base.getProNom()).isEqualTo("Pizza Base");
            assertThat(base.getProTipPro()).isEqualTo("PIZZAS");
            assertThat(base.getProPreFin()).isEqualByComparingTo("10.00");
            assertThat(base.getProVisCat()).isTrue();
            assertThat(base.getProOrdCat()).isEqualTo(1);
            base.setProId(300L);
            return base;
        });
        when(tipos.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TipoArticulo creado = servicio.guardar(1L, "jefe", fecha, "PRODUCTO", entrada);

        assertThat(creado.getProductoBaseId()).isEqualTo(300L);
        assertThat(creado.getActivo()).isTrue();
        verify(productoService).guardar(eq(1L), eq("jefe"), any());
    }

    @Test
    void borrarTipoRetiraSoloSuBaseYBloqueaSiHayOtrosProductos() {
        TipoArticulo tipo = new TipoArticulo();
        tipo.setId(50L);
        tipo.setNombre("PIZZAS");
        tipo.setActivo(true);
        tipo.setProductoBaseId(300L);
        when(tipos.findByEmpIdAndIdAndClase(1L, 50L, "PRODUCTO")).thenReturn(Optional.of(tipo));
        Producto base = new Producto(); base.setProId(300L); base.setProTipPro("PIZZAS");
        Producto otra = new Producto(); otra.setProId(301L); otra.setProTipPro("PIZZAS");
        when(productos.findByEmpIdAndProActTrueOrderByProId(1L)).thenReturn(List.of(base, otra), List.of(base));

        assertThatThrownBy(() -> servicio.eliminar(1L, "jefe", fecha, "PRODUCTO", 50L))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("otros productos");
        verify(productoService, never()).eliminar(anyLong(), anyLong());

        servicio.eliminar(1L, "jefe", fecha, "PRODUCTO", 50L);
        verify(productoService).eliminar(1L, 300L);
        assertThat(tipo.getActivo()).isFalse();
    }
}
