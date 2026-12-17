package com.jbrempresa.backend.service.pagos;
import java.math.BigDecimal;import java.util.Map;
public interface PasarelaPago {
 InicioPago iniciar(SolicitudPago solicitud);
 ResultadoPago confirmar(Map<String,String> parametrosFirmados,String clave);
 record SolicitudPago(Long empresaId,Long pedidoId,String numeroPedido,BigDecimal importe,String moneda,String urlRetornoCorrecto,String urlRetornoCancelado,String urlNotificacion){}
 record InicioPago(String referencia,String url,Map<String,String> campos){}
 record ResultadoPago(String referencia,boolean autorizado,String codigoRespuesta,String importe,String moneda,String comercio,String terminal,String tipo){}
}
