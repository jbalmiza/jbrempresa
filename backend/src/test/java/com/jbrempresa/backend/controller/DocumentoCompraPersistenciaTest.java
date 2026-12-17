package com.jbrempresa.backend.controller;
import static org.assertj.core.api.Assertions.*;import static org.mockito.Mockito.*;
import java.math.BigDecimal;import java.time.*;import java.util.*;
import org.junit.jupiter.api.*;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;import org.springframework.context.annotation.*;import org.springframework.test.context.bean.override.mockito.MockitoBean;
import jakarta.persistence.EntityManager;import tools.jackson.databind.ObjectMapper;import tools.jackson.databind.json.JsonMapper;
import com.jbrempresa.backend.core.context.ContextoOperacion;import com.jbrempresa.backend.security.AccesoPerfilService;
import com.jbrempresa.backend.entity.*;import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.service.*;import com.jbrempresa.backend.dto.compras.DocumentoCompraDtos.*;
@DataJpaTest @Import({DocumentoCompraService.class,DocumentoCompraPersistenciaTest.JsonConfig.class})
class DocumentoCompraPersistenciaTest {
 @org.springframework.boot.test.context.TestConfiguration static class JsonConfig {@Bean ObjectMapper mapper(){return JsonMapper.builder().findAndAddModules().build();}}
 @Autowired DocumentoCompraService servicio;@Autowired CompraRepository compras;@Autowired CompraDetalleRepository detalles;@Autowired CompraMovimientoRepository movimientos;@Autowired EntityManager em;
 @MockitoBean ContextoOperacion contexto;@MockitoBean AccesoPerfilService permisos;@MockitoBean PersonaRepository personas;@MockitoBean ProductoRepository productos;@MockitoBean ServicioRepository servicios;@MockitoBean ProductoService stock;
 @BeforeEach void preparar(){when(contexto.empresaId()).thenReturn(3L);when(contexto.empresaConsulta(null)).thenReturn(3L);when(contexto.nombreUsuario()).thenReturn("prueba");when(contexto.fechaActual()).thenReturn(LocalDateTime.now());when(permisos.permite(any(),eq("COMPRAS"))).thenReturn(true);Persona p=new Persona();p.setPerNomCom("Proveedor");when(personas.findByEmpIdAndPerIdAndPerActTrue(3L,2L)).thenReturn(Optional.of(p));Producto pro=new Producto();pro.setProId(1L);pro.setProNom("Artículo");when(productos.findByEmpIdAndProIdAndProActTrue(3L,1L)).thenReturn(Optional.of(pro));}
 Entrada entrada(int cantidad,Long version){return new Entrada(2L,LocalDate.now(),null,"Observaciones",version,List.of(new Linea(null,1L,null,"Artículo","",cantidad,new BigDecimal("10"),BigDecimal.ZERO,new BigDecimal("21"))));}
 Compra pedido(int cantidad){return servicio.guardar("PED",null,entrada(cantidad,null));}
 Compra recibir(Compra p,int cantidad){return servicio.recibir(p.getComId(),new Recepcion(LocalDate.now(),"A-1",List.of(new RecepcionLinea(p.getDetalles().get(0).getComDetId(),cantidad,null))));}
 @Test void crudCalculaTotalesYVersion(){Compra p=pedido(2);assertThat(p.getComImpTot()).isEqualByComparingTo("24.20");assertThat(p.getNumero()).startsWith("PED-");assertThat(movimientos.findByEmpIdAndCompraIdOrderByIdDesc(3L,p.getComId())).hasSize(1);Long version=p.getVersion();servicio.guardar("PED",p.getComId(),entrada(3,version));em.flush();em.clear();assertThat(servicio.consultar("PED",false).get(0).getDetalles().get(0).getComDetCan()).isEqualTo(3);assertThatThrownBy(()->servicio.guardar("PED",p.getComId(),entrada(5,version))).isInstanceOf(IllegalArgumentException.class);}
 @Test void recepcionesParcialesConservanPendienteYNoPermitenExceso(){Compra p=pedido(50);recibir(p,30);assertThat(p.getEstado()).isEqualTo("PARCIAL");assertThat(servicio.recibidas(p.getComId()).values()).containsExactly(30);assertThatThrownBy(()->recibir(p,21)).isInstanceOf(IllegalArgumentException.class);recibir(p,20);assertThat(p.getEstado()).isEqualTo("RECIBIDO");}
 @Test void facturaAgrupaAlbaranesYEvitaDobleFacturacion(){Compra p=pedido(50);Compra a=recibir(p,30),b=recibir(p,20);Compra f=servicio.facturar(new Factura(LocalDate.now(),"PROV-123",List.of(a.getComId(),b.getComId())));assertThat(f.getNumeroProveedor()).isEqualTo("PROV-123");assertThat(f.getDetalles()).hasSize(2);assertThat(f.getComImpTot()).isEqualByComparingTo("605.00");assertThat(servicio.consultar("FAC",false)).hasSize(1);assertThatThrownBy(()->servicio.facturar(new Factura(LocalDate.now(),"PROV-124",List.of(a.getComId())))).isInstanceOf(IllegalArgumentException.class);}
 @Test void noGeneraFacturaAlCrearPedido(){pedido(1);assertThat(servicio.consultar("FAC",false)).isEmpty();}
 @Test void noPermiteConsultarOtraEmpresa(){Compra p=pedido(1);when(contexto.empresaId()).thenReturn(4L);assertThatThrownBy(()->servicio.recibidas(p.getComId())).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);}
 @Test void exigePermisoDeModulo(){when(permisos.permite(any(),eq("COMPRAS"))).thenReturn(false);assertThatThrownBy(()->servicio.consultar("PED",false)).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);}
 @Test void recepcionSoloMueveProductoPropioSeleccionado(){Compra p=pedido(2);servicio.recibir(p.getComId(),new Recepcion(LocalDate.now(),"A",List.of(new RecepcionLinea(p.getDetalles().get(0).getComDetId(),2,9L))));verify(stock).ajustarStockRecepcion(3L,9L,2,"prueba");verifyNoMoreInteractions(stock);}
 @Test void eliminarRecepcionReabrePedido(){Compra p=pedido(2);Compra a=recibir(p,2);servicio.eliminar(a.getComId(),false);assertThat(p.getEstado()).isEqualTo("PENDIENTE");assertThat(servicio.recibidas(p.getComId())).isEmpty();}

 @Test void cambiosProveedorExigenAceptacionYNoPermitenUnaRevisionObsoleta(){
  Compra p=pedido(2);DocumentoVenta v=new DocumentoVenta();v.setEmpId(8L);v.setDovTip("PED");v.setDovNum("PED-8");v.setPerId(1L);v.setDovFec(LocalDate.now());v.setDovEst("BORRADOR");v.setDovAct(true);v.setDovUsuMov("proveedor");v.setDovFecMov(LocalDateTime.now());em.persist(v);
  DocumentoVentaDetalle l=new DocumentoVentaDetalle();l.setEmpId(8L);l.setDovId(v.getDovId());l.setDvdTipLin("P");l.setProId(1L);l.setDvdNom("Artículo");l.setDvdObs("");l.setDvdCan(3);l.setDvdPre(BigDecimal.TEN);l.setDvdDes(BigDecimal.ZERO);l.setDvdIva(new BigDecimal("21"));l.setDvdImp(new BigDecimal("36.30"));l.setDvdDurUni(0);l.setDvdDurTot(0);l.setDvdUsuMov("proveedor");l.setDvdFecMov(LocalDateTime.now());l.setDvdAct(true);em.persist(l);
  p.setProveedorEmpresaId(8L);p.setPedidoVentaId(v.getDovId());compras.saveAndFlush(p);
  var propuesta=servicio.cambios(p.getComId());assertThat(propuesta.get("pendientes")).isEqualTo(true);assertThat(p.getDetalles().get(0).getComDetCan()).isEqualTo(2);
  assertThatThrownBy(()->servicio.aceptar(p.getComId(),"revision obsoleta")).isInstanceOf(IllegalArgumentException.class);
  servicio.aceptar(p.getComId(),(String)propuesta.get("revision"));assertThat(p.getDetalles().get(0).getComDetCan()).isEqualTo(3);assertThat(servicio.cambios(p.getComId()).get("pendientes")).isEqualTo(false);
 }
}
