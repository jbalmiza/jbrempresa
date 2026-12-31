package com.jbrempresa.backend.security;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.context.ContextoOperacion;

class PermisoModuloServiceTest {
    private final AccesoPerfilService accesos = mock(AccesoPerfilService.class);
    private final ContextoOperacion contexto = mock(ContextoOperacion.class);
    private final PermisoModuloService permisos = new PermisoModuloService(accesos, contexto);
    private final JwtUser usuario = new JwtUser("empleado", "", 1L, 1L, 3L);

    @Test void permiteSiAlgunModuloEstaAutorizado() {
        when(contexto.usuarioActual()).thenReturn(usuario);
        when(accesos.permite(usuario, "VENTAS")).thenReturn(true);
        assertThatNoException().isThrownBy(() -> permisos.exigirAlguno("PRODUCTOS", "VENTAS"));
    }

    @Test void rechazaConProhibidoSiNingunModuloEstaAutorizado() {
        when(contexto.usuarioActual()).thenReturn(usuario);
        assertThatThrownBy(() -> permisos.exigirAlguno("PRODUCTOS"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode().value()).isEqualTo(403));
    }
}
