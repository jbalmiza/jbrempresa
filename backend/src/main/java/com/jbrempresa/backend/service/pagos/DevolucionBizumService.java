package com.jbrempresa.backend.service.pagos;

import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;
import com.jbrempresa.backend.core.security.CifradoDatosSensibles;
import com.jbrempresa.backend.entity.DevolucionBizum;
import com.jbrempresa.backend.entity.PagoBizum;
import com.jbrempresa.backend.repository.DevolucionBizumRepository;
import com.jbrempresa.backend.repository.PagoBizumRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DevolucionBizumService {
    private static final Set<String> COBRADOS=Set.of("PAGADO","COBRADO_PENDIENTE","COBRADO_REVISION");
    private static final Set<String> COMPROMETIDOS=Set.of("SOLICITADA","ENVIANDO","INCIERTA","ACEPTADA");
    private final PagoBizumRepository pagos;
    private final DevolucionBizumRepository devoluciones;
    private final ConfiguracionRedsysBizumService configuracion;
    private final CifradoDatosSensibles cifrado;
    private final RedsysDevolucionGateway gateway;
    private final TransactionTemplate transaccion;

    public DevolucionBizumService(PagoBizumRepository pagos,DevolucionBizumRepository devoluciones,
            ConfiguracionRedsysBizumService configuracion,CifradoDatosSensibles cifrado,
            RedsysDevolucionGateway gateway,PlatformTransactionManager transacciones){
        this.pagos=pagos;this.devoluciones=devoluciones;this.configuracion=configuracion;
        this.cifrado=cifrado;this.gateway=gateway;this.transaccion=new TransactionTemplate(transacciones);
    }

    public record Entrada(UUID clave,BigDecimal importe,String motivo){}
    public record Salida(Long id,Long empresa,Long pago,String referencia,BigDecimal importe,String motivo,
                         String estado,String usuario,LocalDateTime creado,LocalDateTime fecha,String respuesta){}
    public record Resumen(Long pago,BigDecimal cobrado,BigDecimal devuelto,BigDecimal comprometido,
                          BigDecimal disponible,String conciliacion,boolean pruebasDisponibles,List<Salida> devoluciones){}
    private record Envio(PagoBizum pago,DevolucionBizum devolucion,String clave){}

    public Resumen consultar(Long empresa,Long id){
        PagoBizum pago=pagos.findById(id).filter(p->empresa.equals(p.empId)).orElseThrow(()->ausente());
        List<DevolucionBizum> lista=devoluciones.findByEmpIdAndPagoIdOrderByCreadoAsc(empresa,id);
        BigDecimal devuelto=suma(lista,Set.of("ACEPTADA"));
        BigDecimal comprometido=suma(lista,Set.of("SOLICITADA","ENVIANDO","INCIERTA"));
        BigDecimal disponible=pago.importe.subtract(devuelto).subtract(comprometido).max(BigDecimal.ZERO);
        String conciliacion=lista.stream().anyMatch(d->Set.of("ENVIANDO","INCIERTA").contains(d.estado))||"COBRADO_REVISION".equals(pago.estado)
                ?"REQUIERE_CONTRASTE":lista.stream().anyMatch(d->"ACEPTADA".equals(d.estado))?"DEVOLUCION_FIRMADA":"SIN_CONTRASTE_BANCARIO";
        List<Salida> salidas=lista.stream().sorted((a,b)->{
            boolean ap=pendiente(a),bp=pendiente(b);if(ap!=bp)return ap?-1:1;
            return ap?a.creado.compareTo(b.creado):b.creado.compareTo(a.creado);
        }).map(this::salida).toList();
        var cfg=configuracion.estado(empresa);
        boolean pruebasDisponibles="PRUEBAS".equals(pago.entorno)&&"PRUEBAS".equals(cfg.entorno())&&cfg.preparada()
                &&pago.comercio.equals(configuracion.valorOpcional(empresa,ConfiguracionRedsysBizumService.COMERCIO,""))
                &&pago.terminal.equals(configuracion.valorOpcional(empresa,ConfiguracionRedsysBizumService.TERMINAL,""));
        return new Resumen(id,pago.importe,devuelto,comprometido,disponible,conciliacion,pruebasDisponibles,salidas);
    }

    public Salida solicitar(Long empresa,Long pagoId,Entrada entrada,String usuario){
        if(entrada==null||entrada.clave()==null||entrada.importe()==null||entrada.motivo()==null||entrada.motivo().isBlank()||entrada.motivo().trim().length()>300)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Indique importe y motivo de la devolución.");
        BigDecimal importe=entrada.importe();
        if(importe.scale()>2||importe.signum()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El importe debe ser positivo y tener como máximo dos decimales.");
        return transaccion.execute(estado->{
            PagoBizum pago=pagos.bloquearPorEmpresa(empresa,pagoId).orElseThrow(()->ausente());
            var anterior=devoluciones.findByEmpIdAndClavePeticion(empresa,entrada.clave().toString());
            if(anterior.isPresent()){
                DevolucionBizum d=anterior.get();
                if(!d.pagoId.equals(pagoId)||d.importe.compareTo(importe)!=0||!d.motivo.equals(entrada.motivo().trim()))throw conflicto("La solicitud ya existe con otros datos.");
                return salida(d);
            }
            if(!COBRADOS.contains(pago.estado))throw conflicto("Solo se puede devolver un cobro confirmado.");
            BigDecimal ocupado=suma(devoluciones.findByEmpIdAndPagoIdOrderByCreadoAsc(empresa,pagoId),COMPROMETIDOS);
            if(importe.compareTo(pago.importe.subtract(ocupado))>0)throw conflicto("El importe supera el saldo disponible para devolución.");
            DevolucionBizum d=new DevolucionBizum();d.empId=empresa;d.pagoId=pagoId;d.referencia=pago.referencia;
            d.clavePeticion=entrada.clave().toString();d.importe=importe;d.motivo=entrada.motivo().trim();
            d.estado="SOLICITADA";d.usuario=usuario;d.creado=LocalDateTime.now();d.actualizado=d.creado;
            return salida(devoluciones.save(d));
        });
    }

    public Salida cancelar(Long empresa,Long id){return transaccion.execute(estado->{
        DevolucionBizum d=devoluciones.bloquearPorEmpresa(empresa,id).orElseThrow(()->ausente());
        if(!"SOLICITADA".equals(d.estado))throw conflicto("La devolución ya fue enviada o cerrada.");
        d.estado="CANCELADA";d.actualizado=LocalDateTime.now();return salida(d);
    });}

    public Salida enviarPrueba(Long empresa,Long id){
        Envio envio=transaccion.execute(estado->reservarEnvio(empresa,id));
        RedsysDevolucionGateway.Resultado resultado=null;
        try{resultado=gateway.enviar(envio.pago(),envio.devolucion(),envio.clave());}
        catch(Exception ignored){/* La operación pudo llegar al banco: no se reenvía automáticamente. */}
        final RedsysDevolucionGateway.Resultado recibido=resultado;
        return transaccion.execute(estado->{
            DevolucionBizum d=devoluciones.bloquearPorEmpresa(empresa,id).orElseThrow(()->ausente());
            if(!"ENVIANDO".equals(d.estado))throw conflicto("La devolución cambió durante el envío.");
            d.estado=recibido==null?"INCIERTA":recibido.aceptada()?"ACEPTADA":"RECHAZADA";
            d.respuesta=recibido==null?null:recibido.codigo();d.actualizado=LocalDateTime.now();
            return salida(d);
        });
    }

    private Envio reservarEnvio(Long empresa,Long id){
        DevolucionBizum vista=devoluciones.findByEmpIdAndId(empresa,id).orElseThrow(()->ausente());
        PagoBizum pago=pagos.bloquearPorEmpresa(empresa,vista.pagoId).orElseThrow(()->ausente());
        DevolucionBizum d=devoluciones.bloquearPorEmpresa(empresa,id).orElseThrow(()->ausente());
        if(!"SOLICITADA".equals(d.estado))throw conflicto("Esta solicitud no se puede reenviar.");
        var cfg=configuracion.estado(empresa);
        if(!"PRUEBAS".equals(pago.entorno)||!"PRUEBAS".equals(cfg.entorno())||!cfg.preparada())
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"El envío de devoluciones solo está habilitado en pruebas.");
        if(!pago.comercio.equals(configuracion.valorOpcional(empresa,ConfiguracionRedsysBizumService.COMERCIO,""))
                ||!pago.terminal.equals(configuracion.valorOpcional(empresa,ConfiguracionRedsysBizumService.TERMINAL,"")))
            throw conflicto("La configuración del comercio cambió desde el cobro original.");
        d.estado="ENVIANDO";d.actualizado=LocalDateTime.now();
        return new Envio(pago,d,cifrado.descifrar(pago.claveCifrada));
    }

    private BigDecimal suma(List<DevolucionBizum> lista,Set<String> estados){return lista.stream().filter(d->estados.contains(d.estado)).map(d->d.importe).reduce(BigDecimal.ZERO,BigDecimal::add);}
    private boolean pendiente(DevolucionBizum d){return Set.of("SOLICITADA","ENVIANDO","INCIERTA").contains(d.estado);}
    private Salida salida(DevolucionBizum d){return new Salida(d.id,d.empId,d.pagoId,d.referencia,d.importe,d.motivo,d.estado,d.usuario,d.creado,d.actualizado,d.respuesta);}
    private ResponseStatusException conflicto(String motivo){return new ResponseStatusException(HttpStatus.CONFLICT,motivo);}
    private ResponseStatusException ausente(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Devolución no encontrada.");}
}
