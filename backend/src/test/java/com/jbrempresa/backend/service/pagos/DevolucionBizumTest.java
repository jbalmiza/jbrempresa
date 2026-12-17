package com.jbrempresa.backend.service.pagos;

import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;
import com.jbrempresa.backend.core.security.CifradoDatosSensibles;
import com.jbrempresa.backend.entity.DevolucionBizum;
import com.jbrempresa.backend.entity.PagoBizum;
import com.jbrempresa.backend.repository.DevolucionBizumRepository;
import com.jbrempresa.backend.repository.PagoBizumRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DevolucionBizumTest {
    static final String CLAVE="sq7HjrUOBfKmC576ILgskD5srU870gJ7";
    final PagoBizumRepository pagos=mock(PagoBizumRepository.class);
    final DevolucionBizumRepository devoluciones=mock(DevolucionBizumRepository.class);
    final ConfiguracionRedsysBizumService cfg=mock(ConfiguracionRedsysBizumService.class);
    final CifradoDatosSensibles cifrado=mock(CifradoDatosSensibles.class);
    final RedsysDevolucionGateway gateway=mock(RedsysDevolucionGateway.class);
    final PlatformTransactionManager transacciones=mock(PlatformTransactionManager.class);
    final List<DevolucionBizum> lista=new ArrayList<>();
    DevolucionBizumService servicio;PagoBizum pago;

    @BeforeEach void preparar(){
        when(transacciones.getTransaction(any())).thenAnswer(i->new SimpleTransactionStatus());
        pago=new PagoBizum();pago.id=7L;pago.empId=3L;pago.pedidoId=4L;pago.referencia="000000000007";
        pago.importe=new BigDecimal("12.50");pago.estado="PAGADO";pago.comercio="999008881";
        pago.terminal="1";pago.entorno="PRUEBAS";pago.claveCifrada="cifrada";
        when(pagos.bloquearPorEmpresa(3L,7L)).thenReturn(Optional.of(pago));
        when(pagos.findById(7L)).thenReturn(Optional.of(pago));
        when(devoluciones.findByEmpIdAndPagoIdOrderByCreadoAsc(3L,7L)).thenAnswer(i->List.copyOf(lista));
        when(devoluciones.findByEmpIdAndClavePeticion(eq(3L),anyString())).thenAnswer(i->lista.stream().filter(d->d.clavePeticion.equals(i.getArgument(1))).findFirst());
        when(devoluciones.save(any())).thenAnswer(i->{DevolucionBizum d=i.getArgument(0);d.id=(long)lista.size()+1;lista.add(d);return d;});
        when(devoluciones.findByEmpIdAndId(eq(3L),anyLong())).thenAnswer(i->lista.stream().filter(d->d.id.equals(i.getArgument(1))).findFirst());
        when(devoluciones.bloquearPorEmpresa(eq(3L),anyLong())).thenAnswer(i->lista.stream().filter(d->d.id.equals(i.getArgument(1))).findFirst());
        when(cfg.estado(3L)).thenReturn(new ConfiguracionRedsysBizumService.EstadoConfiguracion(true,true,"REDSYS","PRUEBAS",false,List.of()));
        when(cfg.valorOpcional(3L,ConfiguracionRedsysBizumService.COMERCIO,"")).thenReturn(pago.comercio);
        when(cfg.valorOpcional(3L,ConfiguracionRedsysBizumService.TERMINAL,"")).thenReturn(pago.terminal);
        when(cifrado.descifrar("cifrada")).thenReturn(CLAVE);
        servicio=new DevolucionBizumService(pagos,devoluciones,cfg,cifrado,gateway,transacciones);
    }

    DevolucionBizumService.Salida solicitar(String importe){return servicio.solicitar(3L,7L,new DevolucionBizumService.Entrada(UUID.randomUUID(),new BigDecimal(importe),"Incidencia"),"JEFE");}

    @Test void noSuperaCobroEIdempotenciaEvitaDuplicar(){
        var clave=UUID.randomUUID();var entrada=new DevolucionBizumService.Entrada(clave,new BigDecimal("10.00"),"Incidencia");
        var primera=servicio.solicitar(3L,7L,entrada,"JEFE");
        assertThat(servicio.solicitar(3L,7L,entrada,"JEFE").id()).isEqualTo(primera.id());
        assertThat(lista).hasSize(1);
        assertThatThrownBy(()->solicitar("2.51")).isInstanceOf(ResponseStatusException.class);
        assertThat(servicio.consultar(3L,7L).disponible()).isEqualByComparingTo("2.50");
    }

    @Test void soloCobrosConfirmadosYEmpresaPropia(){
        pago.estado="PENDIENTE";
        assertThatThrownBy(()->solicitar("1.00")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(()->servicio.consultar(4L,7L)).isInstanceOf(ResponseStatusException.class);
    }

    @Test void aceptarRespuestaFirmadaLiberaSaldoSoloUnaVez(){
        var d=solicitar("5.00");
        when(gateway.enviar(any(),any(),eq(CLAVE))).thenReturn(new RedsysDevolucionGateway.Resultado(true,"0900"));
        assertThat(servicio.enviarPrueba(3L,d.id()).estado()).isEqualTo("ACEPTADA");
        assertThatThrownBy(()->servicio.enviarPrueba(3L,d.id())).isInstanceOf(ResponseStatusException.class);
        assertThat(servicio.consultar(3L,7L).devuelto()).isEqualByComparingTo("5.00");
        assertThat(servicio.consultar(3L,7L).disponible()).isEqualByComparingTo("7.50");
        verify(gateway,times(1)).enviar(any(),any(),eq(CLAVE));
    }

    @Test void respuestaInciertaNoPermiteSegundoEnvioNiLiberaSaldo(){
        var d=solicitar("12.50");
        when(gateway.enviar(any(),any(),eq(CLAVE))).thenThrow(new IllegalStateException("timeout"));
        assertThat(servicio.enviarPrueba(3L,d.id()).estado()).isEqualTo("INCIERTA");
        assertThat(servicio.consultar(3L,7L).comprometido()).isEqualByComparingTo("12.50");
        assertThatThrownBy(()->servicio.enviarPrueba(3L,d.id())).isInstanceOf(ResponseStatusException.class);
        verify(gateway,times(1)).enviar(any(),any(),eq(CLAVE));
    }

    @Test void cancelarSolicitudSinEnviarRecuperaDisponible(){
        var d=solicitar("5.00");
        assertThat(servicio.cancelar(3L,d.id()).estado()).isEqualTo("CANCELADA");
        assertThat(servicio.consultar(3L,7L).disponible()).isEqualByComparingTo("12.50");
        assertThatThrownBy(()->servicio.cancelar(3L,d.id())).isInstanceOf(ResponseStatusException.class);
    }

    @Test void produccionNuncaSalePorElBotonDePruebas(){
        var d=solicitar("1.00");pago.entorno="PRODUCCION";
        assertThatThrownBy(()->servicio.enviarPrueba(3L,d.id())).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(gateway);
    }
}
