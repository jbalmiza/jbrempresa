package com.jbrempresa.backend.security;

import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.context.ContextoOperacion;

/** Comprobación común en servidor del permiso de módulo del usuario autenticado (LIM-04). */
@Service
public class PermisoModuloService {
    private final AccesoPerfilService accesos;
    private final ContextoOperacion contexto;

    public PermisoModuloService(AccesoPerfilService accesos, ContextoOperacion contexto) {
        this.accesos = accesos; this.contexto = contexto;
    }

    /** Exige que el perfil tenga acceso a alguno de los módulos indicados; si no, responde 403. */
    public void exigirAlguno(String... modulos) {
        JwtUser usuario = contexto.usuarioActual();
        if (Arrays.stream(modulos).noneMatch(m -> accesos.permite(usuario, m)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a esta información.");
    }
}
