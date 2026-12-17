package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.config.ConfiguracionInventarioProductosService;
import com.jbrempresa.backend.dto.productos.InventarioDtos;
import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.repository.*;
import jakarta.persistence.EntityManager;

class InventarioServiceTest {
    private final ProductoRepository productos = mock(ProductoRepository.class);
    private final ComponenteRepository componentes = mock(ComponenteRepository.class);
    private final ProductoComponenteRepository recetas = mock(ProductoComponenteRepository.class);
    private final MovimientoInventarioRepository movimientos = mock(MovimientoInventarioRepository.class);
    private final ConfiguracionInventarioProductosService factores = mock(ConfiguracionInventarioProductosService.class);
    private final InventarioService servicio = new InventarioService(productos, componentes, recetas, movimientos, factores);
    private Producto pizza;
    private Componente queso, bacon;

    @BeforeEach
    void preparar() {
        ReflectionTestUtils.setField(servicio, "em", mock(EntityManager.class));
        when(movimientos.save(any())).thenAnswer(i -> i.getArgument(0));
        pizza = new Producto(); pizza.setEmpId(3L); pizza.setProId(7L); pizza.setProIdHis(2L); pizza.setProNom("Pizza");
        pizza.setProConSto(true); pizza.setProStoAct(10);
        queso = componente(1L, "Queso", "5", null);
        bacon = componente(5L, "Bacon", "1", "0.05");
        when(productos.findByEmpIdAndProIdAndProActTrue(3L, 7L)).thenReturn(Optional.of(pizza));
        when(componentes.findByEmpIdAndCmpIdAndCmpActTrue(3L, 1L)).thenReturn(Optional.of(queso));
        when(componentes.findByEmpIdAndCmpIdAndCmpActTrue(3L, 5L)).thenReturn(Optional.of(bacon));
        ProductoComponente receta = new ProductoComponente(); receta.setCmpId(1L); receta.setPrcCan(new BigDecimal("0.2"));
        when(recetas.findByEmpIdAndProIdAndProIdHisOrderByPrcId(3L, 7L, 2L)).thenReturn(List.of(receta));
        when(factores.factor(3L, "GRANDE")).thenReturn(new BigDecimal("1.5"));
        when(factores.factor(eq(3L), isNull())).thenReturn(BigDecimal.ONE);
    }

    @Test
    void consumoAplicaRecetaExtrasYFactorDeTamano() {
        var consumo = servicio.consumoLineas(3L, List.of(linea(2, "GRANDE", "1,5")));
        assertThat(consumo).extracting(InventarioService.Consumo::clase, InventarioService.Consumo::articulo).containsExactly(
                tuple("PRODUCTO", 7L), tuple("COMPONENTE", 1L), tuple("COMPONENTE", 5L));
        assertThat(consumo.get(0).cantidad()).isEqualByComparingTo("2");
        assertThat(consumo.get(1).cantidad()).isEqualByComparingTo("0.6");
        assertThat(consumo.get(2).cantidad()).isEqualByComparingTo("0.15");
    }

    @Test
    void componenteQuitadoNoSeConsume() {
        var consumo = servicio.consumoLineas(3L, List.of(linea(1, null, "")));
        assertThat(consumo).extracting(InventarioService.Consumo::clase).containsExactly("PRODUCTO");
    }

    @Test
    void modificarPedidoSoloMueveLaDiferencia() {
        when(movimientos.findByEmpIdAndMviDocTipAndMviDocId(3L, "PED_VENTA", 40L)).thenReturn(List.of(
                movimiento("PRODUCTO", 7L, "-2"), movimiento("COMPONENTE", 1L, "-0.4")));
        servicio.sincronizarPedido(pedido(true), List.of(linea(3, null, null)), "jefe");
        assertThat(pizza.getProStoAct()).isEqualTo(9);
        assertThat(queso.getCmpStoAct()).isEqualByComparingTo("4.8");
        verify(movimientos, times(2)).save(argThat(m -> "VENTA".equals(m.getMviCau()) && "PED-40".equals(m.getMviDocNum())));
    }

