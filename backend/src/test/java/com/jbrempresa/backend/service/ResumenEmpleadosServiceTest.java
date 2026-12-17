package com.jbrempresa.backend.service;
import org.junit.jupiter.api.*;import static org.assertj.core.api.Assertions.*;import static org.mockito.Mockito.*;
import java.util.*;import java.time.*;
import com.jbrempresa.backend.core.context.ContextoOperacion;import com.jbrempresa.backend.security.AccesoPerfilService;import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.entity.*;
class ResumenEmpleadosServiceTest {
 final ContextoOperacion contexto=mock(ContextoOperacion.class);final AccesoPerfilService accesos=mock(AccesoPerfilService.class);final AgendaEmpleadoService personal=mock(AgendaEmpleadoService.class);
 final RecursoOperativoRepository recursos=mock(RecursoOperativoRepository.class);final RecursoAgendableRepository agendas=mock(RecursoAgendableRepository.class);final TareaReservaRepository tareas=mock(TareaReservaRepository.class);final ReservaRepository reservas=mock(ReservaRepository.class);
 final ResumenEmpleadosService servicio=new ResumenEmpleadosService(contexto,accesos,personal,recursos,agendas,tareas,reservas);
 final LocalDateTime ahora=LocalDateTime.of(2026,9,27,12,0);
 @BeforeEach void preparar(){when(contexto.empresaId()).thenReturn(1L);when(contexto.fechaActual()).thenReturn(ahora);when(accesos.permite(null,"EMPLEADOS")).thenReturn(true);perfil("Empleado");}
 void perfil(String nombre){var p=new Perfil();p.setPerNom(nombre);when(accesos.perfil(null)).thenReturn(p);}
 RecursoAgendable agenda(){var a=new RecursoAgendable();a.setRagId(8L);a.setRagTip("EMPLEADO");a.setRagRefId(2L);a.setRagNom("Ana");return a;}
 TareaReserva tarea(long id,String estado,LocalDateTime fecha){var t=new TareaReserva();t.setTarId(id);t.setRagId(8L);t.setTarEst(estado);t.setTarIniPre(fecha);t.setTarTit("Tarea");t.setTarDurMin(20);return t;}
 @Test void empleadoSoloConsultaSuAgendaYSeparaHoyDePendientesAcumulados(){
 when(personal.agendaPropiaResumen()).thenReturn(Optional.of(agenda()));
 when(tareas.resumen(1L,List.of(8L),ahora.toLocalDate().atStartOfDay(),ahora.toLocalDate().plusDays(1).atStartOfDay())).thenReturn(List.of(tarea(1,"PENDIENTE",ahora.minusDays(1)),tarea(2,"EN_CURSO",ahora),tarea(3,"FINALIZADO",ahora),tarea(4,"PENDIENTE",ahora.plusDays(1))));
 var r=servicio.consultar();assertThat(r.equipo()).isFalse();assertThat(r.tareasHoy()).isEqualTo(2);assertThat(r.pendientes()).isEqualTo(2);assertThat(r.enCurso()).isEqualTo(1);assertThat(r.finalizadasHoy()).isEqualTo(1);assertThat(r.recursos()).isEmpty();assertThat(r.pendientesDetalle().get(0).id()).isEqualTo(1);
 verifyNoInteractions(recursos,agendas);verify(reservas).proximasResumen(eq(1L),eq(List.of(8L)),eq(ahora),eq(org.springframework.data.domain.PageRequest.of(0,5)));
 }
 @Test void empleadoSinAgendaObtieneEstadoVacioSinConsultarDatosAjenos(){when(personal.agendaPropiaResumen()).thenReturn(Optional.empty());assertThat(servicio.consultar().agendaDisponible()).isFalse();verifyNoInteractions(recursos,agendas,tareas,reservas);}
 @Test void jefeCuentaBajasYOperatividadSinHistoricosYLimitaAgendas(){perfil("Jefe");var activo=new RecursoOperativo();activo.setReoId(2L);activo.setReoTip("EMPLEADO");activo.setReoOpe(true);activo.setReoTipMov("A");var baja=new RecursoOperativo();baja.setReoId(3L);baja.setReoTip("EMPLEADO");baja.setReoTipMov("B");baja.setReoOpe(false);
 when(recursos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of(activo,baja));var agendaBaja=agenda();agendaBaja.setRagId(9L);agendaBaja.setRagRefId(3L);when(agendas.findByEmpIdAndRagActTrueOrderByRagTipAscRagNomAsc(1L)).thenReturn(List.of(agenda(),agendaBaja));
 var r=servicio.consultar();assertThat(r.equipo()).isTrue();assertThat(r.recursos().get(0).activos()).isEqualTo(1);assertThat(r.recursos().get(0).inactivos()).isEqualTo(1);assertThat(r.carga()).hasSize(1);verify(tareas).resumen(eq(1L),eq(List.of(8L)),any(),any());verifyNoInteractions(personal);}
 @Test void administradorNecesitaEmpresaConcreta(){perfil("Administrador");assertThatThrownBy(()->servicio.consultar()).hasMessageContaining("Seleccione una empresa");verifyNoInteractions(recursos,agendas,tareas,reservas);}
 @Test void deniegaOtrosPerfilesYModuloNoAutorizado(){perfil("Cliente");assertThatThrownBy(()->servicio.consultar()).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);perfil("Jefe");when(accesos.permite(null,"EMPLEADOS")).thenReturn(false);assertThatThrownBy(()->servicio.consultar()).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);verifyNoInteractions(recursos,agendas,tareas,reservas);}
}
