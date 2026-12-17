package com.jbrempresa.backend.controller;
import static org.mockito.Mockito.*;import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.Test;import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.context.ContextoOperacion;import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.service.ImagenService;
class AdjuntoEmpresaPermisosTest {
 final ContextoOperacion contexto=mock(ContextoOperacion.class);
 final AdjuntoController controller=new AdjuntoController(mock(AdjuntoRepository.class),mock(ParametroRepository.class),mock(ProductoRepository.class),mock(PromocionRepository.class),mock(ServicioRepository.class),mock(EmpresaRepository.class),mock(TipoArticuloRepository.class),mock(ImagenService.class),contexto,mock(DocumentoVentaRepository.class));
 @Test void jefePropioPasaPermisoYValidaArchivo(){when(contexto.jefe()).thenReturn(true);when(contexto.empresaId()).thenReturn(3L);assertThatThrownBy(()->controller.guardar("EMPRESAS","EMPRESA",3L,"RUTA","Documento","ORIGINAL",null)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("400");}
 @Test void jefeNoPuedeAdjuntarAOtraEmpresa(){when(contexto.jefe()).thenReturn(true);when(contexto.empresaId()).thenReturn(3L);assertThatThrownBy(()->controller.guardar("EMPRESAS","EMPRESA",4L,"RUTA","Documento","ORIGINAL",null)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");}
 @Test void empleadoNoPuedeAdjuntarAEmpresa(){when(contexto.empresaId()).thenReturn(3L);assertThatThrownBy(()->controller.guardar("EMPRESAS","EMPRESA",3L,"RUTA","Documento","ORIGINAL",null)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");}
}
