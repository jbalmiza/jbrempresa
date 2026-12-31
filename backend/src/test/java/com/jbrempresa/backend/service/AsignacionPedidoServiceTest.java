package com.jbrempresa.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.exception.ReglaNegocioException;
import com.jbrempresa.backend.repository.*;

class AsignacionPedidoServiceTest {
    ProductoRepository productos=mock(ProductoRepository.class); ServicioRepository servicios=mock(ServicioRepository.class);
    RecursoOperativoRepository operativos=mock(RecursoOperativoRepository.class); RecursoCapacidadRepository capacidades=mock(RecursoCapacidadRepository.class);
    RecursoAgendableRepository agendas=mock(RecursoAgendableRepository.class); HorarioRecursoRepository horarios=mock(HorarioRecursoRepository.class);
    ExcepcionRecursoRepository excepciones=mock(ExcepcionRecursoRepository.class); ReservaRepository reservas=mock(ReservaRepository.class);
    ReservaRecursoRepository asignaciones=mock(ReservaRecursoRepository.class); TareaReservaRepository tareas=mock(TareaReservaRepository.class); DocumentoVentaRepository pedidosRepo=mock(DocumentoVentaRepository.class);
    AsignacionPedidoService servicio=new AsignacionPedidoService(productos,servicios,operativos,capacidades,agendas,horarios,excepciones,reservas,asignaciones,tareas,pedidosRepo);

    @Test void pedidoFuturoRespetaLaFranjaSolicitadaYElHorarioDelEmpleado() {
        LocalDate dia=LocalDate.now().plusDays(3);
        DocumentoVenta pedido=pedido();
        pedido.setDovPlanIni(dia.atTime(20,0));
        pedido.setDovPlanFin(dia.atTime(23,0));
        DocumentoVentaDetalle linea=linea(1,30);
        Producto producto=new Producto();producto.setProTipPro("PIZZAS");producto.setProDurMin(30);
        RecursoOperativo empleado=new RecursoOperativo();empleado.setReoId(7L);empleado.setReoTip("EMPLEADO");empleado.setReoTipMov("A");empleado.setReoOpe(true);
        RecursoCapacidad capacidad=new RecursoCapacidad();capacidad.setRecOri("PRODUCTO");capacidad.setRecTip("PIZZAS");capacidad.setRecAct(true);
        RecursoAgendable agenda=new RecursoAgendable();agenda.setRagId(9L);agenda.setRagCap(1);agenda.setRagMarPre(30);agenda.setRagMarPos(30);
        HorarioRecurso horario=new HorarioRecurso();horario.setHorDia(dia.getDayOfWeek().getValue());horario.setHorIni(LocalTime.of(19,30));horario.setHorFin(LocalTime.of(23,30));
        when(productos.findByEmpIdAndProIdAndProActTrue(1L,3L)).thenReturn(Optional.of(producto));
        when(operativos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of(empleado));
        when(capacidades.findByEmpIdAndReoIdOrderByRecOriAscRecTipAsc(1L,7L)).thenReturn(List.of(capacidad));
        when(agendas.findByEmpIdAndRagTipAndRagRefIdAndRagActTrue(1L,"EMPLEADO",7L)).thenReturn(Optional.of(agenda));
        when(horarios.findByEmpIdAndRagIdAndHorActTrueOrderByHorDiaAscHorIniAsc(1L,9L)).thenReturn(List.of(horario));
        when(excepciones.findByEmpIdAndRagIdAndExrFecBetweenAndExrActTrueOrderByExrFecAscExrIniAsc(eq(1L),eq(9L),any(),any())).thenReturn(List.of());
        when(asignaciones.contarSolapamientos(eq(1L),eq(9L),any(),any(),isNull())).thenReturn(0L);
        when(reservas.save(any())).thenAnswer(i->{Reserva r=i.getArgument(0);r.setResId(20L);return r;});

        servicio.asignar(pedido,List.of(linea));

        ArgumentCaptor<Reserva> reserva=ArgumentCaptor.forClass(Reserva.class);
        verify(reservas).save(reserva.capture());
        assertEquals(dia.atTime(20,0),reserva.getValue().getResIni());
        assertEquals(dia.atTime(20,30),reserva.getValue().getResFin());
    }

