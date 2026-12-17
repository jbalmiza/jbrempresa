package com.jbrempresa.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.entity.Adjunto;
import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.repository.*;
import com.jbrempresa.backend.service.ImagenService;

class AdjuntoEmpleadoVentasTest {
    private final ContextoOperacion contexto=mock(ContextoOperacion.class);
    private final AdjuntoRepository adjuntos=mock(AdjuntoRepository.class);
    private final DocumentoVentaRepository documentos=mock(DocumentoVentaRepository.class);
    private final AdjuntoController controller=new AdjuntoController(adjuntos,mock(ParametroRepository.class),
            mock(ProductoRepository.class),mock(PromocionRepository.class),mock(ServicioRepository.class),
            mock(EmpresaRepository.class),mock(TipoArticuloRepository.class),mock(ImagenService.class),contexto,documentos);

    @Test void limitaConsultaYArchivosAUnPedidoPropio() {
        when(contexto.empleado()).thenReturn(true);
        when(contexto.empresaId()).thenReturn(2L);
        when(contexto.nombreUsuario()).thenReturn("empleado1");
        DocumentoVenta propio=new DocumentoVenta();
        when(documentos.pedidoCreadoPor(2L,3L,"empleado1")).thenReturn(Optional.of(propio));
        when(adjuntos.findByEmpIdAndAdjModIgnoreCaseAndAdjTipRegIgnoreCaseAndAdjRegIdOrderByAdjId(2L,"VENTAS","PED",3L))
                .thenReturn(List.of());
        assertThat(controller.consultar("VENTAS","PED",3L)).isEmpty();
        assertThatThrownBy(()->controller.consultar("VENTAS","PED",4L)).isInstanceOfSatisfying(
                ResponseStatusException.class,e->assertThat(e.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        assertThatThrownBy(()->controller.consultar("COMPRAS","PED",3L)).isInstanceOfSatisfying(
                ResponseStatusException.class,e->assertThat(e.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));

        Adjunto ajeno=new Adjunto();ajeno.setAdjMod("VENTAS");ajeno.setAdjTipReg("PED");ajeno.setAdjRegId(4L);
        when(adjuntos.findByEmpIdAndAdjId(2L,9L)).thenReturn(Optional.of(ajeno));
        assertThatThrownBy(()->controller.obtenerContenido(9L,"RUTA_DOCUMENTOS_VENTAS",false)).isInstanceOfSatisfying(
                ResponseStatusException.class,e->assertThat(e.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
