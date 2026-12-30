package com.jbrempresa.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.jbrempresa.backend.entity.Componente;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.entity.ProductoComponente;
import com.jbrempresa.backend.repository.ComponenteRepository;
import com.jbrempresa.backend.repository.ProductoComponenteRepository;

/** La receta de un producto debe persistir al darlo de alta y al modificarlo, pese a que save() haga merge. */
@DataJpaTest
@Import(ProductoService.class)
class ProductoRecetaPersistenciaTest {
    @Autowired ProductoService servicio;
    @Autowired ComponenteRepository componentes;
    @Autowired ProductoComponenteRepository recetas;
    @MockitoBean MallaService malla;
    @MockitoBean InventarioService inventario;

    @BeforeEach
    void preparar() {
        for (long id = 1; id <= 2; id++) {
            Componente c = new Componente(); c.setEmpId(9L); c.setCmpId(id); c.setCmpIdHis(1L); c.setCmpTip("PIEZA"); c.setCmpNom("Pieza " + id);
            c.setCmpTipMov("A"); c.setCmpAct(true); c.setCmpUsuMov("prueba"); c.setCmpFecMov(LocalDateTime.now());
            componentes.save(c);
        }
    }

    @Test
    void altaYModificacionGuardanLaReceta() {
        Producto alta = servicio.guardar(9L, "prueba", producto(List.of(linea(1L, "2.5"), linea(2L, "1"))));
        assertThat(recetas.findByEmpIdAndProIdAndProIdHisOrderByPrcId(9L, alta.getProId(), 1L)).hasSize(2);

        Producto cambio = producto(List.of(linea(2L, "3")));
        cambio.setProId(alta.getProId());
        Producto modificado = servicio.actualizar(9L, "prueba", cambio);
        assertThat(modificado.getProIdHis()).isEqualTo(2L);
        assertThat(recetas.findByEmpIdAndProIdAndProIdHisOrderByPrcId(9L, alta.getProId(), 2L))
                .singleElement().satisfies(r -> assertThat(r.getPrcCan()).isEqualByComparingTo("3"));
    }

    private Producto producto(List<ProductoComponente> receta) {
        Producto p = new Producto(); p.setProTipPro("VENTANAS"); p.setProNom("Ventana"); p.setProCat("Ventanas"); p.setProMar("Marca");
        p.setProPreCom(BigDecimal.TEN); p.setProPreVen(BigDecimal.TEN); p.setProPreIva(new BigDecimal("21")); p.setProStoAct(0); p.setProConSto(false);
        p.setComponentes(receta);
        return p;
    }

    private ProductoComponente linea(Long componente, String cantidad) {
        ProductoComponente l = new ProductoComponente(); l.setCmpId(componente); l.setPrcCan(new BigDecimal(cantidad));
        return l;
    }
}
