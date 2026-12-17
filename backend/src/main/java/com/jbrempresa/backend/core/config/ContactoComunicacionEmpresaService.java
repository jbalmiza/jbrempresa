package com.jbrempresa.backend.core.config;

import org.springframework.stereotype.Service;
import com.jbrempresa.backend.repository.EmpresaRepository;

@Service
public class ContactoComunicacionEmpresaService {
    private final EmpresaRepository empresas;
    public ContactoComunicacionEmpresaService(EmpresaRepository empresas) { this.empresas = empresas; }
    public String telefono(Long id) {
        String valor = empresas.findById(id).map(e -> e.getEmpTel()).orElse("");
        String numero = normalizarTelefono(valor);
        if (numero.isBlank()) throw new IllegalStateException("Falta el teléfono en la configuración de Empresa.");
        return "+" + numero;
    }
    public String correo(Long id) {
        String valor = empresas.findById(id).map(e -> e.getEmpEma()).orElse("").trim();
        if (valor.isBlank()) throw new IllegalStateException("Falta el correo electrónico en la configuración de Empresa.");
        return valor;
    }
    public Long empresaPorTelefono(String telefono) {
        String numero = normalizarTelefono(telefono);
        if (numero.isBlank()) throw new IllegalArgumentException("Número receptor vacío.");
        var coincidencias = empresas.findAll().stream()
            .filter(e -> numero.equals(normalizarTelefono(e.getEmpTel())))
            .map(e -> e.getEmpId()).toList();
        if (coincidencias.size() != 1) throw new IllegalArgumentException("El teléfono receptor debe identificar una única empresa.");
        return coincidencias.get(0);
    }
    private String normalizarTelefono(String valor) {
        String numero = valor == null ? "" : valor.replaceAll("[^0-9]", "");
        return numero.startsWith("00") ? numero.substring(2) : numero;
    }
}