    @Test
    void pedidoInactivoDevuelveLoConsumido() {
        when(movimientos.findByEmpIdAndMviDocTipAndMviDocId(3L, "PED_VENTA", 40L)).thenReturn(List.of(movimiento("PRODUCTO", 7L, "-2")));
        servicio.sincronizarPedido(pedido(false), List.of(linea(2, null, null)), "jefe");
        assertThat(pizza.getProStoAct()).isEqualTo(12);
        verify(movimientos).save(argThat(m -> "ANULACION_VENTA".equals(m.getMviCau()) && "ENTRADA".equals(m.getMviTip())));
    }

    @Test
    void sinStockDeComponenteSeBloqueaLaVenta() {
        queso.setCmpStoAct(new BigDecimal("0.1"));
        assertThatThrownBy(() -> servicio.sincronizarPedido(pedido(true), List.of(linea(1, null, null)), "jefe"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Queso");
    }

    @Test
    void componenteSinControlNoMueveStock() {
        queso.setCmpConSto(false);
        servicio.sincronizarPedido(pedido(true), List.of(linea(1, null, null)), "jefe");
        assertThat(queso.getCmpStoAct()).isEqualByComparingTo("5");
        verify(movimientos, times(1)).save(any());
    }

    @Test
    void recuentoRegistraLaDiferenciaYSalidaManualExigeStock() {
        var m = servicio.recontar(3L, "componente", 1L, new InventarioDtos.Recuento(new BigDecimal("3.25"), "Cámara"), "jefe");
        assertThat(m.getMviCan()).isEqualByComparingTo("-1.75");
        assertThat(m.getMviCau()).isEqualTo("RECUENTO");
        assertThat(queso.getCmpStoAct()).isEqualByComparingTo("3.25");
        assertThatThrownBy(() -> servicio.operar(3L, "PRODUCTO", 7L, "SALIDA", new InventarioDtos.Operacion(new BigDecimal("11"), "MERMA", null), "jefe"))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> servicio.operar(3L, "PRODUCTO", 7L, "SALIDA", new InventarioDtos.Operacion(new BigDecimal("1.5"), "MERMA", null), "jefe"))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> servicio.operar(3L, "PRODUCTO", 7L, "ENTRADA", new InventarioDtos.Operacion(BigDecimal.ONE, "MERMA", null), "jefe"))
                .isInstanceOf(ResponseStatusException.class);
    }

    private Componente componente(Long id, String nombre, String stock, String extra) {
        Componente c = new Componente(); c.setEmpId(3L); c.setCmpId(id); c.setCmpNom(nombre); c.setCmpConSto(true);
        c.setCmpStoAct(new BigDecimal(stock)); c.setCmpCanExt(extra == null ? null : new BigDecimal(extra));
        return c;
    }

    private DocumentoVentaDetalle linea(int cantidad, String tamano, String seleccion) {
        DocumentoVentaDetalle l = new DocumentoVentaDetalle(); l.setDvdTipLin("P"); l.setProId(7L); l.setDvdCan(cantidad);
        l.setDvdTam(tamano); l.setDvdCmpSel(seleccion);
        return l;
    }

    private DocumentoVenta pedido(boolean activo) {
        DocumentoVenta d = new DocumentoVenta(); d.setEmpId(3L); d.setDovId(40L); d.setDovNum("PED-40"); d.setDovTip("PED"); d.setDovAct(activo);
        return d;
    }

    private MovimientoInventario movimiento(String clase, Long id, String cantidad) {
        MovimientoInventario m = new MovimientoInventario(); m.setMviCla(clase); m.setMviArtId(id); m.setMviCan(new BigDecimal(cantidad));
        return m;
    }
}
