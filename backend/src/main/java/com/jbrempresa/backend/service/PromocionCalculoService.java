package com.jbrempresa.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import org.springframework.stereotype.Service;
import com.jbrempresa.backend.entity.Promocion;
import com.jbrempresa.backend.repository.PromocionRepository;
import com.jbrempresa.backend.repository.TipoArticuloRepository;

@Service
public class PromocionCalculoService {
    public record Linea(int indice, Long productoId, String tipoProducto, int cantidad, BigDecimal precioUnitario) {}
    public record Aplicada(Long id, String nombre, BigDecimal descuento) {}
    public record Resultado(Map<Integer,BigDecimal> descuentos, BigDecimal descuentoTotal, List<Aplicada> promociones) {}
    private record Unidad(int linea, BigDecimal precio) {}
    private record Candidata(Promocion promocion, Map<Integer,BigDecimal> descuentos, BigDecimal total) {}
    private final PromocionRepository promociones;
    private final TipoArticuloRepository tipos;
    public PromocionCalculoService(PromocionRepository promociones, TipoArticuloRepository tipos){this.promociones=promociones;this.tipos=tipos;}

    public Resultado calcular(Long empresa, List<Linea> lineas, String canal){
        List<Candidata> candidatas=promociones.findByEmpIdAndPrmActTrueOrderByPrmId(empresa).stream()
                .filter(p->vigente(p,canal)).map(p->candidata(empresa,p,lineas)).filter(c->c.total().signum()>0).toList();
        Candidata mejorNoAcumulable=candidatas.stream().filter(c->!Boolean.TRUE.equals(c.promocion().getPrmAcu())).max(Comparator.comparing(Candidata::total)).orElse(null);
        Map<Integer,BigDecimal> acumuladas=new HashMap<>();List<Aplicada> aplicadasAcumulables=new ArrayList<>();
        candidatas.stream().filter(c->Boolean.TRUE.equals(c.promocion().getPrmAcu())).forEach(c->{sumar(acumuladas,c.descuentos());aplicadasAcumulables.add(new Aplicada(c.promocion().getPrmId(),c.promocion().getPrmNom(),c.total()));});
        limitar(acumuladas,lineas);BigDecimal totalAcumulable=suma(acumuladas);
        if(mejorNoAcumulable!=null&&mejorNoAcumulable.total().compareTo(totalAcumulable)>0)return new Resultado(mejorNoAcumulable.descuentos(),mejorNoAcumulable.total(),List.of(new Aplicada(mejorNoAcumulable.promocion().getPrmId(),mejorNoAcumulable.promocion().getPrmNom(),mejorNoAcumulable.total())));
        return new Resultado(Map.copyOf(acumuladas),totalAcumulable,List.copyOf(aplicadasAcumulables));
    }
    private Candidata candidata(Long empresa,Promocion p,List<Linea> lineas){
        List<Unidad> unidades=new ArrayList<>();for(Linea l:lineas)if(aplica(empresa,p,l))for(int i=0;i<l.cantidad();i++)unidades.add(new Unidad(l.indice(),n(l.precioUnitario())));
        int grupo=Math.max(1,Optional.ofNullable(p.getPrmCan()).orElse(1));int grupos=unidades.size()/grupo;if(!Boolean.TRUE.equals(p.getPrmRep()))grupos=Math.min(grupos,1);int usadas=grupos*grupo;
        Map<Integer,BigDecimal> descuentos=new HashMap<>();if(usadas==0)return new Candidata(p,Map.of(),BigDecimal.ZERO);
        unidades.sort(Comparator.comparing(Unidad::precio).reversed());List<Unidad> seleccion=new ArrayList<>(unidades.subList(0,usadas));BigDecimal valor=n(p.getPrmVal());
        if("UNIDADES_GRATIS".equals(p.getPrmTip())){int gratis=Math.max(0,valor.intValue())*grupos;seleccion.stream().sorted(Comparator.comparing(Unidad::precio)).limit(gratis).forEach(u->add(descuentos,u.linea(),u.precio()));}
        else if("PORCENTAJE".equals(p.getPrmTip()))seleccion.forEach(u->add(descuentos,u.linea(),u.precio().multiply(valor).divide(BigDecimal.valueOf(100),4,RoundingMode.HALF_UP)));
        else if("IMPORTE".equals(p.getPrmTip()))repartir(descuentos,seleccion,valor.multiply(BigDecimal.valueOf(grupos)));
        else if("PRECIO_FIJO".equals(p.getPrmTip())){for(int g=0;g<grupos;g++){List<Unidad> bloque=seleccion.subList(g*grupo,(g+1)*grupo);BigDecimal ahorro=bloque.stream().map(Unidad::precio).reduce(BigDecimal.ZERO,BigDecimal::add).subtract(valor);if(ahorro.signum()>0)repartir(descuentos,bloque,ahorro);}}
        limitar(descuentos,lineas);return new Candidata(p,Map.copyOf(descuentos),suma(descuentos));
    }
    private boolean aplica(Long empresa,Promocion p,Linea l){if(l.productoId()==null)return false;if("TODOS".equals(p.getPrmAmb()))return true;Set<String> refs=new HashSet<>(Arrays.asList(Optional.ofNullable(p.getPrmRef()).orElse("").split(",")));if("PRODUCTOS".equals(p.getPrmAmb()))return refs.contains(String.valueOf(l.productoId()));if("TIPOS".equals(p.getPrmAmb())){for(String ref:refs)try{var t=tipos.findByEmpIdAndIdAndClase(empresa,Long.valueOf(ref.trim()),"PRODUCTO");if(t.isPresent()&&t.get().getNombre().equalsIgnoreCase(l.tipoProducto()))return true;}catch(NumberFormatException ignored){} }return false;}
    private boolean vigente(Promocion p,String canal){if(!"TODOS".equalsIgnoreCase(p.getPrmCanales())&&!canal.equalsIgnoreCase(p.getPrmCanales()))return false;java.time.LocalDate h=java.time.LocalDate.now();java.time.LocalTime a=java.time.LocalTime.now();if(p.getPrmFecIni()!=null&&h.isBefore(p.getPrmFecIni())||p.getPrmFecFin()!=null&&h.isAfter(p.getPrmFecFin())||p.getPrmHorIni()!=null&&a.isBefore(p.getPrmHorIni())||p.getPrmHorFin()!=null&&a.isAfter(p.getPrmHorFin()))return false;return switch(h.getDayOfWeek()){case MONDAY->Boolean.TRUE.equals(p.getPrmLun());case TUESDAY->Boolean.TRUE.equals(p.getPrmMar());case WEDNESDAY->Boolean.TRUE.equals(p.getPrmMie());case THURSDAY->Boolean.TRUE.equals(p.getPrmJue());case FRIDAY->Boolean.TRUE.equals(p.getPrmVie());case SATURDAY->Boolean.TRUE.equals(p.getPrmSab());case SUNDAY->Boolean.TRUE.equals(p.getPrmDom());};}
    private void repartir(Map<Integer,BigDecimal>d,List<Unidad>u,BigDecimal importe){BigDecimal total=u.stream().map(Unidad::precio).reduce(BigDecimal.ZERO,BigDecimal::add);if(total.signum()==0)return;BigDecimal restante=importe.min(total);for(int i=0;i<u.size();i++){Unidad x=u.get(i);BigDecimal parte=i==u.size()-1?restante:importe.min(total).multiply(x.precio()).divide(total,4,RoundingMode.HALF_UP);parte=parte.min(restante);add(d,x.linea(),parte);restante=restante.subtract(parte);}}
    private void limitar(Map<Integer,BigDecimal>d,List<Linea>ls){for(Linea l:ls)d.computeIfPresent(l.indice(),(k,v)->v.min(n(l.precioUnitario()).multiply(BigDecimal.valueOf(l.cantidad()))).setScale(2,RoundingMode.HALF_UP));}
    private void sumar(Map<Integer,BigDecimal>a,Map<Integer,BigDecimal>b){b.forEach((k,v)->add(a,k,v));}private void add(Map<Integer,BigDecimal>m,int k,BigDecimal v){m.merge(k,v,BigDecimal::add);}private BigDecimal suma(Map<Integer,BigDecimal>m){return m.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);}private BigDecimal n(BigDecimal v){return Optional.ofNullable(v).orElse(BigDecimal.ZERO);}
}
