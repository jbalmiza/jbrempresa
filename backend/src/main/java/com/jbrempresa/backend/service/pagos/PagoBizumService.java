package com.jbrempresa.backend.service.pagos;
import java.util.*;import java.time.*;import java.nio.charset.StandardCharsets;import java.security.*;
import jakarta.persistence.*;import jakarta.validation.Valid;import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import com.jbrempresa.backend.entity.*;import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.service.CatalogoService;import com.jbrempresa.backend.dto.ventas.CatalogoDtos;
import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;import com.jbrempresa.backend.core.security.CifradoDatosSensibles;
@Service public class PagoBizumService {
 private final PagoBizumRepository pagos;private final DocumentoVentaRepository documentos;private final CatalogoService catalogo;private final ConfiguracionRedsysBizumService configuracion;private final RedsysBizumGateway gateway;private final CifradoDatosSensibles cifrado;private final ObjectMapper json;
 @PersistenceContext private EntityManager em;
 @Value("${app.public-api-url:}") private String apiUrl;
 @Value("${app.public-web-url:}") private String webUrl;
 public PagoBizumService(PagoBizumRepository p,DocumentoVentaRepository d,CatalogoService c,ConfiguracionRedsysBizumService cfg,RedsysBizumGateway g,CifradoDatosSensibles k,ObjectMapper j){pagos=p;documentos=d;catalogo=c;configuracion=cfg;gateway=g;cifrado=k;json=j;}
 public record Entrada(@NotNull UUID clave,@NotNull @Valid CatalogoDtos.PedidoEntrada pedido){}
 public record Estado(String numero,java.math.BigDecimal total,String estado,String referencia,LocalDateTime fecha){}
 public record Checkout(String token,Estado pago,PasarelaPago.InicioPago redireccion){}
 public record Disponibilidad(boolean disponible,boolean obligatorio){}
 public Disponibilidad disponibilidad(String token){var c=configuracion.estado(catalogo.contexto(token).empId());return new Disponibilidad(c.preparada()&&urlsValidas(),c.obligatorio());}
 private boolean urlsValidas(){return urlValida(apiUrl)&&urlValida(webUrl);}
 private boolean urlValida(String s){try{var u=java.net.URI.create(s);return "https".equals(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null&&u.getQuery()==null&&u.getFragment()==null&&!u.getHost().equals("localhost");}catch(Exception e){return false;}}
 private String base(String s){return s.replaceAll("/+$","");}
 @Transactional public Checkout iniciar(String token,Entrada entrada){return iniciar(token,entrada,null,null);}
 @Transactional public Checkout iniciar(String token,Entrada entrada,Long empresaEmpleado,String usuarioEmpleado){
  var c=catalogo.contexto(token);
  if(usuarioEmpleado!=null&&!c.empId().equals(empresaEmpleado))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"El catálogo no pertenece a su empresa.");
  if(!urlsValidas()||!configuracion.estado(c.empId()).preparada())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"El pago Bizum no está disponible.");
  em.find(Empresa.class,c.empId(),LockModeType.PESSIMISTIC_WRITE);
  String huella=huella(json.writeValueAsString(entrada.pedido()));var anterior=pagos.findByEmpIdAndClavePeticion(c.empId(),entrada.clave().toString());
  if(anterior.isPresent()){var p=anterior.get();if(!p.huella.equals(huella))throw conflicto("La solicitud ya existe con otros datos.");
   if(usuarioEmpleado!=null&&documentos.pedidoCreadoPor(c.empId(),p.pedidoId,usuarioEmpleado).isEmpty())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"El pedido no pertenece a este empleado.");
   return checkout(p);}
  var d=catalogo.reservarBizum(c,entrada.pedido());if(d.getDovImpTot().signum()<=0)throw conflicto("Este pedido no tiene importe para cobrar con Bizum.");
  if(usuarioEmpleado!=null)catalogo.registrarAutorPedido(d,usuarioEmpleado);
  PagoBizum p=new PagoBizum();p.empId=c.empId();p.pedidoId=d.getDovId();p.numeroPedido=d.getDovNum();p.clavePeticion=entrada.clave().toString();p.huella=huella;p.token=UUID.randomUUID().toString().replace("-","")+UUID.randomUUID().toString().replace("-","");p.importe=d.getDovImpTot();p.estado="PENDIENTE";p.creado=LocalDateTime.now();p.actualizado=p.creado;p.caduca=p.creado.plusMinutes(30);p.comercio=configuracion.valorOpcional(p.empId,ConfiguracionRedsysBizumService.COMERCIO,"");p.terminal=configuracion.valorOpcional(p.empId,ConfiguracionRedsysBizumService.TERMINAL,"");p.entorno=configuracion.estado(p.empId).entorno();p.claveCifrada=cifrado.cifrar(configuracion.valorOpcional(p.empId,ConfiguracionRedsysBizumService.CLAVE,""));p.formulario="";pagos.saveAndFlush(p);
  if(p.id>999999999999L)throw conflicto("Se ha agotado la numeración de pagos.");p.referencia=String.format(java.util.Locale.ROOT,"%012d",p.id);
  String retorno=base(webUrl)+"/pago/bizum/"+p.token;
  var inicio=gateway.iniciar(new PasarelaPago.SolicitudPago(p.empId,p.pedidoId,p.referencia,p.importe,"978",retorno,retorno+"?cancelado=1",base(apiUrl)+"/webhooks/redsys/bizum"));p.formulario=json.writeValueAsString(inicio);return checkout(p);
 }
 private String huella(String s){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 private Checkout checkout(PagoBizum p){return new Checkout(p.token,estado(p),"PENDIENTE".equals(p.estado)?json.readValue(p.formulario,PasarelaPago.InicioPago.class):null);}
 private Estado estado(PagoBizum p){return new Estado(p.numeroPedido,p.importe,p.estado,p.referencia,p.actualizado);}
 @Transactional public Estado consultar(String token){return estado(pagos.porToken(token).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Pago no encontrado.")));}
 @Transactional public Estado cancelar(String token){var p=pagos.porToken(token).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if("PENDIENTE".equals(p.estado))cerrar(p,"CANCELADO");return estado(p);}
 @Transactional public void notificar(Map<String,String> campos){
  String ref=gateway.referencia(campos);var p=pagos.bloquear(ref).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Operación desconocida."));var r=gateway.confirmar(campos,cifrado.descifrar(p.claveCifrada));
  if(!p.importe.movePointRight(2).toBigIntegerExact().toString().equals(r.importe())||!"978".equals(r.moneda())||!p.comercio.equals(r.comercio())||!mismoTerminal(p.terminal,r.terminal())||!"0".equals(r.tipo()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La notificación no coincide con el pago.");
  if(List.of("PAGADO","COBRADO_PENDIENTE","COBRADO_REVISION").contains(p.estado))return;
  p.respuesta=r.codigoRespuesta();p.actualizado=LocalDateTime.now();
  if(r.autorizado()){p.estado="PENDIENTE".equals(p.estado)?"COBRADO_PENDIENTE":"COBRADO_REVISION";var d=pedido(p);d.setDovPag(true);d.setDovUsuMov("REDSYS_BIZUM");d.setDovFecMov(p.actualizado);documentos.save(d);}else if("PENDIENTE".equals(p.estado))cerrar(p,"RECHAZADO");
 }
 private boolean mismoTerminal(String a,String b){try{return Integer.parseInt(a)==Integer.parseInt(b);}catch(Exception e){return false;}}
 private DocumentoVenta pedido(PagoBizum p){return documentos.findByEmpIdAndDovId(p.empId,p.pedidoId).orElseThrow(()->conflicto("Pedido del pago no encontrado."));}
 private void cerrar(PagoBizum p,String estado){catalogo.liberarPedidoBizum(pedido(p));p.estado=estado;p.actualizado=LocalDateTime.now();}
 @Transactional public void procesar(String referencia){var p=pagos.bloquear(referencia).orElseThrow();if("COBRADO_PENDIENTE".equals(p.estado)){catalogo.activarPedidoCobrado(pedido(p));p.estado="PAGADO";p.actualizado=LocalDateTime.now();}else if("PENDIENTE".equals(p.estado)&&p.caduca.isBefore(LocalDateTime.now()))cerrar(p,"CADUCADO");}
 public record Gestion(Long id,Long empresa,Long pedido,String numero,java.math.BigDecimal total,String estado,String referencia,LocalDateTime creado,LocalDateTime fecha,LocalDateTime caduca,String respuesta,String comercio,String terminal){}
 public List<Gestion> gestion(Long emp){return pagos.findByEmpIdOrderByCreadoDesc(emp).stream().sorted(Comparator.<PagoBizum>comparingInt(p->pendiente(p)?0:1).thenComparing((a,b)->pendiente(a)?a.creado.compareTo(b.creado):b.creado.compareTo(a.creado))).map(p->new Gestion(p.id,p.empId,p.pedidoId,p.numeroPedido,p.importe,p.estado,p.referencia,p.creado,p.actualizado,p.caduca,p.respuesta,p.comercio,p.terminal)).toList();}
 private boolean pendiente(PagoBizum p){return Set.of("PENDIENTE","COBRADO_PENDIENTE","COBRADO_REVISION").contains(p.estado);}
 private ResponseStatusException conflicto(String m){return new ResponseStatusException(HttpStatus.CONFLICT,m);}
}
