package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import com.jbrempresa.backend.dto.ventas.CatalogoDtos;
import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.repository.*;

class CatalogoTamanoPedidoTest {
    @Test void cobraSoloIngredientesFueraDelCupoIncluido() {
        var parametros=mock(ParametroRepository.class);var productos=mock(ProductoRepository.class);
        var personas=mock(PersonaRepository.class);var documentos=mock(DocumentoVentaRepository.class);
        var detalles=mock(DocumentoVentaDetalleRepository.class);var numerador=mock(NumeradorDocumentoVentaService.class);
        var promociones=mock(PromocionCalculoService.class);var componentes=mock(ComponenteRepository.class);
        var relaciones=mock(ProductoComponenteRepository.class);
        var servicio=new CatalogoService(parametros,mock(EmpresaRepository.class),productos,mock(ServicioRepository.class),personas,
                documentos,detalles,mock(CatalogoPosicionRepository.class),numerador,mock(InventarioService.class),mock(MallaService.class),
                mock(TipoArticuloRepository.class),mock(AvisoAlertaService.class),mock(AsignacionPedidoService.class),
                mock(FacturacionPedidoService.class),relaciones,componentes,mock(PromocionRepository.class),promociones);
        Parametro activo=new Parametro();activo.setParAct(true);activo.setParVal("true");
        when(parametros.findByEmpIdAndParModIgnoreCaseAndParCodIgnoreCase(eq(3L),eq("PRODUCTOS"),anyString())).thenReturn(Optional.of(activo));
        Producto p=new Producto();p.setProId(7L);p.setProIdHis(1L);p.setProNom("Pizza");p.setProTipPro("PIZZAS");
        p.setProVisCat(true);p.setProPreFin(new BigDecimal("10"));p.setProPreIva(new BigDecimal("10"));
        p.setProMaxCmpAdi(2);p.setProCmpAdiIncl(1);
        when(productos.findByEmpIdAndProIdAndProActTrue(3L,7L)).thenReturn(Optional.of(p));
        when(relaciones.findByEmpIdAndProIdAndProIdHisOrderByPrcId(3L,7L,1L)).thenReturn(List.of());
        Componente primero=new Componente();primero.setCmpId(10L);primero.setCmpIdHis(1L);
        primero.setCmpNom("Atún");primero.setCmpPreAdi(new BigDecimal("2"));primero.setCmpIva(new BigDecimal("10"));
        Componente segundo=new Componente();segundo.setCmpId(11L);segundo.setCmpIdHis(1L);
        segundo.setCmpNom("Gambas");segundo.setCmpPreAdi(new BigDecimal("3"));segundo.setCmpIva(new BigDecimal("10"));
        when(componentes.findByEmpIdAndCmpActTrueOrderByCmpId(3L)).thenReturn(List.of(primero,segundo));
        Persona persona=new Persona();persona.setPerId(1L);persona.setPerTel("600000000");
        when(personas.buscarCoincidenciasExactas(3L,"","600000000","")).thenReturn(List.of(persona));
        when(documentos.save(any())).thenAnswer(i->{DocumentoVenta d=i.getArgument(0);d.setDovId(1L);return d;});
        when(numerador.siguiente(3L,"PED")).thenReturn("PED-1");
        when(promociones.calcular(eq(3L),anyList(),eq("CATALOGO"))).thenReturn(new PromocionCalculoService.Resultado(Map.of(),BigDecimal.ZERO,List.of()));
        var entrada=new CatalogoDtos.PedidoEntrada("Cliente","600000000",null,"DOMICILIO","Calle 1",null,
                List.of(new CatalogoDtos.LineaPedido("PRODUCTO",7L,1,null,List.of(10L,11L),null)));
        DocumentoVenta pedido=servicio.pedirDocumento(new CatalogoService.ContextoPublico(3L,null),entrada);
        assertThat(pedido.getDovImpTot()).isEqualByComparingTo("13.30");
        verify(promociones).calcular(eq(3L),argThat(ls->ls.size()==1 && ls.get(0).precioUnitario().compareTo(new BigDecimal("13.30"))==0),eq("CATALOGO"));
    }
    @Test void rechazaPedidoDeProductoNoDisponibleHoyAntesDeDescontarStock() {
        var parametros=mock(ParametroRepository.class);var productos=mock(ProductoRepository.class);
        var stock=mock(InventarioService.class);
        var servicio=new CatalogoService(parametros,mock(EmpresaRepository.class),productos,mock(ServicioRepository.class),
                mock(PersonaRepository.class),mock(DocumentoVentaRepository.class),mock(DocumentoVentaDetalleRepository.class),
                mock(CatalogoPosicionRepository.class),mock(NumeradorDocumentoVentaService.class),stock,mock(MallaService.class),
                mock(TipoArticuloRepository.class),mock(AvisoAlertaService.class),mock(AsignacionPedidoService.class),
                mock(FacturacionPedidoService.class),mock(ProductoComponenteRepository.class),mock(ComponenteRepository.class),
                mock(PromocionRepository.class),mock(PromocionCalculoService.class));
        Parametro activo=new Parametro();activo.setParAct(true);activo.setParVal("true");
        when(parametros.findByEmpIdAndParModIgnoreCaseAndParCodIgnoreCase(eq(3L),eq("PRODUCTOS"),anyString())).thenReturn(Optional.of(activo));
        Producto p=new Producto();p.setProId(7L);p.setProNom("Pollo asado");p.setProDisLun(false);p.setProDisMar(false);
        p.setProDisMie(false);p.setProDisJue(false);p.setProDisVie(false);p.setProDisSab(false);p.setProDisDom(false);
        when(productos.findByEmpIdAndProIdAndProActTrue(3L,7L)).thenReturn(Optional.of(p));
        var entrada=new CatalogoDtos.PedidoEntrada("Cliente","600000000",null,"DOMICILIO","Calle 1",null,
                List.of(new CatalogoDtos.LineaPedido("PRODUCTO",7L,1,null,List.of(),null)));
        assertThatThrownBy(()->servicio.pedirDocumento(new CatalogoService.ContextoPublico(3L,null),entrada))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class)
                .hasMessageContaining("Producto no disponible hoy");
        verifyNoInteractions(stock);
    }

    @org.junit.jupiter.params.ParameterizedTest @org.junit.jupiter.params.provider.ValueSource(booleans={false,true}) void conservaElTamanoYCalculaPedidoIvaYPromocionesConSuPrecio(boolean diferir) {
        var parametros=mock(ParametroRepository.class);var productos=mock(ProductoRepository.class);
        var personas=mock(PersonaRepository.class);var documentos=mock(DocumentoVentaRepository.class);
        var detalles=mock(DocumentoVentaDetalleRepository.class);var numerador=mock(NumeradorDocumentoVentaService.class);
        var promociones=mock(PromocionCalculoService.class);var stock=mock(InventarioService.class);
        var facturacion=mock(FacturacionPedidoService.class);
        var servicio=new CatalogoService(parametros,mock(EmpresaRepository.class),productos,mock(ServicioRepository.class),personas,
                documentos,detalles,mock(CatalogoPosicionRepository.class),numerador,stock,mock(MallaService.class),
                mock(TipoArticuloRepository.class),mock(AvisoAlertaService.class),mock(AsignacionPedidoService.class),facturacion,
                mock(ProductoComponenteRepository.class),mock(ComponenteRepository.class),mock(PromocionRepository.class),promociones);
        Parametro activo=new Parametro();activo.setParAct(true);activo.setParVal("true");
        when(parametros.findByEmpIdAndParModIgnoreCaseAndParCodIgnoreCase(eq(3L),eq("PRODUCTOS"),anyString())).thenReturn(Optional.of(activo));
        Producto p=new Producto();p.setProId(7L);p.setProIdHis(1L);p.setProNom("Pizza");p.setProTipPro("Pizzas");p.setProVisCat(true);
        p.setProPreFin(new BigDecimal("99"));p.setProPreGrande(new BigDecimal("11"));p.setProPreIva(new BigDecimal("10"));
        when(productos.findByEmpIdAndProIdAndProActTrue(3L,7L)).thenReturn(Optional.of(p));
        Persona persona=new Persona();persona.setPerId(1L);persona.setPerTel("600000000");
        when(personas.buscarCoincidenciasExactas(3L,"","600000000","")).thenReturn(List.of(persona));
        when(documentos.save(any())).thenAnswer(i->{DocumentoVenta d=i.getArgument(0);d.setDovId(1L);return d;});
        when(numerador.siguiente(3L,"PED")).thenReturn("PED-1");
        when(promociones.calcular(eq(3L),anyList(),eq("CATALOGO"))).thenReturn(new PromocionCalculoService.Resultado(Map.of(),BigDecimal.ZERO,List.of()));
        var entrada=new CatalogoDtos.PedidoEntrada("Cliente","600000000",null,"DOMICILIO","Calle 1",null,
                List.of(new CatalogoDtos.LineaPedido("PRODUCTO",7L,2,null,List.of(),"GRANDE")));
        DocumentoVenta pedido=diferir?servicio.reservarBizum(new CatalogoService.ContextoPublico(3L,null),entrada):servicio.pedirDocumento(new CatalogoService.ContextoPublico(3L,null),entrada);
        assertThat(pedido.getDovImpTot()).isEqualByComparingTo("22");
        assertThat(pedido.getDovImpSub()).isEqualByComparingTo("20");
        assertThat(pedido.getDovImpIva()).isEqualByComparingTo("2");
        var linea=ArgumentCaptor.forClass(DocumentoVentaDetalle.class);verify(detalles).save(linea.capture());
        assertThat(linea.getValue().getDvdNom()).isEqualTo("Pizza · Grande");
        assertThat(linea.getValue().getDvdPre()).isEqualByComparingTo("10");
        verify(promociones).calcular(eq(3L),argThat(ls->ls.size()==1 && ls.get(0).precioUnitario().compareTo(new BigDecimal("11"))==0),eq("CATALOGO"));
        verify(stock).sincronizarPedido(eq(pedido),anyList(),eq("CATALOGO"));
        assertThat(linea.getValue().getDvdTam()).isEqualTo("GRANDE");assertThat(linea.getValue().getDvdCmpSel()).isEmpty();
        if(diferir){assertThat(pedido.getDovEst()).isEqualTo("PENDIENTE_PAGO");verifyNoInteractions(facturacion);servicio.activarPedidoCobrado(pedido);verify(facturacion).generar(eq(pedido),anyList(),eq("REDSYS_BIZUM"));assertThat(pedido.getDovPag()).isTrue();}else verify(facturacion).generar(eq(pedido),anyList(),eq("CATALOGO"));
    }
}
