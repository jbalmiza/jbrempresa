package com.jbrempresa.backend.service.pagos;

import com.jbrempresa.backend.entity.DevolucionBizum;
import com.jbrempresa.backend.entity.PagoBizum;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import java.math.BigDecimal;
import java.util.*;
import static org.assertj.core.api.Assertions.*;

class RedsysDevolucionGatewayTest {
    final JsonMapper json=JsonMapper.builder().findAndAddModules().build();
    final RedsysDevolucionGateway gateway=new RedsysDevolucionGateway(json);
    final String clave="sq7HjrUOBfKmC576ILgskD5srU870gJ7";
    PagoBizum pago(){PagoBizum p=new PagoBizum();p.referencia="000000000007";p.comercio="999008881";p.terminal="1";return p;}
    DevolucionBizum devolucion(){DevolucionBizum d=new DevolucionBizum();d.importe=new BigDecimal("5.00");return d;}
    String respuesta(String codigo,String importe,String claveFirma){var datos=new LinkedHashMap<String,String>();datos.put("Ds_Order","000000000007");datos.put("Ds_Amount",importe);datos.put("Ds_Currency","978");datos.put("Ds_MerchantCode","999008881");datos.put("Ds_Terminal","001");datos.put("Ds_Response",codigo);String parametros=Base64.getUrlEncoder().withoutPadding().encodeToString(json.writeValueAsBytes(datos));return json.writeValueAsString(Map.of("Ds_SignatureVersion","HMAC_SHA512_V2","Ds_MerchantParameters",parametros,"Ds_Signature",RedsysFirma.firmar(claveFirma,"000000000007",parametros)));}
    @Test void firmaDevolucionMismoPedidoYTipoTres(){var nodo=json.readTree(gateway.solicitud(pago(),devolucion(),clave));var datos=json.readTree(RedsysFirma.decodificar(nodo.path("Ds_MerchantParameters").asText()));assertThat(datos.path("DS_MERCHANT_ORDER").asText()).isEqualTo("000000000007");assertThat(datos.path("DS_MERCHANT_TRANSACTIONTYPE").asText()).isEqualTo("3");assertThat(datos.path("DS_MERCHANT_AMOUNT").asText()).isEqualTo("500");assertThat(RedsysFirma.verificar(clave,"000000000007",nodo.path("Ds_MerchantParameters").asText(),nodo.path("Ds_Signature").asText())).isTrue();}
    @Test void soloAceptaRespuestaFirmadaCoincidente(){assertThat(gateway.validarRespuesta(respuesta("0900","500",clave),pago(),devolucion(),clave).aceptada()).isTrue();assertThat(gateway.validarRespuesta(respuesta("0912","500",clave),pago(),devolucion(),clave).aceptada()).isFalse();assertThatThrownBy(()->gateway.validarRespuesta(respuesta("0900","501",clave),pago(),devolucion(),clave)).isInstanceOf(IllegalArgumentException.class);assertThatThrownBy(()->gateway.validarRespuesta(respuesta("0900","500","otra-clave"),pago(),devolucion(),clave)).isInstanceOf(IllegalArgumentException.class);}
}