    @Test void mantieneTodaLaCantidadEnUnaTarea() {
        DocumentoVenta pedido=pedido(); DocumentoVentaDetalle linea=linea(4,5); Producto producto=new Producto();producto.setProTipPro("BOCADILLOS");producto.setProDurMin(5);
        RecursoOperativo empleado=new RecursoOperativo();empleado.setReoId(7L);empleado.setReoTip("EMPLEADO");empleado.setReoTipMov("A");empleado.setReoOpe(true);
        RecursoCapacidad capacidad=new RecursoCapacidad();capacidad.setRecOri("PRODUCTO");capacidad.setRecTip("BOCADILLOS");capacidad.setRecAct(true);
        RecursoAgendable agenda=new RecursoAgendable();agenda.setRagId(9L);agenda.setRagCap(1);agenda.setRagMarPre(0);agenda.setRagMarPos(0);
        HorarioRecurso horario=new HorarioRecurso();horario.setHorDia(LocalDate.now().getDayOfWeek().getValue());horario.setHorIni(LocalTime.MIN);horario.setHorFin(LocalTime.MAX);
        when(productos.findByEmpIdAndProIdAndProActTrue(1L,3L)).thenReturn(Optional.of(producto));when(operativos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of(empleado));
        when(capacidades.findByEmpIdAndReoIdOrderByRecOriAscRecTipAsc(1L,7L)).thenReturn(List.of(capacidad));when(agendas.findByEmpIdAndRagTipAndRagRefIdAndRagActTrue(1L,"EMPLEADO",7L)).thenReturn(Optional.of(agenda));
        when(horarios.findByEmpIdAndRagIdAndHorActTrueOrderByHorDiaAscHorIniAsc(1L,9L)).thenReturn(List.of(horario));when(excepciones.findByEmpIdAndRagIdAndExrFecBetweenAndExrActTrueOrderByExrFecAscExrIniAsc(eq(1L),eq(9L),any(),any())).thenReturn(List.of());when(asignaciones.contarSolapamientos(eq(1L),eq(9L),any(),any(),isNull())).thenReturn(0L);
        AtomicLong ids=new AtomicLong(1);when(reservas.save(any())).thenAnswer(i->{Reserva r=i.getArgument(0);r.setResId(ids.getAndIncrement());return r;});
        servicio.asignar(pedido,List.of(linea));
        ArgumentCaptor<TareaReserva> captor=ArgumentCaptor.forClass(TareaReserva.class);verify(tareas).save(captor.capture());
        assertEquals(4,captor.getValue().getTarCan());assertEquals(5,captor.getValue().getTarDurUni());assertEquals(20,captor.getValue().getTarDurMin());assertEquals(9L,captor.getValue().getRagId());
    }

    @Test void rechazaElPedidoSiNoExisteEmpleadoCapacitado() {
        DocumentoVenta pedido=pedido();DocumentoVentaDetalle linea=linea(1,5);Producto producto=new Producto();producto.setProTipPro("BOCADILLOS");producto.setProDurMin(5);
        when(productos.findByEmpIdAndProIdAndProActTrue(1L,3L)).thenReturn(Optional.of(producto));when(operativos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of());
        ReglaNegocioException error=assertThrows(ReglaNegocioException.class,()->servicio.asignar(pedido,List.of(linea)));
        assertTrue(error.getMessage().contains("BOCADILLOS"));verifyNoInteractions(reservas,asignaciones);verify(tareas,never()).save(any());
    }

