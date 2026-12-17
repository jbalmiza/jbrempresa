package com.jbrempresa.backend.core.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validator;
import com.jbrempresa.backend.entity.Producto;

class ProteccionEntidadEntradaAdviceTest {
    @Test void conservaStockActualYRetiraSoloEmpresaYAuditoria() {
        Validator validator=mock(Validator.class);
        Producto producto=new Producto();
        producto.setEmpId(99L);producto.setProAct(true);
        producto.setProUsuMov("NO_FIABLE");producto.setProFecMov(LocalDateTime.now());
        producto.setProStoAct(50);producto.setProConSto(true);
        when(validator.validate(producto)).thenReturn(Set.of());

        new ProteccionEntidadEntradaAdvice(validator).afterBodyRead(producto,null,null,Producto.class,null);

        assertThat(producto.getProStoAct()).isEqualTo(50);
        assertThat(producto.getProConSto()).isTrue();
        assertThat(producto.getEmpId()).isNull();
        assertThat(producto.getProAct()).isNull();
        assertThat(producto.getProUsuMov()).isNull();
        assertThat(producto.getProFecMov()).isNull();
        verify(validator).validate(producto);
    }
}
