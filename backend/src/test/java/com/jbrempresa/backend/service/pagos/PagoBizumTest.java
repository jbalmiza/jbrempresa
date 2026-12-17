package com.jbrempresa.backend.service.pagos;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;import java.math.BigDecimal;import java.time.LocalDateTime;
import org.junit.jupiter.api.*;import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.service.CatalogoService;
import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;
import com.jbrempresa.backend.core.security.CifradoDatosSensibles;
class PagoBizumTest {
 // Vector publicado por Redsys. No es una credencial de una empresa.
 static final String CLAVE="sq7HjrUOBfKmC576ILgskD5srU870gJ7";
 final JsonMapper json=JsonMapper.builder().findAndAddModules().build();
 final PagoBizumRepository pagos=mock(PagoBizumRepository.class);
 final DocumentoVentaRepository documentos=mock(DocumentoVentaRepository.class);
 final CatalogoService catalogo=mock(CatalogoService.class);
 final ConfiguracionRedsysBizumService cfg=mock(ConfiguracionRedsysBizumService.class);
 final CifradoDatosSensibles cifrado=mock(CifradoDatosSensibles.class);
 final RedsysBizumGateway gateway=new RedsysBizumGateway(cfg,json);
 final PagoBizumService servicio=new PagoBizumService(pagos,documentos,catalogo,cfg,gateway,cifrado,json);
 PagoBizum p;DocumentoVenta pedido;
 @BeforeEach void preparar(){p=new PagoBizum();p.id=1L;p.empId=3L;p.pedidoId=7L;p.referencia="000000000001";p.estado="PENDIENTE";p.importe=new BigDecimal("12.50");p.comercio="999008881";p.terminal="1";p.claveCifrada="cifrado";p.creado=LocalDateTime.now();p.actualizado=p.creado;p.caduca=p.creado.plusMinutes(30);
  pedido=new DocumentoVenta();pedido.setEmpId(3L);pedido.setDovId(7L);pedido.setDovPag(false);
  when(pagos.bloquear(p.referencia)).thenReturn(Optional.of(p));when(pagos.porToken("capacidad")).thenReturn(Optional.of(p));when(documentos.findByEmpIdAndDovId(3L,7L)).thenReturn(Optional.of(pedido));when(cifrado.descifrar("cifrado")).thenReturn(CLAVE);
 }
 Map<String,String> notificacion(String respuesta,String importe){var datos=new LinkedHashMap<String,String>();datos.put("Ds_Order",p.referencia);datos.put("Ds_Response",respuesta);datos.put("Ds_Amount",importe);datos.put("Ds_Currency","978");datos.put("Ds_MerchantCode",p.comercio);datos.put("Ds_Terminal","001");datos.put("Ds_TransactionType","0");datos.put("Ds_ProcessedPayMethod","68");String parametros=Base64.getUrlEncoder().withoutPadding().encodeToString(json.writeValueAsBytes(datos));return new HashMap<>(Map.of("Ds_SignatureVersion","HMAC_SHA512_V2","Ds_MerchantParameters",parametros,"Ds_Signature",RedsysFirma.firmar(CLAVE,p.referencia,parametros)));}
 @Test void firmaCoincideConVectorOficial(){String parametros="eyJEU19NRVJDSEFOVF9BTU9VTlQiOiI5OTkiLCJEU19NRVJDSEFOVF9PUkRFUiI6IjEyMzQ1Njc4OTAiLCJEU19NRVJDSEFOVF9NRVJDSEFOVENPREUiOiI5OTkwMDg4ODEiLCJEU19NRVJDSEFOVF9DVVJSRU5DWSI6Ijk3OCIsIkRTX01FUkNIQU5UX1RSQU5TQUNUSU9OVFlQRSI6IjAiLCJEU19NRVJDSEFOVF9URVJNSU5BTCI6IjEiLCJEU19NRVJDSEFOVF9NRVJDSEFOVFVSTCI6Imh0dHA6XC9cL3d3dy5wcnVlYmEuY29tXC91cmxOb3RpZmljYWNpb24ucGhwIiwiRFNfTUVSQ0hBTlRfVVJMT0siOiJodHRwOlwvXC93d3cucHJ1ZWJhLmNvbVwvdXJsT0sucGhwIiwiRFNfTUVSQ0hBTlRfVVJMS08iOiJodHRwOlwvXC93d3cucHJ1ZWJhLmNvbVwvdXJsS08ucGhwIn0";
  assertThat(RedsysFirma.firmar(CLAVE,"1234567890",parametros)).isEqualTo("Vjo02eSWq249IeZZp3R-ArFnGLhKY0OuzDDlx1BuVtZDC2yhczA7_11uZhsYzLZBCMFAz8u8uzGDX3AErHKmmw");
 }
 @Test void confirmacionDuplicadaActivaUnaSolaVez(){var n=notificacion("0000","1250");servicio.notificar(n);servicio.notificar(n);assertThat(p.estado).isEqualTo("COBRADO_PENDIENTE");verifyNoInteractions(catalogo);assertThat(pedido.getDovPag()).isTrue();servicio.procesar(p.referencia);servicio.procesar(p.referencia);assertThat(p.estado).isEqualTo("PAGADO");verify(catalogo).activarPedidoCobrado(pedido);servicio.notificar(notificacion("0190","1250"));assertThat(p.estado).isEqualTo("PAGADO");}
 @Test void rechazarLiberaUnaSolaVez(){var n=notificacion("0190","1250");servicio.notificar(n);servicio.notificar(n);servicio.cancelar("capacidad");verify(catalogo).liberarPedidoBizum(pedido);assertThat(p.estado).isEqualTo("RECHAZADO");}
 @Test void firmaManipuladaNoCambiaPedido(){var n=notificacion("0000","1250");n.put("Ds_Signature","AAAA");assertThatThrownBy(()->servicio.notificar(n)).isInstanceOf(ResponseStatusException.class);assertThat(p.estado).isEqualTo("PENDIENTE");verifyNoInteractions(catalogo);verify(documentos,never()).save(any());}
 @Test void importeDistintoAunqueFirmadoSeRechaza(){assertThatThrownBy(()->servicio.notificar(notificacion("0000","1"))).isInstanceOf(ResponseStatusException.class);assertThat(p.estado).isEqualTo("PENDIENTE");}
 @Test void cobroTardioTrasCancelacionExigeRevision(){servicio.cancelar("capacidad");servicio.notificar(notificacion("0000","1250"));servicio.procesar(p.referencia);assertThat(p.estado).isEqualTo("COBRADO_REVISION");assertThat(pedido.getDovPag()).isTrue();verify(catalogo).liberarPedidoBizum(pedido);verify(catalogo,never()).activarPedidoCobrado(any());}
 @Test void abandonoCaducaYLiberaStock(){p.caduca=LocalDateTime.now().minusSeconds(1);servicio.procesar(p.referencia);servicio.procesar(p.referencia);assertThat(p.estado).isEqualTo("CADUCADO");verify(catalogo).liberarPedidoBizum(pedido);}
 @Test void falloDePreparacionConservaConfirmacionParaReintentar(){servicio.notificar(notificacion("0000","1250"));doThrow(new IllegalStateException()).when(catalogo).activarPedidoCobrado(pedido);assertThatThrownBy(()->servicio.procesar(p.referencia)).isInstanceOf(IllegalStateException.class);assertThat(p.estado).isEqualTo("COBRADO_PENDIENTE");}
 @Test void peticionDePagoUsaBizumImporteServidorYEntornoDePruebas(){when(cfg.estado(3L)).thenReturn(new ConfiguracionRedsysBizumService.EstadoConfiguracion(true,true,"REDSYS","PRUEBAS",false,List.of()));when(cfg.valorOpcional(3L,ConfiguracionRedsysBizumService.CLAVE,"")).thenReturn(CLAVE);when(cfg.valorOpcional(3L,ConfiguracionRedsysBizumService.COMERCIO,"")).thenReturn(p.comercio);when(cfg.valorOpcional(3L,ConfiguracionRedsysBizumService.TERMINAL,"")).thenReturn("1");var r=gateway.iniciar(new PasarelaPago.SolicitudPago(3L,7L,p.referencia,p.importe,"978","https://web.test/ok","https://web.test/ko","https://api.test/notificar"));var d=json.readTree(RedsysFirma.decodificar(r.campos().get("Ds_MerchantParameters")));assertThat(d.get("DS_MERCHANT_PAYMETHODS").asText()).isEqualTo("z");assertThat(d.get("DS_MERCHANT_AMOUNT").asText()).isEqualTo("1250");assertThat(r.url()).contains("sis-t.redsys.es");assertThat(RedsysFirma.verificar(CLAVE,p.referencia,r.campos().get("Ds_MerchantParameters"),r.campos().get("Ds_Signature"))).isTrue();}
}
