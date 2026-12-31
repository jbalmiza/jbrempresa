package com.jbrempresa.backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import jakarta.validation.Validator;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.core.security.ProteccionEntidadEntradaAdvice;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.security.JwtUser;
import com.jbrempresa.backend.security.PermisoModuloService;
import com.jbrempresa.backend.service.ProductoService;
import com.jbrempresa.backend.exception.GlobalExceptionHandler;

class ProductoEntradaTest {
    @Test void actualizarConservaStockYUsaEmpresaSeleccionada() throws Exception {
        var servicio=mock(ProductoService.class);
        var contexto=mock(ContextoOperacion.class);
        var validator=mock(Validator.class);
        when(contexto.empresaId()).thenReturn(3L);
        when(validator.validate(any(Producto.class))).thenReturn(Set.of());
        when(servicio.actualizar(eq(3L),eq("operador"),any())).thenAnswer(i->i.getArgument(2));
        var mvc=MockMvcBuilders.standaloneSetup(new ProductoController(servicio,null,contexto,mock(PermisoModuloService.class)))
                .setControllerAdvice(new ProteccionEntidadEntradaAdvice(validator),new GlobalExceptionHandler()).build();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new JwtUser("operador","",1L,1L,1L),null,java.util.List.of()));
        try {
            String cuerpo="""
                    {"empId":99,"proNom":"Entrecot de ternera","proTipPro":"Carne","proCat":"Platos",
                     "proMar":"Propia","proPreCom":8,"proPreVen":15,"proPreIva":10,
                     "proConSto":true,"proStoAct":50,"proAct":true}
                    """;
            mvc.perform(put("/productos/21").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.proStoAct").value(50))
                    .andExpect(jsonPath("$.empId").value(3));
            verify(servicio).actualizar(eq(3L),eq("operador"),argThat(p->p.getProStoAct()==50&&p.getProAct()==null));
            mvc.perform(put("/productos/21").contentType(MediaType.APPLICATION_JSON)
                    .content(cuerpo.replace("\"proStoAct\":50","\"proStoAct\":null")))
                    .andExpect(status().isBadRequest());
            verifyNoMoreInteractions(servicio);
        } finally { SecurityContextHolder.clearContext(); }
    }
}
