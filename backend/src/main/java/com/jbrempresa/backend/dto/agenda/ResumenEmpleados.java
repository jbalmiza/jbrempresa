package com.jbrempresa.backend.dto.agenda;
import java.time.LocalDateTime;import java.util.List;
public record ResumenEmpleados(boolean equipo, boolean agendaDisponible, LocalDateTime actualizado,
 long tareasHoy,long pendientes,long enCurso,long finalizadasHoy,List<TipoRecurso> recursos,
 List<CargaAgenda> carga,List<Actividad> pendientesDetalle,List<Actividad> proximas) {
 public record TipoRecurso(String tipo,long activos,long inactivos,long operativos){}
 public record CargaAgenda(Long agendaId,String nombre,long tareasHoy,long minutosHoy){}
 public record Actividad(Long id,Long agendaId,String empleado,String titulo,String estado,LocalDateTime inicio){}
}
