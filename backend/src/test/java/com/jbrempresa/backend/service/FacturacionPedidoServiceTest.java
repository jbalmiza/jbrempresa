package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.entity.DocumentoVentaDetalle;
import com.jbrempresa.backend.repository.DocumentoVentaDetalleRepository;
import com.jbrempresa.backend.repository.DocumentoVentaRepository;

class FacturacionPedidoServiceTest {
    private final DocumentoVentaRepository documentos = mock(DocumentoVentaRepository.class);
    private final DocumentoVentaDetalleRepository detalles = mock(DocumentoVentaDetalleRepository.class);
    private final NumeradorDocumentoVentaService numerador = mock(NumeradorDocumentoVentaService.class);
    private final ConfiguracionDocumentosVentaService configuracion = mock(ConfiguracionDocumentosVentaService.class);
    private final FacturacionPedidoService servicio = new FacturacionPedidoService(documentos, detalles, numerador, configuracion);
    private final List<DocumentoVenta> guardados = new ArrayList<>();

    @BeforeEach
    void preparar() {
        AtomicLong ids = new AtomicLong(100);
        when(documentos.save(any())).thenAnswer(i -> { DocumentoVenta d = i.getArgument(0); d.setDovId(ids.getAndIncrement()); guardados.add(d); return d; });
        when(numerador.siguiente(eq(5L), anyString())).thenAnswer(i -> i.getArgument(1) + "-000001");
        when(configuracion.tipoFactura(5L)).thenReturn("NORMAL");
    }

    @Test
    void conAlbaranesGeneraLaCadenaPedidoAlbaranFactura() {
        albaranes(true);
        DocumentoVenta factura = servicio.generar(pedido(), List.of(linea()), "jefe5");
        assertThat(guardados).extracting(DocumentoVenta::getDovTip).containsExactly("ALB", "FAC");
        DocumentoVenta albaran = guardados.get(0);
        assertThat(albaran.getDovIdOri()).isEqualTo(40L);
        assertThat(albaran.getDovIdRai()).isEqualTo(40L);
        assertThat(albaran.getDovTipFac()).isNull();
        assertThat(factura.getDovIdOri()).isEqualTo(albaran.getDovId());
        assertThat(factura.getDovTipFac()).isEqualTo("NORMAL");
        verify(detalles, times(2)).save(argThat(l -> "GRANDE".equals(l.getDvdTam())));
    }

    @Test
    void sinAlbaranesLaFacturaSucedeAlPedido() {
        albaranes(false);
        DocumentoVenta factura = servicio.generar(pedido(), List.of(linea()), "jefe5");
        assertThat(guardados).extracting(DocumentoVenta::getDovTip).containsExactly("FAC");
        assertThat(factura.getDovIdOri()).isEqualTo(40L);
    }

    @Test
    void noDuplicaDocumentosYaGenerados() {
        albaranes(true);
        DocumentoVenta albaran = new DocumentoVenta(); albaran.setDovId(41L); albaran.setDovTip("ALB"); albaran.setDovIdOri(40L); albaran.setDovIdRai(40L); albaran.setEmpId(5L);
        when(documentos.findByEmpIdAndDovIdRai(5L, 40L)).thenReturn(List.of(albaran));
        DocumentoVenta factura = servicio.generar(pedido(), List.of(linea()), "jefe5");
        assertThat(guardados).extracting(DocumentoVenta::getDovTip).containsExactly("FAC");
        assertThat(factura.getDovIdOri()).isEqualTo(41L);

        DocumentoVenta existente = new DocumentoVenta(); existente.setDovTip("FAC");
        when(documentos.findByEmpIdAndDovIdRai(5L, 40L)).thenReturn(List.of(albaran, existente));
        assertThat(servicio.generar(pedido(), List.of(linea()), "jefe5")).isNull();
    }

    @Test
    void elAlbaranPasaAEntregadoCuandoTerminaElPedido() {
        DocumentoVenta albaran = new DocumentoVenta(); albaran.setDovId(41L); albaran.setDovTip("ALB"); albaran.setDovIdOri(40L); albaran.setDovEst("BORRADOR");
        when(documentos.findByEmpIdAndDovIdRai(5L, 40L)).thenReturn(List.of(albaran));
        DocumentoVenta pedido = pedido();
        pedido.setDovEst("FINALIZADO"); pedido.setDovMod("DOMICILIO");
        servicio.sincronizarAlbaran(pedido, "jefe5");
        assertThat(albaran.getDovEst()).isEqualTo("BORRADOR");
        pedido.setDovEst("ENTREGADO");
        servicio.sincronizarAlbaran(pedido, "jefe5");
        assertThat(albaran.getDovEst()).isEqualTo("ENTREGADO");
        pedido.setDovEst("EN_CURSO"); pedido.setDovMod(null);
        servicio.sincronizarAlbaran(pedido, "jefe5");
        assertThat(albaran.getDovEst()).isEqualTo("BORRADOR");
        pedido.setDovEst("FINALIZADO");
        servicio.sincronizarAlbaran(pedido, "jefe5");
        assertThat(albaran.getDovEst()).isEqualTo("ENTREGADO");
    }

    private void albaranes(boolean activos) {
        when(configuracion.obtener(5L)).thenReturn(new ConfiguracionDocumentosVentaService.Configuracion(false, activos, "NORMAL", false));
    }

    private DocumentoVenta pedido() {
        DocumentoVenta p = new DocumentoVenta(); p.setEmpId(5L); p.setDovId(40L); p.setDovIdRai(40L); p.setDovTip("PED"); p.setDovNum("PED-000040");
        p.setPerId(3L); p.setDovOri("INTERNO"); p.setDovImpTot(new BigDecimal("121")); p.setDovPag(false);
        return p;
    }

    private DocumentoVentaDetalle linea() {
        DocumentoVentaDetalle l = new DocumentoVentaDetalle(); l.setDvdTipLin("P"); l.setProId(7L); l.setDvdNom("Ventana"); l.setDvdCan(1);
        l.setDvdPre(BigDecimal.TEN); l.setDvdDes(BigDecimal.ZERO); l.setDvdIva(new BigDecimal("21")); l.setDvdImp(new BigDecimal("12.10")); l.setDvdTam("GRANDE");
        return l;
    }
}
