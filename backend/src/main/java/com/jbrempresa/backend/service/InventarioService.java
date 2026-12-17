package com.jbrempresa.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.jbrempresa.backend.core.config.ConfiguracionInventarioProductosService;
import com.jbrempresa.backend.dto.productos.InventarioDtos;
import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

/**
 * Único punto que modifica el stock de productos y componentes. Cada cambio queda registrado como
 * MovimientoInventario sin crear versiones históricas del maestro.
 */
@Service
public class InventarioService {
    public static final String PRODUCTO = "PRODUCTO", COMPONENTE = "COMPONENTE";
    public static final String ENTRADA = "ENTRADA", SALIDA = "SALIDA", RECUENTO = "RECUENTO";
    public static final String DOC_PEDIDO_VENTA = "PED_VENTA", DOC_ALBARAN_COMPRA = "ALB_COMPRA";
    public static final Set<String> CAUSAS_ENTRADA = Set.of("COMPRA_SIN_DOCUMENTO", "DEVOLUCION_CLIENTE", "REGULARIZACION", "OTRA_ENTRADA");
    public static final Set<String> CAUSAS_SALIDA = Set.of("MERMA", "ROTURA", "CADUCIDAD", "CONSUMO_INTERNO", "REGULARIZACION", "OTRA_SALIDA");

    /** Cantidad consumida de un artículo: positiva para salidas y negativa para entradas. */
    public record Consumo(String clase, Long articulo, BigDecimal cantidad) {}

    private final ProductoRepository productos;
    private final ComponenteRepository componentes;
    private final ProductoComponenteRepository recetas;
    private final MovimientoInventarioRepository movimientos;
    private final ConfiguracionInventarioProductosService factores;
    @PersistenceContext private EntityManager em;

    public InventarioService(ProductoRepository productos, ComponenteRepository componentes, ProductoComponenteRepository recetas,
            MovimientoInventarioRepository movimientos, ConfiguracionInventarioProductosService factores) {
        this.productos = productos; this.componentes = componentes; this.recetas = recetas;
        this.movimientos = movimientos; this.factores = factores;
    }

    // ---- Consultas ----

    public List<InventarioDtos.Articulo> articulos(Long empresa, String clase) {
        if (PRODUCTO.equals(clase(clase))) {
            List<Producto> lista = empresa == null ? productos.findByProActTrueOrderByEmpIdAscProIdAsc() : productos.findByEmpIdAndProActTrueOrderByProId(empresa);
            return lista.stream().filter(p -> Boolean.TRUE.equals(p.getProConSto())).map(p -> articulo(new Articulo(p))).toList();
        }
        List<Componente> lista = empresa == null ? componentes.findByCmpActTrueOrderByEmpIdAscCmpIdAsc() : componentes.findByEmpIdAndCmpActTrueOrderByCmpId(empresa);
        return lista.stream().filter(c -> Boolean.TRUE.equals(c.getCmpConSto())).map(c -> articulo(new Articulo(c))).toList();
    }

    public List<MovimientoInventario> movimientos(Long empresa) {
        return empresa == null ? movimientos.findAllByOrderByEmpIdAscMviFecMovDescMviIdDesc() : movimientos.findByEmpIdOrderByMviFecMovDescMviIdDesc(empresa);
    }

    public List<MovimientoInventario> movimientos(Long empresa, String clase, Long id) {
        buscar(empresa, clase(clase), id);
        return movimientos.findByEmpIdAndMviClaAndMviArtIdOrderByMviFecMovDescMviIdDesc(empresa, clase(clase), id);
    }

    // ---- Operaciones de Gestión de Inventario ----

