package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.dto.ventas.CatalogoDtos.TamanoPrecio;

class PreciosTamanoProductoTest {
    private Producto producto() {
        Producto p = new Producto();
        p.setProNom("Pizza");p.setProPreFin(new BigDecimal("20"));
        return p;
    }

    @Test void ofreceSoloOpcionesConPrecioYResuelveElMinimo() {
        Producto p=producto();p.setProPrePequena(new BigDecimal("8"));p.setProPreGrande(new BigDecimal("15"));
        assertThat(PreciosTamanoProducto.opciones(p)).extracting(TamanoPrecio::codigo).containsExactly("PEQUENA","GRANDE");
        assertThat(PreciosTamanoProducto.precioCatalogo(p)).isEqualByComparingTo("8");
        assertThat(PreciosTamanoProducto.precioSeleccionado(p,"GRANDE")).isEqualByComparingTo("15");
        assertThat(PreciosTamanoProducto.nombreSeleccionado(p,"GRANDE")).isEqualTo("Pizza · Grande");
    }

    @Test void ofreceEnteraYXLConSuPrecioYNombreEnElPedido() {
        Producto p=producto();p.setProPreMedia(new BigDecimal("6"));p.setProPreEntera(new BigDecimal("10"));
        p.setProPreXl(new BigDecimal("20"));
        assertThat(PreciosTamanoProducto.opciones(p)).extracting(TamanoPrecio::codigo)
                .containsExactly("MEDIA","ENTERA","XL");
        assertThat(PreciosTamanoProducto.precioSeleccionado(p,"ENTERA")).isEqualByComparingTo("10");
        assertThat(PreciosTamanoProducto.nombreSeleccionado(p,"XL")).isEqualTo("Pizza · XL");
    }

    @Test void noPermiteOmitirNiInventarUnTamanoNiUsarUnaOpcionSinPrecio() {
        Producto p=producto();p.setProPreMedia(new BigDecimal("6"));
        for(String codigo:new String[]{null,"MEDIANA","FAMILIAR",""}) {
            assertThatThrownBy(()->PreciosTamanoProducto.precioSeleccionado(p,codigo)).isInstanceOf(ResponseStatusException.class);
        }
    }

    @Test void elProductoSinTamanosConservaSuPrecioGeneral() {
        Producto p=producto();
        assertThat(PreciosTamanoProducto.opciones(p)).isEmpty();
        assertThat(PreciosTamanoProducto.precioSeleccionado(p,null)).isEqualByComparingTo("20");
        assertThatThrownBy(()->PreciosTamanoProducto.precioSeleccionado(p,"GRANDE")).isInstanceOf(ResponseStatusException.class);
    }

    @Test void validaImportesAntesDeGuardar() {
        Producto p=producto();
        for(String valor:new String[]{"0","-1","2.001","1000000000000"}) {
            p.setProPrePorcion(new BigDecimal(valor));
            assertThatThrownBy(()->PreciosTamanoProducto.validar(p)).isInstanceOf(ResponseStatusException.class);
        }
        p.setProPrePorcion(new BigDecimal("2.50"));
        assertThatCode(()->PreciosTamanoProducto.validar(p)).doesNotThrowAnyException();
        p.setProPrePorcion(null);
        assertThatCode(()->PreciosTamanoProducto.validar(p)).doesNotThrowAnyException();
    }
}
