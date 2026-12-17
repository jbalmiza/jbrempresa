package com.jbrempresa.backend.service;
import java.util.*;import java.time.*;import java.util.stream.*;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.security.AccesoPerfilService;
import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.dto.agenda.ResumenEmpleados;import com.jbrempresa.backend.dto.agenda.ResumenEmpleados.*;
import com.jbrempresa.backend.exception.ReglaNegocioException;
@Service
public class ResumenEmpleadosService {
 private final ContextoOperacion contexto;private final AccesoPerfilService accesos;private final AgendaEmpleadoService personal;
 private final RecursoOperativoRepository recursos;private final RecursoAgendableRepository agendas;private final TareaReservaRepository tareas;private final ReservaRepository reservas;
 public ResumenEmpleadosService(ContextoOperacion c,AccesoPerfilService a,AgendaEmpleadoService p,RecursoOperativoRepository r,RecursoAgendableRepository g,TareaReservaRepository t,ReservaRepository v){contexto=c;accesos=a;personal=p;recursos=r;agendas=g;tareas=t;reservas=v;}
 @Transactional(readOnly=true) public ResumenEmpleados consultar(){
  String perfil=accesos.perfil(contexto.usuarioActual()).getPerNom().trim().toUpperCase(Locale.ROOT);
  if(!Set.of("EMPLEADO","JEFE","ADMINISTRADOR").contains(perfil)||!accesos.permite(contexto.usuarioActual(),"EMPLEADOS"))throw new AccessDeniedException("No puede consultar el resumen de Empleados.");
  if("ADMINISTRADOR".equals(perfil)&&(contexto.empresaSeleccionada()==null||contexto.empresaSeleccionada()<=0))throw new ReglaNegocioException("EMPRESA_REQUERIDA","Seleccione una empresa para consultar el resumen.");
  Long emp=contexto.empresaId();boolean equipo=!"EMPLEADO".equals(perfil);LocalDateTime ahora=contexto.fechaActual(),desde=ahora.toLocalDate().atStartOfDay(),hasta=desde.plusDays(1);
  List<RecursoOperativo> lista=equipo?recursos.findByEmpIdAndReoActTrueOrderByReoNom(emp):List.of();
  Set<Long> empleados=lista.stream().filter(r->"EMPLEADO".equals(r.getReoTip())&&activo(r)&&Boolean.TRUE.equals(r.getReoOpe())).map(RecursoOperativo::getReoId).collect(Collectors.toSet());
  List<RecursoAgendable> disponibles=equipo?agendas.findByEmpIdAndRagActTrueOrderByRagTipAscRagNomAsc(emp).stream().filter(g->"EMPLEADO".equals(g.getRagTip())&&empleados.contains(g.getRagRefId())).toList():personal.agendaPropiaResumen().stream().toList();
  var ids=disponibles.stream().map(RecursoAgendable::getRagId).toList();var nombres=disponibles.stream().collect(Collectors.toMap(RecursoAgendable::getRagId,RecursoAgendable::getRagNom));
  List<TareaReserva> ts=ids.isEmpty()?List.of():tareas.resumen(emp,ids,desde,hasta);
  var hoy=ts.stream().filter(t->t.getTarIniPre()!=null&&!t.getTarIniPre().isBefore(desde)&&t.getTarIniPre().isBefore(hasta)).toList();
  var tipos=lista.stream().map(RecursoOperativo::getReoTip).distinct().sorted().map(tipo->{var rs=lista.stream().filter(r->tipo.equals(r.getReoTip())).toList();return new TipoRecurso(tipo,rs.stream().filter(this::activo).count(),rs.stream().filter(r->!activo(r)).count(),rs.stream().filter(r->activo(r)&&Boolean.TRUE.equals(r.getReoOpe())).count());}).toList();
  var carga=disponibles.stream().map(g->{var ht=hoy.stream().filter(t->g.getRagId().equals(t.getRagId())).toList();return new CargaAgenda(g.getRagId(),g.getRagNom(),ht.size(),ht.stream().mapToLong(t->t.getTarDurMin()==null?0:t.getTarDurMin()).sum());}).toList();
  var pendientes=ts.stream().filter(t->"PENDIENTE".equals(t.getTarEst())||"EN_CURSO".equals(t.getTarEst())).sorted(Comparator.comparing(TareaReserva::getTarIniPre,Comparator.nullsLast(Comparator.naturalOrder()))).limit(5).map(t->new Actividad(t.getTarId(),t.getRagId(),nombres.get(t.getRagId()),t.getTarTit(),t.getTarEst(),t.getTarIniPre())).toList();
  var proximas=ids.isEmpty()?List.<Actividad>of():reservas.proximasResumen(emp,ids,ahora,org.springframework.data.domain.PageRequest.of(0,5)).stream().map(r->new Actividad(r.getId(),r.getAgendaId(),nombres.get(r.getAgendaId()),r.getTitulo(),r.getEstado(),r.getInicio())).toList();
  return new ResumenEmpleados(equipo,!ids.isEmpty(),ahora,hoy.size(),ts.stream().filter(t->"PENDIENTE".equals(t.getTarEst())).count(),ts.stream().filter(t->"EN_CURSO".equals(t.getTarEst())).count(),hoy.stream().filter(t->"FINALIZADO".equals(t.getTarEst())).count(),tipos,carga,pendientes,proximas);
 }
 private boolean activo(RecursoOperativo r){return !"B".equalsIgnoreCase(r.getReoTipMov());}
}