    @Transactional
    public MovimientoInventario operar(Long empresa, String clase, Long id, String tipo, InventarioDtos.Operacion operacion, String usuario) {
        bloquear(empresa);
        Articulo a = operable(empresa, clase(clase), id);
        BigDecimal cantidad = operacion.cantidad();
        if (cantidad == null || cantidad.signum() <= 0) throw error(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero.");
        validarCantidad(a, cantidad);
        String causa = operacion.causa().trim().toUpperCase();
        if (!(ENTRADA.equals(tipo) ? CAUSAS_ENTRADA : CAUSAS_SALIDA).contains(causa)) throw error(HttpStatus.BAD_REQUEST, "La causa no es válida para la operación.");
        BigDecimal variacion = ENTRADA.equals(tipo) ? cantidad : cantidad.negate();
        if (a.stock().add(variacion).signum() < 0) throw error(HttpStatus.CONFLICT, "No hay stock suficiente de " + a.nombre() + ".");
        return mover(empresa, a, variacion, causa, null, null, null, operacion.observaciones(), usuario);
    }

    @Transactional
    public MovimientoInventario recontar(Long empresa, String clase, Long id, InventarioDtos.Recuento recuento, String usuario) {
        bloquear(empresa);
        Articulo a = operable(empresa, clase(clase), id);
        BigDecimal contado = recuento.stockContado();
        if (contado == null || contado.signum() < 0) throw error(HttpStatus.BAD_REQUEST, "El stock contado no puede ser negativo.");
        validarCantidad(a, contado);
        return mover(empresa, a, contado.subtract(a.stock()), RECUENTO, null, null, null, recuento.observaciones(), usuario);
    }

    // ---- Movimientos de procesos ----

    /** Registra como movimiento el stock informado en el alta del maestro, sin volver a modificarlo. */
    @Transactional
    public void registrarStockInicial(Long empresa, String clase, Long id, String usuario) {
        Articulo a = buscar(empresa, clase, id);
        if (!a.controla() || a.stock().signum() == 0) return;
        MovimientoInventario m = movimiento(empresa, a, a.stock(), "STOCK_INICIAL", null, null, null, null, usuario);
        m.setMviStoAnt(BigDecimal.ZERO);
        movimientos.save(m);
    }

    /** Ajusta el consumo de un pedido de venta al de sus líneas actuales; un pedido inactivo devuelve todo lo consumido. */
    @Transactional
    public void sincronizarPedido(DocumentoVenta pedido, List<DocumentoVentaDetalle> lineas, String usuario) {
        if (!"PED".equals(pedido.getDovTip())) return;
        List<Consumo> requeridos = Boolean.TRUE.equals(pedido.getDovAct()) ? consumoLineas(pedido.getEmpId(), lineas) : List.of();
        sincronizar(pedido.getEmpId(), DOC_PEDIDO_VENTA, pedido.getDovId(), pedido.getDovNum(), requeridos, "VENTA", "ANULACION_VENTA", usuario);
    }

    @Transactional
    public void revertirPedido(DocumentoVenta pedido, String usuario) {
        if (!"PED".equals(pedido.getDovTip())) return;
        sincronizar(pedido.getEmpId(), DOC_PEDIDO_VENTA, pedido.getDovId(), pedido.getDovNum(), List.of(), "VENTA", "ANULACION_VENTA", usuario);
    }

    /** Entradas de una recepción de compra. Las cantidades se expresan en positivo. */
    @Transactional
    public void registrarRecepcion(Long empresa, Long albaranId, String albaranNumero, List<Consumo> entradas, String usuario) {
        List<Consumo> negativos = entradas.stream().map(e -> new Consumo(e.clase(), e.articulo(), e.cantidad().negate())).toList();
        sincronizar(empresa, DOC_ALBARAN_COMPRA, albaranId, albaranNumero, negativos, "REVERSION_COMPRA", "RECEPCION_COMPRA", usuario);
    }

    @Transactional
    public void revertirRecepcion(Long empresa, Long albaranId, String albaranNumero, String usuario) {
        sincronizar(empresa, DOC_ALBARAN_COMPRA, albaranId, albaranNumero, List.of(), "REVERSION_COMPRA", "RECEPCION_COMPRA", usuario);
    }

    /** Comprueba que el destino de una recepción es un artículo propio activo. Sin control de stock la entrada no genera movimiento. */
    public void validarDestino(Long empresa, String clase, Long id) {
        Articulo a = buscar(empresa, clase, id);
        if (a.baja()) throw error(HttpStatus.CONFLICT, a.nombre() + " está dado de baja.");
    }

    @Transactional
    public void eliminarMovimientos(Long empresa, String clase, Long id) { movimientos.deleteByEmpIdAndMviClaAndMviArtId(empresa, clase, id); }

    /** Consumo de productos y componentes de las líneas de producto de un pedido. */
    public List<Consumo> consumoLineas(Long empresa, List<DocumentoVentaDetalle> lineas) {
        Map<String, Consumo> total = new LinkedHashMap<>();
        for (DocumentoVentaDetalle l : lineas == null ? List.<DocumentoVentaDetalle>of() : lineas) {
            if (!"P".equals(l.getDvdTipLin()) || l.getProId() == null || l.getDvdCan() == null || l.getDvdCan() <= 0) continue;
            BigDecimal unidades = BigDecimal.valueOf(l.getDvdCan());
            acumular(total, PRODUCTO, l.getProId(), unidades);
            Producto p = productos.findByEmpIdAndProIdAndProActTrue(empresa, l.getProId()).orElse(null);
            if (p == null) continue;
            Map<Long, BigDecimal> receta = new LinkedHashMap<>();
            recetas.findByEmpIdAndProIdAndProIdHisOrderByPrcId(empresa, p.getProId(), p.getProIdHis()).forEach(r -> receta.put(r.getCmpId(), r.getPrcCan()));
            Collection<Long> seleccion = l.getDvdCmpSel() == null ? receta.keySet() : seleccion(l.getDvdCmpSel());
            BigDecimal factor = factores.factor(empresa, l.getDvdTam()).multiply(unidades);
            for (Long cmpId : seleccion) {
                BigDecimal porUnidad = receta.containsKey(cmpId) ? receta.get(cmpId)
                        : componentes.findByEmpIdAndCmpIdAndCmpActTrue(empresa, cmpId).map(Componente::getCmpCanExt).orElse(null);
                if (porUnidad != null && porUnidad.signum() > 0) acumular(total, COMPONENTE, cmpId, porUnidad.multiply(factor));
            }
        }
        return List.copyOf(total.values());
    }

    public static String seleccionTexto(Collection<Long> componentes) {
        return componentes == null ? null : componentes.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
    }

    // ---- Núcleo ----

    private void sincronizar(Long empresa, String documentoTipo, Long documentoId, String documentoNumero, List<Consumo> requeridos,
            String causaSalida, String causaEntrada, String usuario) {
        bloquear(empresa);
        Map<String, BigDecimal> pendiente = new TreeMap<>();
        requeridos.forEach(c -> pendiente.merge(clave(c.clase(), c.articulo()), c.cantidad(), BigDecimal::add));
        for (MovimientoInventario m : movimientos.findByEmpIdAndMviDocTipAndMviDocId(empresa, documentoTipo, documentoId))
            pendiente.merge(clave(m.getMviCla(), m.getMviArtId()), m.getMviCan(), BigDecimal::add);
        for (Map.Entry<String, BigDecimal> e : pendiente.entrySet()) {
            BigDecimal salida = e.getValue();
            if (salida.signum() == 0) continue;
            String[] partes = e.getKey().split(":");
            Articulo a = existente(empresa, partes[0], Long.valueOf(partes[1]));
            if (a == null || !a.controla()) continue;
            if (salida.signum() > 0 && a.stock().compareTo(salida) < 0)
                throw error(HttpStatus.CONFLICT, DOC_ALBARAN_COMPRA.equals(documentoTipo)
                        ? "No hay stock suficiente de " + a.nombre() + " para revertir esta recepción."
                        : "No hay stock suficiente de " + a.nombre() + ".");
            mover(empresa, a, salida.negate(), salida.signum() > 0 ? causaSalida : causaEntrada, documentoTipo, documentoId, documentoNumero, null, usuario);
        }
    }

    private MovimientoInventario mover(Long empresa, Articulo a, BigDecimal variacion, String causa, String documentoTipo, Long documentoId,
            String documentoNumero, String observaciones, String usuario) {
        MovimientoInventario m = movimiento(empresa, a, variacion, causa, documentoTipo, documentoId, documentoNumero, observaciones, usuario);
        a.stock(m.getMviStoPos());
        return movimientos.save(m);
    }

    private MovimientoInventario movimiento(Long empresa, Articulo a, BigDecimal variacion, String causa, String documentoTipo, Long documentoId,
            String documentoNumero, String observaciones, String usuario) {
        MovimientoInventario m = new MovimientoInventario();
        m.setEmpId(empresa); m.setMviCla(a.clase); m.setMviArtId(a.id()); m.setMviArtNom(a.nombre());
        m.setMviTip(variacion.signum() > 0 ? ENTRADA : variacion.signum() < 0 ? SALIDA : RECUENTO);
        m.setMviCau(causa); m.setMviCan(variacion);
        m.setMviStoAnt(a.stock()); m.setMviStoPos(a.stock().add(variacion));
        m.setMviDocTip(documentoTipo); m.setMviDocId(documentoId); m.setMviDocNum(documentoNumero);
        m.setMviObs(observaciones == null || observaciones.isBlank() ? null : observaciones.trim());
        m.setMviUsuMov(usuario); m.setMviFecMov(LocalDateTime.now());
        return m;
    }

    private InventarioDtos.Articulo articulo(Articulo a) {
        BigDecimal minimo = a.minimo();
        String estado = a.stock().signum() <= 0 ? "AGOTADO" : minimo != null && a.stock().compareTo(minimo) <= 0 ? "BAJO" : "CORRECTO";
        if (a.producto != null) {
            Producto p = a.producto;
            return new InventarioDtos.Articulo(p.getEmpId(), PRODUCTO, p.getProId(), p.getProIdHis(), p.getProNom(), p.getProTipPro(), p.getProCat(),
                    p.getProUniMed(), p.getProUbi(), a.stock(), minimo, estado, p.getProTipMov(), p.getProCauMov(), p.getProUsuMov(), p.getProFecMov(), p.getProAct());
        }
        Componente c = a.componente;
        return new InventarioDtos.Articulo(c.getEmpId(), COMPONENTE, c.getCmpId(), c.getCmpIdHis(), c.getCmpNom(), c.getCmpTip(), null,
                c.getCmpUniMed(), null, a.stock(), minimo, estado, c.getCmpTipMov(), c.getCmpCauMov(), c.getCmpUsuMov(), c.getCmpFecMov(), c.getCmpAct());
    }

    private Articulo operable(Long empresa, String clase, Long id) {
        Articulo a = buscar(empresa, clase, id);
        if (a.baja()) throw error(HttpStatus.CONFLICT, a.nombre() + " está dado de baja.");
        if (!a.controla()) throw error(HttpStatus.CONFLICT, a.nombre() + " no tiene activado el control de stock.");
        return a;
    }

    private Articulo buscar(Long empresa, String clase, Long id) {
        Articulo a = existente(empresa, clase, id);
        if (a == null) throw error(HttpStatus.NOT_FOUND, (PRODUCTO.equals(clase) ? "Producto" : "Componente") + " no encontrado.");
        return a;
    }

    private Articulo existente(Long empresa, String clase, Long id) {
        if (empresa == null || id == null) return null;
        if (PRODUCTO.equals(clase)) return productos.findByEmpIdAndProIdAndProActTrue(empresa, id).map(Articulo::new).orElse(null);
        if (COMPONENTE.equals(clase)) return componentes.findByEmpIdAndCmpIdAndCmpActTrue(empresa, id).map(Articulo::new).orElse(null);
        return null;
    }

    private void validarCantidad(Articulo a, BigDecimal cantidad) {
        if (a.producto != null && cantidad.stripTrailingZeros().scale() > 0) throw error(HttpStatus.BAD_REQUEST, "El stock de los productos se expresa en unidades enteras.");
        if (cantidad.stripTrailingZeros().scale() > 4) throw error(HttpStatus.BAD_REQUEST, "La cantidad admite como máximo cuatro decimales.");
    }

    private void bloquear(Long empresa) { em.find(Empresa.class, empresa, LockModeType.PESSIMISTIC_WRITE); }

    private static void acumular(Map<String, Consumo> total, String clase, Long id, BigDecimal cantidad) {
        total.merge(clave(clase, id), new Consumo(clase, id, cantidad.setScale(4, RoundingMode.HALF_UP)),
                (a, b) -> new Consumo(clase, id, a.cantidad().add(b.cantidad())));
    }

    private static List<Long> seleccion(String texto) {
        if (texto.isBlank()) return List.of();
        try { return Arrays.stream(texto.split(",")).map(String::trim).filter(s -> !s.isEmpty()).map(Long::valueOf).distinct().toList(); }
        catch (NumberFormatException ex) { throw error(HttpStatus.BAD_REQUEST, "La selección de componentes de la línea no es válida."); }
    }

    private static String clave(String clase, Long id) { return clase + ":" + id; }

    private static String clase(String valor) {
        String c = valor == null ? "" : valor.trim().toUpperCase();
        if (!PRODUCTO.equals(c) && !COMPONENTE.equals(c)) throw error(HttpStatus.BAD_REQUEST, "Clase de artículo no válida.");
        return c;
    }

    private static ResponseStatusException error(HttpStatus estado, String mensaje) { return new ResponseStatusException(estado, mensaje); }

    /** Vista común del stock de un producto (entero) o de un componente (decimal). */
    private static final class Articulo {
        final String clase; final Producto producto; final Componente componente;
        Articulo(Producto p) { clase = PRODUCTO; producto = p; componente = null; }
        Articulo(Componente c) { clase = COMPONENTE; producto = null; componente = c; }
        Long id() { return producto != null ? producto.getProId() : componente.getCmpId(); }
        String nombre() { return producto != null ? producto.getProNom() : componente.getCmpNom(); }
        boolean controla() { return Boolean.TRUE.equals(producto != null ? producto.getProConSto() : componente.getCmpConSto()); }
        boolean baja() { return "B".equals(producto != null ? producto.getProTipMov() : componente.getCmpTipMov()); }
        BigDecimal stock() {
            if (producto != null) return BigDecimal.valueOf(producto.getProStoAct() == null ? 0 : producto.getProStoAct());
            return componente.getCmpStoAct() == null ? BigDecimal.ZERO : componente.getCmpStoAct();
        }
        BigDecimal minimo() {
            if (producto != null) return producto.getProStoMin() == null ? null : BigDecimal.valueOf(producto.getProStoMin());
            return componente.getCmpStoMin();
        }
        void stock(BigDecimal valor) {
            if (producto != null) producto.setProStoAct(valor.setScale(0, RoundingMode.HALF_UP).intValueExact());
            else componente.setCmpStoAct(valor);
        }
    }
}
