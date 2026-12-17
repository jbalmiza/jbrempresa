package com.jbrempresa.backend.controller;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import com.jbrempresa.backend.service.pagos.PagoBizumService;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.security.AccesoPerfilService;
import com.jbrempresa.backend.service.pagos.DevolucionBizumService;
@RestController
public class PagoBizumController {
 private final PagoBizumService servicio;private final ContextoOperacion contexto;private final AccesoPerfilService accesos;
 private final DevolucionBizumService devoluciones;
 public PagoBizumController(PagoBizumService s,ContextoOperacion c,AccesoPerfilService a,DevolucionBizumService d){servicio=s;contexto=c;accesos=a;devoluciones=d;}
 @GetMapping("/catalogo/publico/{token}/pago") public PagoBizumService.Disponibilidad disponibilidad(@PathVariable String token){return servicio.disponibilidad(token);}
 @PostMapping("/catalogo/publico/{token}/pedidos/bizum") public PagoBizumService.Checkout iniciar(@PathVariable String token,@Valid @RequestBody PagoBizumService.Entrada entrada){return servicio.iniciar(token,entrada);}
 @PostMapping("/catalogo/empleados/pedidos/bizum") public PagoBizumService.Checkout iniciarEmpleado(@RequestParam String token,@Valid @RequestBody PagoBizumService.Entrada entrada){
  if(!contexto.empleado())throw new AccessDeniedException("Solo los empleados pueden registrar pedidos desde esta pantalla.");
  return servicio.iniciar(token,entrada,contexto.empresaId(),contexto.nombreUsuario());
 }
 @GetMapping("/pagos/bizum/publico/{token}") public PagoBizumService.Estado consultar(@PathVariable String token){return servicio.consultar(token);}
 @PostMapping("/pagos/bizum/publico/{token}/cancelar") public PagoBizumService.Estado cancelar(@PathVariable String token){return servicio.cancelar(token);}
 @PostMapping(value="/webhooks/redsys/bizum",consumes=MediaType.APPLICATION_FORM_URLENCODED_VALUE) public String notificar(@RequestParam Map<String,String> campos){servicio.notificar(campos);return "OK";}
 @GetMapping("/pagos/bizum") public List<PagoBizumService.Gestion> gestion(){return servicio.gestion(empresaAutorizada());}
 @GetMapping("/pagos/bizum/{id}/devoluciones") public DevolucionBizumService.Resumen devoluciones(@PathVariable Long id){return devoluciones.consultar(empresaAutorizada(),id);}
 @PostMapping("/pagos/bizum/{id}/devoluciones") public DevolucionBizumService.Salida solicitarDevolucion(@PathVariable Long id,@RequestBody DevolucionBizumService.Entrada entrada){return devoluciones.solicitar(empresaAutorizada(),id,entrada,contexto.nombreUsuario());}
 @PostMapping("/pagos/bizum/devoluciones/{id}/cancelar") public DevolucionBizumService.Salida cancelarDevolucion(@PathVariable Long id){return devoluciones.cancelar(empresaAutorizada(),id);}
 @PostMapping("/pagos/bizum/devoluciones/{id}/enviar-prueba") public DevolucionBizumService.Salida enviarDevolucionPrueba(@PathVariable Long id){return devoluciones.enviarPrueba(empresaAutorizada(),id);}
 private Long empresaAutorizada(){
  String perfil=accesos.perfil(contexto.usuarioActual()).getPerNom().trim().toUpperCase(Locale.ROOT);
  if(!Set.of("JEFE","ADMINISTRADOR").contains(perfil)||!accesos.permite(contexto.usuarioActual(),"VENTAS")||("ADMINISTRADOR".equals(perfil)&&contexto.empresaSeleccionada()==null)||contexto.empresaId()==null||contexto.empresaId()<=0)throw new AccessDeniedException("Seleccione una empresa autorizada para consultar sus pagos.");
  return contexto.empresaId();
 }
}