    @Test void creaUnSoloRepartoPorPedido() {
        DocumentoVenta pedido=pedido();pedido.setDovMod("DOMICILIO");pedido.setDovDirEnv("Calle de prueba");
        RecursoOperativo empleado=new RecursoOperativo();empleado.setReoId(8L);empleado.setReoTip("EMPLEADO");empleado.setReoTipMov("A");empleado.setReoOpe(true);
        RecursoCapacidad capacidad=new RecursoCapacidad();capacidad.setRecOri("SERVICIO");capacidad.setRecTip("REPARTO");capacidad.setRecAct(true);
        RecursoAgendable agenda=new RecursoAgendable();agenda.setRagId(10L);agenda.setRagCap(1);agenda.setRagMarPre(0);agenda.setRagMarPos(0);
        HorarioRecurso horario=new HorarioRecurso();horario.setHorDia(LocalDate.now().getDayOfWeek().getValue());horario.setHorIni(LocalTime.MIN);horario.setHorFin(LocalTime.MAX);
        when(tareas.findActivasByPedido(1L,2L)).thenReturn(List.of());when(operativos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of(empleado));when(capacidades.findByEmpIdAndReoIdOrderByRecOriAscRecTipAsc(1L,8L)).thenReturn(List.of(capacidad));when(agendas.findByEmpIdAndRagTipAndRagRefIdAndRagActTrue(1L,"EMPLEADO",8L)).thenReturn(Optional.of(agenda));when(horarios.findByEmpIdAndRagIdAndHorActTrueOrderByHorDiaAscHorIniAsc(1L,10L)).thenReturn(List.of(horario));when(excepciones.findByEmpIdAndRagIdAndExrFecBetweenAndExrActTrueOrderByExrFecAscExrIniAsc(eq(1L),eq(10L),any(),any())).thenReturn(List.of());when(asignaciones.contarSolapamientos(eq(1L),eq(10L),any(),any(),isNull())).thenReturn(0L);when(reservas.save(any())).thenAnswer(i->{Reserva r=i.getArgument(0);r.setResId(20L);return r;});when(tareas.save(any())).thenAnswer(i->i.getArgument(0));
        TareaReserva reparto=servicio.generarReparto(pedido);
        assertEquals("SERVICIO",reparto.getTarTip());assertEquals("REPARTO",reparto.getTarHab());assertEquals(30,reparto.getTarDurMin());assertEquals(10L,reparto.getRagId());
        when(tareas.findActivasByPedido(1L,2L)).thenReturn(List.of(reparto));assertSame(reparto,servicio.generarReparto(pedido));verify(reservas,times(1)).save(any());verify(tareas,times(1)).save(any());
    }

