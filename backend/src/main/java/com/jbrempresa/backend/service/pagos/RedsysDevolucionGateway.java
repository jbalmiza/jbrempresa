package com.jbrempresa.backend.service.pagos;

import com.jbrempresa.backend.entity.DevolucionBizum;
import com.jbrempresa.backend.entity.PagoBizum;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

@Service
public class RedsysDevolucionGateway {
    private static final String URL_PRUEBAS="https://sis-t.redsys.es:25443/sis/rest/trataPeticionREST";
    private final ObjectMapper json;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public RedsysDevolucionGateway(ObjectMapper json){this.json=json;}

    public record Resultado(boolean aceptada,String codigo) {}

    public String solicitud(PagoBizum pago,DevolucionBizum devolucion,String clave){
        Map<String,String> parametros=new LinkedHashMap<>();
        parametros.put("DS_MERCHANT_ORDER",pago.referencia);
        parametros.put("DS_MERCHANT_MERCHANTCODE",pago.comercio);
        parametros.put("DS_MERCHANT_TERMINAL",pago.terminal);
        parametros.put("DS_MERCHANT_TRANSACTIONTYPE","3");
        parametros.put("DS_MERCHANT_CURRENCY","978");
        parametros.put("DS_MERCHANT_AMOUNT",centimos(devolucion.importe));
        String codificados=Base64.getUrlEncoder().withoutPadding().encodeToString(json.writeValueAsBytes(parametros));
        return json.writeValueAsString(Map.of("Ds_SignatureVersion","HMAC_SHA512_V2", "Ds_MerchantParameters",codificados,"Ds_Signature",RedsysFirma.firmar(clave,pago.referencia,codificados)));
    }

    public Resultado validarRespuesta(String cuerpo,PagoBizum pago,DevolucionBizum devolucion,String clave){
        try{
            if(cuerpo==null||cuerpo.length()>32768)throw new IllegalArgumentException();
            var sobre=json.readTree(cuerpo);
            if(!"HMAC_SHA512_V2".equals(sobre.path("Ds_SignatureVersion").asText()))throw new IllegalArgumentException();
            String codificados=sobre.path("Ds_MerchantParameters").asText();
            String firma=sobre.path("Ds_Signature").asText();
            if(codificados.length()>16384||firma.length()>256||!RedsysFirma.verificar(clave,pago.referencia,codificados,firma))throw new IllegalArgumentException();
            var nodo=json.readTree(RedsysFirma.decodificar(codificados));
            Map<String,String> datos=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            nodo.properties().forEach(campo->{if(datos.put(campo.getKey(),campo.getValue().asText())!=null)throw new IllegalArgumentException();});
            if(!pago.referencia.equals(datos.get("Ds_Order"))||!pago.comercio.equals(datos.get("Ds_MerchantCode"))||!"978".equals(datos.get("Ds_Currency"))||!centimos(devolucion.importe).equals(new BigDecimal(datos.get("Ds_Amount")).toBigIntegerExact().toString())||Integer.parseInt(pago.terminal)!=Integer.parseInt(datos.get("Ds_Terminal")))throw new IllegalArgumentException();
            String codigo=datos.get("Ds_Response");
            if(codigo==null||!codigo.matches("[0-9]{4}"))throw new IllegalArgumentException();
            return new Resultado("0900".equals(codigo),codigo);
        }catch(Exception ex){throw new IllegalArgumentException("Respuesta de devolución Redsys no verificable.");}
    }

    public Resultado enviar(PagoBizum pago,DevolucionBizum devolucion,String clave){
        if(!"PRUEBAS".equals(pago.entorno))throw new IllegalStateException("Las devoluciones reales no están habilitadas.");
        try{
            var peticion=HttpRequest.newBuilder(URI.create(URL_PRUEBAS)).timeout(Duration.ofSeconds(15))
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(solicitud(pago,devolucion,clave),StandardCharsets.UTF_8)).build();
            var respuesta=http.send(peticion,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if(respuesta.statusCode()!=200)throw new IllegalStateException("La respuesta HTTP de Redsys no fue válida.");
            return validarRespuesta(respuesta.body(),pago,devolucion,clave);
        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalStateException("No se pudo verificar la devolución de Redsys.");}
         catch(Exception e){throw new IllegalStateException("No se pudo verificar la devolución de Redsys.");}
    }

    private String centimos(BigDecimal importe){return importe.movePointRight(2).toBigIntegerExact().toString();}
}
