package com.jbrempresa.backend.core.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.jbrempresa.backend.entity.Parametro;
import com.jbrempresa.backend.repository.ParametroRepository;
import com.jbrempresa.backend.service.PreciosTamanoProducto;

/** Factores de consumo de componentes por tamaño vendido (parámetros FACTOR_TAMANO_* del módulo PRODUCTOS). */
@Service
public class ConfiguracionInventarioProductosService {
    public static final String MODULO = "PRODUCTOS";
    public static final String PREFIJO_FACTOR = "FACTOR_TAMANO_";
    private static final Map<String, String> PREDETERMINADOS = Map.of(
            "PORCION", "0.125", "MEDIA", "0.5", "ENTERA", "1", "PEQUENA", "0.75",
            "MEDIANA", "1", "GRANDE", "1.5", "XL", "2");
    private final ParametroRepository parametros;

    public ConfiguracionInventarioProductosService(ParametroRepository parametros) { this.parametros = parametros; }

    public void garantizar(Long empresaId) {
        if (empresaId == null) return;
        for (String tamano : PreciosTamanoProducto.codigos()) {
            String codigo = PREFIJO_FACTOR + tamano;
            if (parametros.existsByEmpIdAndParModIgnoreCaseAndParCodIgnoreCase(empresaId, MODULO, codigo)) continue;
            Parametro p = new Parametro();
            p.setEmpId(empresaId); p.setParMod(MODULO); p.setParCod(codigo);
            p.setParDes("Factor de consumo de componentes para el tamaño " + tamano + " respecto de la receta del producto");
            p.setParVal(PREDETERMINADOS.getOrDefault(tamano, "1")); p.setParAct(true);
            p.setParUsuMov("SISTEMA"); p.setParFecMov(LocalDateTime.now());
            parametros.save(p);
        }
    }

    /** Factor aplicable a un tamaño. Sin tamaño, sin parámetro activo o con un valor no válido se aplica 1. */
    public BigDecimal factor(Long empresaId, String tamano) {
        if (tamano == null || tamano.isBlank()) return BigDecimal.ONE;
        return parametros.findByEmpIdAndParModIgnoreCaseAndParCodIgnoreCase(empresaId, MODULO, PREFIJO_FACTOR + tamano)
                .filter(p -> Boolean.TRUE.equals(p.getParAct()))
                .map(p -> valorValido(p.getParVal()))
                .orElse(BigDecimal.ONE);
    }

    public static boolean esFactor(String modulo, String codigo) {
        return modulo != null && codigo != null && MODULO.equalsIgnoreCase(modulo.trim())
                && codigo.trim().toUpperCase().startsWith(PREFIJO_FACTOR);
    }

    public static BigDecimal valorValido(String valor) {
        try {
            BigDecimal factor = new BigDecimal(valor.trim().replace(',', '.'));
            return factor.signum() > 0 && factor.compareTo(BigDecimal.valueOf(100)) <= 0 ? factor : BigDecimal.ONE;
        } catch (RuntimeException ex) {
            return BigDecimal.ONE;
        }
    }
}
