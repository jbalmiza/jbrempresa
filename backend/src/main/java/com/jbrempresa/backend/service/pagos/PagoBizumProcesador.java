package com.jbrempresa.backend.service.pagos;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.*;
import com.jbrempresa.backend.repository.PagoBizumRepository;
@Component @EnableScheduling
public class PagoBizumProcesador {
 private static final org.slf4j.Logger log=org.slf4j.LoggerFactory.getLogger(PagoBizumProcesador.class);
 private final PagoBizumRepository pagos;private final PagoBizumService servicio;
 public PagoBizumProcesador(PagoBizumRepository p,PagoBizumService s){pagos=p;servicio=s;}
 @Scheduled(fixedDelay=15000,initialDelay=15000) public void procesar(){
  var pendientes=new java.util.ArrayList<>(pagos.findTop50ByEstadoOrderByCreadoAsc("COBRADO_PENDIENTE"));
  pendientes.addAll(pagos.findTop50ByEstadoAndCaducaBeforeOrderByCreadoAsc("PENDIENTE",java.time.LocalDateTime.now()));
  for(var pago:pendientes)try{servicio.procesar(pago.referencia);}catch(Exception e){log.warn("No se pudo completar el pago {}. Se reintentará automáticamente.",pago.referencia);}
 }
}
