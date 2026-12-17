package com.jbrempresa.backend.controller;
import static org.assertj.core.api.Assertions.*;import static org.mockito.Mockito.*;
import java.util.*;import org.junit.jupiter.api.*;import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.security.*;import com.jbrempresa.backend.entity.*;import com.jbrempresa.backend.repository.*;import com.jbrempresa.backend.service.ImagenService;import com.jbrempresa.backend.core.config.ConfiguracionBeneficioProductosService;
class EmpresaConsultaJefeTest {
 final EmpresaRepository empresas=mock(EmpresaRepository.class);final EmpresaMovimientoRepository movimientos=mock(EmpresaMovimientoRepository.class);final AccesoPerfilService acceso=mock(AccesoPerfilService.class);
 final EmpresaController controller=new EmpresaController(empresas,mock(ImagenService.class),acceso,movimientos,mock(DomicilioRepository.class),mock(ConfiguracionBeneficioProductosService.class),mock(com.jbrempresa.backend.core.config.ConfiguracionInventarioProductosService.class));
 final JwtUser usuario=new JwtUser("jefe","",1L,3L,2L);
 @BeforeEach void preparar(){SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(usuario,null,List.of()));Perfil perfil=new Perfil();perfil.setPerNom("Jefe");when(acceso.perfil(usuario)).thenReturn(perfil);Empresa e=new Empresa();e.setEmpId(3L);e.setEmpAct("true");when(empresas.findById(3L)).thenReturn(Optional.of(e));when(empresas.findByEmpId(3L)).thenReturn(Optional.of(e));when(empresas.save(any())).thenAnswer(i->i.getArgument(0));}
 @AfterEach void limpiar(){SecurityContextHolder.clearContext();}
 @Test void jefeConsultaSoloSuEmpresa(){assertThat(controller.obtenerEmpresas(false)).extracting(Empresa::getEmpId).containsExactly(3L);verify(empresas,never()).findAll();}
 @Test void jefeConsultaSuHistorico(){controller.historico(3L);verify(movimientos).findByEmpresaIdOrderByFechaDesc(3L);}
 @Test void jefeNoConsultaHistoricoAjeno(){assertThatThrownBy(()->controller.historico(4L)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");verifyNoInteractions(movimientos);}
 @Test void jefeNoCreaNiEliminaEmpresas(){assertThatThrownBy(()->controller.eliminar(3L)).isInstanceOf(ResponseStatusException.class);assertThatThrownBy(()->controller.guardar(new Empresa())).isInstanceOf(ResponseStatusException.class);verifyNoInteractions(empresas);}
 @Test void jefeModificaSusDatos(){Empresa entrada=new Empresa();entrada.setEmpNom("Mi empresa");assertThat(controller.actualizar(3L,entrada).getEmpNom()).isEqualTo("Mi empresa");verify(empresas).save(any());}
 @Test void jefeGestionaBajaYReactivacionPropias(){assertThat(controller.baja(3L,new EmpresaController.CausaEmpresa("Cierre temporal")).getEmpAct()).isEqualTo("false");assertThat(controller.reactivar(3L,new EmpresaController.CausaEmpresa("Reapertura")).getEmpAct()).isEqualTo("true");verify(movimientos,times(2)).save(any());}
 @Test void jefeNoOperaOtraEmpresa(){assertThatThrownBy(()->controller.actualizar(4L,new Empresa())).isInstanceOf(ResponseStatusException.class);assertThatThrownBy(()->controller.baja(4L,new EmpresaController.CausaEmpresa("Prueba"))).isInstanceOf(ResponseStatusException.class);assertThatThrownBy(()->controller.reactivar(4L,new EmpresaController.CausaEmpresa("Prueba"))).isInstanceOf(ResponseStatusException.class);verifyNoInteractions(empresas,movimientos);}
 @Test void empleadoNoAccedeALaConsulta(){Perfil p=new Perfil();p.setPerNom("Empleado");when(acceso.perfil(usuario)).thenReturn(p);assertThatThrownBy(()->controller.obtenerEmpresas(false)).isInstanceOf(ResponseStatusException.class);}
 @Test void administradorConservaConsultaGlobal(){when(acceso.administradorGlobal(usuario)).thenReturn(true);controller.obtenerEmpresas(true);verify(empresas).findAll();}
}
