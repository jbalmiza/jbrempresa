package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import com.jbrempresa.backend.entity.Producto;

class DisponibilidadProductoTest {
    @Test void respetaLosDiasConfiguradosYConservaDisponibilidadAnterior() {
        Producto pollo = new Producto();
        pollo.setProDisSab(false);
        pollo.setProDisDom(true);
        assertThat(DisponibilidadProducto.enFecha(pollo, LocalDate.of(2026, 9, 26))).isFalse();
        assertThat(DisponibilidadProducto.enFecha(pollo, LocalDate.of(2026, 9, 27))).isTrue();
        pollo.setProDisDom(null);
        assertThat(DisponibilidadProducto.enFecha(pollo, LocalDate.of(2026, 9, 27))).isTrue();
    }
}