    @Test void elServicioSePlanificaDespuesDeLaFabricacionDelPedido() {
        LocalDate dia=LocalDate.now().plusDays(2);
        DocumentoVenta pedido=pedido();
        DocumentoVentaDetalle instalacion=new DocumentoVentaDetalle();instalacion.setDvdId(7L);instalacion.setDvdTipLin("S");instalacion.setSerId(5L);instalacion.setDvdCan(1);instalacion.setDvdDurUni(60);instalacion.setDvdDurTot(60);
        DocumentoVentaDetalle ventana=linea(1,120);
        Producto producto=new Producto();producto.setProTipPro("VENTANAS");producto.setProDurMin(120);
        Servicio servicioInstalacion=new Servicio();servicioInstalacion.setSerTipSer("INSTALACIÓN");servicioInstalacion.setSerDurMin(60);
        RecursoOperativo taller=empleado(7L),montador=empleado(8L);
        RecursoCapacidad fabricar=new RecursoCapacidad();fabricar.setRecOri("PRODUCTO");fabricar.setRecTip("VENTANAS");fabricar.setRecAct(true);
        RecursoCapacidad instalar=new RecursoCapacidad();instalar.setRecOri("SERVICIO");instalar.setRecTip("INSTALACIÓN");instalar.setRecAct(true);
        RecursoAgendable agendaTaller=agenda(9L),agendaMontador=agenda(10L);
        HorarioRecurso horario=new HorarioRecurso();horario.setHorDia(dia.getDayOfWeek().getValue());horario.setHorIni(LocalTime.of(8,0));horario.setHorFin(LocalTime.of(16,0));
        when(productos.findByEmpIdAndProIdAndProActTrue(1L,3L)).thenReturn(Optional.of(producto));
        when(servicios.findByEmpIdAndSerIdAndSerActTrue(1L,5L)).thenReturn(Optional.of(servicioInstalacion));
        when(operativos.findByEmpIdAndReoActTrueOrderByReoNom(1L)).thenReturn(List.of(taller,montador));
        when(capacidades.findByEmpIdAndReoIdOrderByRecOriAscRecTipAsc(1L,7L)).thenReturn(List.of(fabricar));
        when(capacidades.findByEmpIdAndReoIdOrderByRecOriAscRecTipAsc(1L,8L)).thenReturn(List.of(instalar));
        when(agendas.findByEmpIdAndRagTipAndRagRefIdAndRagActTrue(1L,"EMPLEADO",7L)).thenReturn(Optional.of(agendaTaller));
        when(agendas.findByEmpIdAndRagTipAndRagRefIdAndRagActTrue(1L,"EMPLEADO",8L)).thenReturn(Optional.of(agendaMontador));
        when(horarios.findByEmpIdAndRagIdAndHorActTrueOrderByHorDiaAscHorIniAsc(eq(1L),anyLong())).thenReturn(List.of(horario));
        when(excepciones.findByEmpIdAndRagIdAndExrFecBetweenAndExrActTrueOrderByExrFecAscExrIniAsc(eq(1L),anyLong(),any(),any())).thenReturn(List.of());
        when(asignaciones.contarSolapamientos(eq(1L),anyLong(),any(),any(),isNull())).thenReturn(0L);
        when(tareas.findActivasByPedido(1L,2L)).thenReturn(List.of());
        AtomicLong ids=new AtomicLong(1);when(reservas.save(any())).thenAnswer(i->{Reserva r=i.getArgument(0);r.setResId(ids.getAndIncrement());return r;});

        // La instalación figura antes que la ventana en el pedido, pero se planifica al terminar su fabricación.
        servicio.asignar(pedido,List.of(instalacion,ventana),dia.atTime(8,0),null);

        ArgumentCaptor<TareaReserva> tarea=ArgumentCaptor.forClass(TareaReserva.class);
        verify(tareas,times(2)).save(tarea.capture());
        TareaReserva fabricacion=tarea.getAllValues().get(0),montaje=tarea.getAllValues().get(1);
        assertEquals("PRODUCTO",fabricacion.getTarTip());assertEquals(dia.atTime(8,0),fabricacion.getTarIniPre());assertEquals(2,fabricacion.getTarOrd());
        assertEquals("SERVICIO",montaje.getTarTip());assertEquals(dia.atTime(10,0),montaje.getTarIniPre());assertEquals(1,montaje.getTarOrd());
    }

    @Test void lineaSinDuracionNoGeneraTareaYElPedidoQuedaTerminado() {
        DocumentoVenta pedido=pedido();pedido.setDovEst("EMITIDO");
        DocumentoVentaDetalle bebida=linea(2,0);
        Producto producto=new Producto();producto.setProTipPro("BEBIDAS");producto.setProDurMin(0);
        when(productos.findByEmpIdAndProIdAndProActTrue(1L,3L)).thenReturn(Optional.of(producto));
        when(tareas.findActivasByPedido(1L,2L)).thenReturn(List.of());

        servicio.asignar(pedido,List.of(bebida));

        verify(reservas,never()).save(any());verify(tareas,never()).save(any());
        assertEquals("FINALIZADO",pedido.getDovEst());verify(pedidosRepo).save(pedido);
    }

    private RecursoOperativo empleado(Long id){RecursoOperativo r=new RecursoOperativo();r.setReoId(id);r.setReoTip("EMPLEADO");r.setReoTipMov("A");r.setReoOpe(true);return r;}
    private RecursoAgendable agenda(Long id){RecursoAgendable a=new RecursoAgendable();a.setRagId(id);a.setRagCap(1);a.setRagMarPre(0);a.setRagMarPos(0);return a;}

    private DocumentoVenta pedido(){DocumentoVenta p=new DocumentoVenta();p.setEmpId(1L);p.setDovId(2L);p.setDovNum("PED-1");p.setPerId(4L);return p;}
    private DocumentoVentaDetalle linea(int cantidad,int duracion){DocumentoVentaDetalle l=new DocumentoVentaDetalle();l.setDvdId(6L);l.setDvdTipLin("P");l.setProId(3L);l.setDvdNom("Bocadillo");l.setDvdCan(cantidad);l.setDvdDurUni(duracion);l.setDvdDurTot(cantidad*duracion);return l;}
}
