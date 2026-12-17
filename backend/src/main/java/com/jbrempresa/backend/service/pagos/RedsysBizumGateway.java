package com.jbrempresa.backend.service.pagos;
import java.util.*;import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;
@Service public class RedsysBizumGateway implements PasarelaPago {
 private final ConfiguracionRedsysBizumService configuracion;private final ObjectMapper json;
 public RedsysBizumGateway(ConfiguracionRedsysBizumService c,ObjectMapper j){configuracion=c;json=j;}
 public InicioPago iniciar(SolicitudPago s){
  var c=configuracion.estado(s.empresaId());if(!c.preparada())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Bizum no está configurado para esta empresa.");
  if(!s.numeroPedido().matches("[0-9]{12}")||s.importe().signum()<=0||!"978".equals(s.moneda()))throw error();
  Map<String,String> p=new LinkedHashMap<>();p.put("DS_MERCHANT_AMOUNT",s.importe().movePointRight(2).toBigIntegerExact().toString());p.put("DS_MERCHANT_ORDER",s.numeroPedido());p.put("DS_MERCHANT_MERCHANTCODE",valor(s.empresaId(),ConfiguracionRedsysBizumService.COMERCIO));p.put("DS_MERCHANT_TERMINAL",valor(s.empresaId(),ConfiguracionRedsysBizumService.TERMINAL));p.put("DS_MERCHANT_CURRENCY",s.moneda());p.put("DS_MERCHANT_TRANSACTIONTYPE","0");p.put("DS_MERCHANT_PAYMETHODS","z");p.put("DS_MERCHANT_MERCHANTURL",s.urlNotificacion());p.put("DS_MERCHANT_URLOK",s.urlRetornoCorrecto());p.put("DS_MERCHANT_URLKO",s.urlRetornoCancelado());
  String parametros=Base64.getUrlEncoder().withoutPadding().encodeToString(json.writeValueAsBytes(p));String firma=RedsysFirma.firmar(valor(s.empresaId(),ConfiguracionRedsysBizumService.CLAVE),s.numeroPedido(),parametros);
  String url="PRUEBAS".equals(c.entorno())?"https://sis-t.redsys.es:25443/sis/realizarPago":"https://sis.redsys.es/sis/realizarPago";
  return new InicioPago(s.numeroPedido(),url,Map.of("Ds_SignatureVersion","HMAC_SHA512_V2","Ds_MerchantParameters",parametros,"Ds_Signature",firma));
 }
 private String valor(Long empresa,String codigo){return configuracion.valorOpcional(empresa,codigo,"");}
 private Map<String,String> parametros(Map<String,String> campos){
  try{String p=campos.get("Ds_MerchantParameters");if(p==null||p.length()>16384||!"HMAC_SHA512_V2".equals(campos.get("Ds_SignatureVersion")))throw error();var nodo=json.readTree(RedsysFirma.decodificar(p));Map<String,String> r=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);nodo.properties().forEach(e->{if(r.put(e.getKey(),e.getValue().asText())!=null)throw error();});return r;}catch(Exception e){throw error();}
 }
 public String referencia(Map<String,String> campos){String ref=parametros(campos).get("Ds_Order");if(ref==null||!ref.matches("[0-9]{12}"))throw error();return ref;}
 public ResultadoPago confirmar(Map<String,String> campos,String clave){
  var p=parametros(campos);String referencia=referencia(campos);String firma=campos.get("Ds_Signature");if(firma==null||firma.length()>256||!RedsysFirma.verificar(clave,referencia,campos.get("Ds_MerchantParameters"),firma))throw error();
  String respuesta=p.get("Ds_Response");if(respuesta==null||!respuesta.matches("[0-9]{4}"))throw error();
  String metodo=p.get("Ds_ProcessedPayMethod");if(metodo!=null&&!"68".equals(metodo))throw error();
  return new ResultadoPago(referencia,Integer.parseInt(respuesta)<100,respuesta,p.get("Ds_Amount"),p.get("Ds_Currency"),p.get("Ds_MerchantCode"),p.get("Ds_Terminal"),p.get("Ds_TransactionType"));
 }
 private ResponseStatusException error(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Notificación u operación Redsys no válida.");}
}
