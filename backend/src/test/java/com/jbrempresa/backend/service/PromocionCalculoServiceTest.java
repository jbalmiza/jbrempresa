package com.jbrempresa.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.jbrempresa.backend.entity.Promocion;
import com.jbrempresa.backend.entity.TipoArticulo;
import com.jbrempresa.backend.repository.PromocionRepository;
import com.jbrempresa.backend.repository.TipoArticuloRepository;

@ExtendWith(MockitoExtension.class)
class PromocionCalculoServiceTest {
    @Mock PromocionRepository promociones; @Mock TipoArticuloRepository tipos;
    @Test void aplicaDosPizzasPorCatorceEuros(){
        Promocion p=new Promocion();p.setPrmId(1L);p.setPrmNom("Jueves de Pizzas");p.setPrmTip("PRECIO_FIJO");p.setPrmCan(2);p.setPrmVal(new BigDecimal("14"));p.setPrmAmb("TIPOS");p.setPrmRef("3");p.setPrmCanales("TODOS");p.setPrmRep(true);p.setPrmAcu(false);p.setPrmLun(true);p.setPrmMar(true);p.setPrmMie(true);p.setPrmJue(true);p.setPrmVie(true);p.setPrmSab(true);p.setPrmDom(true);
        TipoArticulo tipo=new TipoArticulo();tipo.setNombre("PIZZAS");when(promociones.findByEmpIdAndPrmActTrueOrderByPrmId(1L)).thenReturn(List.of(p));when(tipos.findByEmpIdAndIdAndClase(1L,3L,"PRODUCTO")).thenReturn(Optional.of(tipo));
        var servicio=new PromocionCalculoService(promociones,tipos);var resultado=servicio.calcular(1L,List.of(new PromocionCalculoService.Linea(0,12L,"PIZZAS",1,new BigDecimal("10.50")),new PromocionCalculoService.Linea(1,13L,"PIZZAS",1,new BigDecimal("11.50"))),"CATALOGO");
        assertEquals(new BigDecimal("8.00"),resultado.descuentoTotal());assertEquals(new BigDecimal("14.00"),new BigDecimal("22.00").subtract(resultado.descuentoTotal()));
    }

    @Test void elPrecioFijoAbsorbeLosComponentesAnadidos(){
        Promocion p=new Promocion();p.setPrmId(1L);p.setPrmNom("Jueves de Pizzas");p.setPrmTip("PRECIO_FIJO");p.setPrmCan(2);p.setPrmVal(new BigDecimal("14"));p.setPrmAmb("TIPOS");p.setPrmRef("3");p.setPrmCanales("TODOS");p.setPrmRep(true);p.setPrmAcu(false);p.setPrmLun(true);p.setPrmMar(true);p.setPrmMie(true);p.setPrmJue(true);p.setPrmVie(true);p.setPrmSab(true);p.setPrmDom(true);
        TipoArticulo tipo=new TipoArticulo();tipo.setNombre("PIZZAS");when(promociones.findByEmpIdAndPrmActTrueOrderByPrmId(1L)).thenReturn(List.of(p));when(tipos.findByEmpIdAndIdAndClase(1L,3L,"PRODUCTO")).thenReturn(Optional.of(tipo));
        var servicio=new PromocionCalculoService(promociones,tipos);var resultado=servicio.calcular(1L,List.of(new PromocionCalculoService.Linea(0,12L,"PIZZAS",1,new BigDecimal("12.15")),new PromocionCalculoService.Linea(1,13L,"PIZZAS",1,new BigDecimal("13.15"))),"CATALOGO");
        assertEquals(new BigDecimal("11.30"),resultado.descuentoTotal());assertEquals(new BigDecimal("14.00"),new BigDecimal("25.30").subtract(resultado.descuentoTotal()));
    }
}
