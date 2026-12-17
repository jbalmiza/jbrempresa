package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.entity.DocumentoVentaMovimiento;
import com.jbrempresa.backend.repository.DocumentoVentaMovimientoRepository;

class CatalogoEmpleadoPedidoTest {
    @Test void registraElAutorDelAltaParaQueElPedidoAparezcaEnSusVentas() throws Exception {
        CatalogoService catalogo=mock(CatalogoService.class,CALLS_REAL_METHODS);
        DocumentoVentaMovimientoRepository movimientos=mock(DocumentoVentaMovimientoRepository.class);
        Field campo=CatalogoService.class.getDeclaredField("movimientos");campo.setAccessible(true);campo.set(catalogo,movimientos);
        DocumentoVenta pedido=new DocumentoVenta();
        pedido.setEmpId(2L);pedido.setDovId(7L);pedido.setDovTip("PED");pedido.setDovNum("PED-000007");
        pedido.setPerId(10L);pedido.setDovFec(LocalDate.of(2026,9,30));pedido.setDovEst("EMITIDO");
        pedido.setDovImpTot(BigDecimal.TEN);

        catalogo.registrarAutorPedido(pedido,"empleado1");

        ArgumentCaptor<DocumentoVentaMovimiento> captor=ArgumentCaptor.forClass(DocumentoVentaMovimiento.class);
        verify(movimientos).save(captor.capture());
        DocumentoVentaMovimiento alta=captor.getValue();
        assertThat(alta.getEmpId()).isEqualTo(2L);
        assertThat(alta.getDovId()).isEqualTo(7L);
        assertThat(alta.getDvmTipMov()).isEqualTo("ALTA");
        assertThat(alta.getDvmUsuMov()).isEqualTo("empleado1");
    }

    @Test void rechazaElCatalogoDeOtraEmpresa() {
        CatalogoService catalogo=mock(CatalogoService.class,CALLS_REAL_METHODS);
        doReturn(new CatalogoService.ContextoPublico(3L,null)).when(catalogo).contexto("catalogo-ajeno");
        assertThatThrownBy(()->catalogo.pedirEmpleado("catalogo-ajeno",null,2L,"empleado1"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error->assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }

    @Test void elAltaAutenticadaDevuelveElPedidoYRegistraSuAutor() throws Exception {
        CatalogoService catalogo=mock(CatalogoService.class,CALLS_REAL_METHODS);
        DocumentoVentaMovimientoRepository movimientos=mock(DocumentoVentaMovimientoRepository.class);
        Field campo=CatalogoService.class.getDeclaredField("movimientos");campo.setAccessible(true);campo.set(catalogo,movimientos);
        var contexto=new CatalogoService.ContextoPublico(2L,null);
        doReturn(contexto).when(catalogo).contexto("catalogo-propio");
        DocumentoVenta pedido=new DocumentoVenta();pedido.setEmpId(2L);pedido.setDovId(7L);pedido.setDovTip("PED");
        pedido.setDovNum("PED-000007");pedido.setPerId(10L);pedido.setDovFec(LocalDate.of(2026,9,30));
        pedido.setDovEst("EMITIDO");pedido.setDovImpTot(BigDecimal.TEN);
        doReturn(pedido).when(catalogo).pedirDocumento(contexto,null);

        var salida=catalogo.pedirEmpleado("catalogo-propio",null,2L,"empleado1");

        assertThat(salida.numero()).isEqualTo("PED-000007");
        ArgumentCaptor<DocumentoVentaMovimiento> captor=ArgumentCaptor.forClass(DocumentoVentaMovimiento.class);
        verify(movimientos).save(captor.capture());
        assertThat(captor.getValue().getDvmUsuMov()).isEqualTo("empleado1");
    }
}
