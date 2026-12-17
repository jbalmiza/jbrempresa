package com.jbrempresa.backend.core.config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Optional;
import com.jbrempresa.backend.entity.Empresa;
import com.jbrempresa.backend.repository.EmpresaRepository;
class ContactoComunicacionEmpresaServiceTest {
    private final EmpresaRepository repo = mock(EmpresaRepository.class);
    private final ContactoComunicacionEmpresaService servicio = new ContactoComunicacionEmpresaService(repo);
    private Empresa empresa(long id, String telefono) { Empresa e = new Empresa(); e.setEmpId(id); e.setEmpTel(telefono); return e; }
    @Test void obtieneContactoDelMaestro() {
        Empresa e = empresa(3, "0034 600 111 222"); e.setEmpEma(" pedidos@example.test ");
        when(repo.findById(3L)).thenReturn(Optional.of(e));
        assertEquals("+34600111222", servicio.telefono(3L)); assertEquals("pedidos@example.test", servicio.correo(3L));
    }
    @Test void identificaReceptorNormalizadoYRechazaAmbiguedad() {
        when(repo.findAll()).thenReturn(List.of(empresa(3,"+34 600 111 222")));
        assertEquals(3L, servicio.empresaPorTelefono("34600111222"));
        when(repo.findAll()).thenReturn(List.of(empresa(3,"+34600111222"),empresa(4,"0034600111222")));
        assertThrows(IllegalArgumentException.class, () -> servicio.empresaPorTelefono("34600111222"));
    }
    @Test void rechazaContactoAusente() {
        when(repo.findById(3L)).thenReturn(Optional.of(empresa(3,null)));
        assertThrows(IllegalStateException.class, () -> servicio.telefono(3L));
        assertThrows(IllegalStateException.class, () -> servicio.correo(3L));
        assertThrows(IllegalArgumentException.class, () -> servicio.empresaPorTelefono(""));
    }
}
