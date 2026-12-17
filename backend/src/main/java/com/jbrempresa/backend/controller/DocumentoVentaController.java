package com.jbrempresa.backend.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.dto.ventas.DocumentoVentaDtos;
import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.entity.DocumentoVentaDetalle;
import com.jbrempresa.backend.entity.DocumentoVentaMovimiento;
import com.jbrempresa.backend.entity.Persona;
import com.jbrempresa.backend.exception.RecursoNoEncontradoException;
import com.jbrempresa.backend.exception.ReglaNegocioException;
import com.jbrempresa.backend.repository.PersonaRepository;
import com.jbrempresa.backend.repository.DocumentoVentaDetalleRepository;
import com.jbrempresa.backend.repository.DocumentoVentaRepository;
import com.jbrempresa.backend.repository.DocumentoVentaMovimientoRepository;
import com.jbrempresa.backend.repository.ProductoRepository;
import com.jbrempresa.backend.repository.ServicioRepository;
import com.jbrempresa.backend.repository.ReservaRepository;
import com.jbrempresa.backend.repository.ReservaRecursoRepository;
import com.jbrempresa.backend.repository.TareaReservaRepository;
import com.jbrempresa.backend.service.NumeradorDocumentoVentaService;
import com.jbrempresa.backend.service.MallaService;
import com.jbrempresa.backend.service.InventarioService;
import com.jbrempresa.backend.service.ConfiguracionDocumentosVentaService;
import com.jbrempresa.backend.service.FacturacionPedidoService;
import com.jbrempresa.backend.service.PromocionCalculoService;
import com.jbrempresa.backend.service.AsignacionPedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/documentos-venta")
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentoVentaController {
    @org.springframework.beans.factory.annotation.Autowired private com.jbrempresa.backend.repository.PagoBizumRepository pagosBizum;
    private void protegerPagoBizum(DocumentoVenta d) {
        Long raiz=d.getDovIdRai()==null?d.getDovId():d.getDovIdRai();
        if(pagosBizum!=null && (pagosBizum.existsByEmpIdAndPedidoId(d.getEmpId(),d.getDovId())||pagosBizum.existsByEmpIdAndPedidoId(d.getEmpId(),raiz)))throw negocio("El documento está vinculado a un pago Bizum y no admite cambios manuales.");
    }


    private final DocumentoVentaRepository documentos;
    private final DocumentoVentaDetalleRepository lineas;
    private final DocumentoVentaMovimientoRepository movimientos;
    private final PersonaRepository personas;
    private final ProductoRepository productos;
    private final ServicioRepository servicios;
    private final NumeradorDocumentoVentaService numerador;
    private final ContextoOperacion contexto;
    private final MallaService mallaService;
    private final InventarioService inventario;
    private final ConfiguracionDocumentosVentaService configuracion;
    private final FacturacionPedidoService facturacionPedidos;
    private final ReservaRepository reservas;
    private final ReservaRecursoRepository reservasRecursos;
    private final TareaReservaRepository tareas;
    private final PromocionCalculoService calculoPromociones;
    private final AsignacionPedidoService asignacionPedidos;

    public DocumentoVentaController(DocumentoVentaRepository documentos,
            DocumentoVentaDetalleRepository lineas, DocumentoVentaMovimientoRepository movimientos, PersonaRepository personas,
            ProductoRepository productos, ServicioRepository servicios,
            NumeradorDocumentoVentaService numerador, ContextoOperacion contexto, MallaService mallaService,
            InventarioService inventario, ConfiguracionDocumentosVentaService configuracion,
            FacturacionPedidoService facturacionPedidos, ReservaRepository reservas,
            ReservaRecursoRepository reservasRecursos, TareaReservaRepository tareas, PromocionCalculoService calculoPromociones,
            AsignacionPedidoService asignacionPedidos) {
        this.documentos = documentos;
        this.lineas = lineas;
        this.movimientos = movimientos;
        this.personas = personas;
        this.productos = productos;
        this.servicios = servicios;
        this.numerador = numerador;
        this.contexto = contexto;
        this.mallaService = mallaService;
        this.inventario = inventario;
        this.configuracion = configuracion;
        this.facturacionPedidos = facturacionPedidos;
        this.reservas = reservas;
        this.reservasRecursos = reservasRecursos;
        this.tareas = tareas;
        this.calculoPromociones = calculoPromociones;
        this.asignacionPedidos = asignacionPedidos;
    }

    @GetMapping("/configuracion")
    public ConfiguracionDocumentosVentaService.Configuracion configuracion() {
        return configuracion.obtener(contexto.empresaConsulta(null));
    }

    @GetMapping("/{tipo}")
    public List<DocumentoVentaDtos.Salida> consultar(@PathVariable String tipo,
            @RequestParam(defaultValue = "false") boolean incluirBajas) {
        String tipoNormalizado = tipo(tipo);
        Long empresaConsulta = contexto.empresaConsulta(null);
        if (contexto.empleado()) {
            if (!"PED".equals(tipoNormalizado)) throw accesoDenegado();
            return documentos.pedidosCreadosPor(empresaConsulta, contexto.nombreUsuario(), incluirBajas)
                    .stream().map(this::cargar).map(DocumentoVentaDtos.Salida::desde).toList();
        }
        validarVisibilidad(empresaConsulta, tipoNormalizado);
        List<DocumentoVenta> resultado = empresaConsulta == null
                ? (incluirBajas
                    ? documentos.findByDovTipOrderByEmpIdAscDovFecDescDovIdDesc(tipoNormalizado)
                    : documentos.findByDovTipAndDovActTrueOrderByEmpIdAscDovFecDescDovIdDesc(tipoNormalizado))
                : (incluirBajas
                    ? documentos.findByEmpIdAndDovTipOrderByDovFecDescDovIdDesc(empresaConsulta, tipoNormalizado)
                    : documentos.findByEmpIdAndDovTipAndDovActTrueOrderByDovFecDescDovIdDesc(empresaConsulta, tipoNormalizado));
        return resultado
                .stream().map(this::cargar).map(DocumentoVentaDtos.Salida::desde).toList();
    }

    @PostMapping("/{tipo}")
    @Transactional
    public DocumentoVentaDtos.Salida guardar(@PathVariable String tipo,
            @Valid @RequestBody DocumentoVentaDtos.Entrada entrada) {
        denegarGestionEmpleado();
        DocumentoVenta documento = entrada.entidad();
        documento.setDovTip(tipo(tipo));
        validarVisibilidad(contexto.empresaId(), documento.getDovTip());
        prepararNuevo(documento);
        if ("PED".equals(documento.getDovTip())) {
            documento.setDovEst("EMITIDO");
            documento.setDovPag(false);
        }
        validar(documento);
        if ("PED".equals(documento.getDovTip()) && documento.getDovPlanIni() != null
                && documento.getDovPlanIni().isBefore(contexto.fechaActual()))
            throw negocio("La franja de preparación debe comenzar en el futuro.");
        normalizarLineasYTotales(documento);
        DocumentoVenta guardado = documentos.save(documento);
        guardado.setDovIdRai(guardado.getDovId());
        guardado = documentos.save(guardado);
        if ("PED".equals(guardado.getDovTip())) mallaService.sincronizarPedido(guardado);
        guardado.setDetalles(guardarLineas(guardado, documento.getDetalles()));
        sincronizarStockPedido(guardado, guardado.getDetalles());
        if ("PED".equals(guardado.getDovTip())) asignacionPedidos.asignar(guardado, guardado.getDetalles());
        if ("PED".equals(guardado.getDovTip())) facturacionPedidos.generar(guardado, guardado.getDetalles(), contexto.nombreUsuario());
        registrarMovimiento(guardado, "ALTA", "Alta del documento");
        return DocumentoVentaDtos.Salida.desde(guardado);
    }

    @PutMapping("/{tipo}/{id}")
    @Transactional
    public DocumentoVentaDtos.Salida actualizar(@PathVariable String tipo, @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean propagarCadena,
            @RequestParam(required = false) String clave,
            @Valid @RequestBody DocumentoVentaDtos.Entrada entrada) {
        DocumentoVenta actual = obtenerParaRegistro(id);
        boolean pagadoAntes = Boolean.TRUE.equals(actual.getDovPag());
        protegerPagoBizum(actual);
        if (!actual.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        validarVisibilidad(contexto.empresaId(), actual.getDovTip());
        if ("CONVERTIDO".equals(actual.getDovEst()))
            throw negocio("No se puede modificar un documento que ya fue convertido.");
        List<DocumentoVenta> asociados = documentosAsociadosModificables(actual);
        if (!asociados.isEmpty() && !propagarCadena)
            throw negocio("No se puede modificar el pedido sin modificar los documentos asociados.");
        if (!asociados.isEmpty()) {
            try {
                configuracion.validarModificacionCadena(contexto.empresaId(), clave);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                throw negocio(ex.getMessage());
            }
        }
        DocumentoVenta documento = entrada.entidad();
        documento.setDovId(id);
        documento.setEmpId(contexto.empresaId());
        documento.setDovTip(actual.getDovTip());
        documento.setDovNum(actual.getDovNum());
        if ("PED".equals(actual.getDovTip())) {
            documento.setDovEst(actual.getDovEst());
            documento.setDovPag(actual.getDovPag());
        }
        documento.setDovTipFac("FAC".equals(actual.getDovTip())
                ? (vacio(documento.getDovTipFac()) ? actual.getDovTipFac() : documento.getDovTipFac()) : null);
        documento.setDovIdOri(actual.getDovIdOri());
        documento.setDovIdRai(actual.getDovIdRai());
        if (documento.getDovOri() == null) documento.setDovOri(actual.getDovOri());
        if (documento.getDovMod() == null) documento.setDovMod(actual.getDovMod());
        if (!"PED".equals(actual.getDovTip())) {
            documento.setDovUbi(actual.getDovUbi());
            documento.setDovFilMal(actual.getDovFilMal());
            documento.setDovColMal(actual.getDovColMal());
        }
        documento.setDovUsuMov(contexto.nombreUsuario());
        documento.setDovFecMov(contexto.fechaActual());
        documento.setDovAct(actual.getDovAct());
        validar(documento);
        normalizarLineasYTotales(documento);
        lineas.deleteByEmpIdAndDovId(contexto.empresaId(), id);
        DocumentoVenta guardado = documentos.save(documento);
        if ("PED".equals(guardado.getDovTip())) mallaService.sincronizarPedido(guardado);
        if (Boolean.TRUE.equals(guardado.getDovPag()) && !pagadoAntes)
            liberarPosicionCadena(guardado);
        guardado.setDetalles(guardarLineas(guardado, documento.getDetalles()));
        sincronizarStockPedido(guardado, guardado.getDetalles());
        registrarMovimiento(guardado, "MODIFICACION", "Modificación del documento");
        asociados.forEach(asociado -> actualizarDocumentoAsociado(asociado, guardado));
        return DocumentoVentaDtos.Salida.desde(guardado);
    }

    private List<DocumentoVenta> documentosAsociadosModificables(DocumentoVenta documento) {
        if (!"PED".equals(documento.getDovTip())) return List.of();
        Long raiz = documento.getDovIdRai() == null ? documento.getDovId() : documento.getDovIdRai();
        boolean incluirAlbaran = configuracion.obtener(contexto.empresaId()).mostrarAlbaranes();
        return documentos.findByEmpIdAndDovIdRai(contexto.empresaId(), raiz).stream()
                .filter(d -> !d.getDovId().equals(documento.getDovId()))
                .filter(d -> "FAC".equals(d.getDovTip()) || incluirAlbaran && "ALB".equals(d.getDovTip()))
                .toList();
    }

    private void actualizarDocumentoAsociado(DocumentoVenta asociado, DocumentoVenta pedido) {
        asociado.setPerId(pedido.getPerId());
        asociado.setDovUbi(pedido.getDovUbi());
        asociado.setDovOri(pedido.getDovOri());
        asociado.setDovMod(pedido.getDovMod());
        asociado.setDovDirEnv(pedido.getDovDirEnv());
        asociado.setDovFilMal(pedido.getDovFilMal());
        asociado.setDovColMal(pedido.getDovColMal());
        asociado.setDovImpSub(pedido.getDovImpSub());
        asociado.setDovImpDes(pedido.getDovImpDes());
        asociado.setDovImpIva(pedido.getDovImpIva());
        asociado.setDovImpTot(pedido.getDovImpTot());
        asociado.setDovObs(pedido.getDovObs());
        asociado.setDovUsuMov(contexto.nombreUsuario());
        asociado.setDovFecMov(contexto.fechaActual());
        DocumentoVenta guardado = documentos.save(asociado);
        lineas.deleteByEmpIdAndDovId(contexto.empresaId(), guardado.getDovId());
        guardado.setDetalles(copiarLineas(guardado, pedido.getDetalles()));
        registrarMovimiento(guardado, "MODIFICACION_CADENA", "Actualización desde " + pedido.getDovNum());
    }

    @PostMapping("/{tipo}/{id}/baja")
    @Transactional
    public DocumentoVentaDtos.Salida baja(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta documento = obtenerParaRegistro(id);
        protegerPagoBizum(documento);
        if (!documento.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        if (!Boolean.TRUE.equals(documento.getDovAct())) throw negocio("El documento ya está de baja.");
        revertirStockPedido(documento);
        eliminarPlanificacionPedido(documento);
        documento.setDovAct(false);
        documento.setDovUsuMov(contexto.nombreUsuario());
        documento.setDovFecMov(contexto.fechaActual());
        DocumentoVenta guardado = cargar(documentos.save(documento));
        registrarMovimiento(guardado, "BAJA", "Baja del documento");
        return DocumentoVentaDtos.Salida.desde(guardado);
    }

    @PostMapping("/{tipo}/{id}/reactivar")
    @Transactional
    public DocumentoVentaDtos.Salida reactivar(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta documento = obtenerParaRegistro(id);
        protegerPagoBizum(documento);
        if (!documento.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        if (Boolean.TRUE.equals(documento.getDovAct())) throw negocio("El documento ya está activo.");
        documento.setDovAct(true);
        documento.setDovUsuMov(contexto.nombreUsuario());
        documento.setDovFecMov(contexto.fechaActual());
        DocumentoVenta guardado = cargar(documentos.save(documento));
        sincronizarStockPedido(guardado, guardado.getDetalles());
        if ("PED".equals(guardado.getDovTip())) mallaService.sincronizarPedido(guardado);
        registrarMovimiento(guardado, "REACTIVACION", "Reactivación del documento");
        return DocumentoVentaDtos.Salida.desde(guardado);
    }

    @GetMapping("/{tipo}/{id}/historico")
    public List<DocumentoVentaMovimiento> historico(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta documento = obtenerParaRegistro(id);
        if (!documento.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        return movimientos.findByEmpIdAndDovIdOrderByDvmFecMovDescDvmIdDesc(contexto.empresaId(), id);
    }

    @DeleteMapping("/{tipo}/{id}")
    @Transactional
    public void eliminarActual(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta documento = obtenerParaRegistro(id);
        protegerPagoBizum(documento);
        if (!documento.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        if (documentos.existsByEmpIdAndDovIdOri(contexto.empresaId(), id))
            throw negocio("El documento tiene un sucesor. Use Eliminar completo.");
        revertirStockPedido(documento);
        lineas.deleteByEmpIdAndDovId(contexto.empresaId(), id);
        movimientos.deleteByEmpIdAndDovId(contexto.empresaId(), id);
        if ("PED".equals(documento.getDovTip())) mallaService.eliminarDesdePedido(contexto.empresaId(), id);
        documentos.delete(documento);
    }

    @DeleteMapping("/{tipo}/{id}/completo")
    @Transactional
    public void eliminarCompleto(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta documento = obtenerParaRegistro(id);
        protegerPagoBizum(documento);
        if (!documento.getDovTip().equals(tipo(tipo))) throw negocio("Documento no válido.");
        Long raiz = documento.getDovIdRai() == null ? documento.getDovId() : documento.getDovIdRai();
        List<DocumentoVenta> cadena = documentos.findByEmpIdAndDovIdRai(contexto.empresaId(), raiz);
        cadena.stream().filter(d -> "PED".equals(d.getDovTip())).forEach(this::revertirStockPedido);
        cadena.stream().filter(d -> "PED".equals(d.getDovTip())).forEach(this::eliminarPlanificacionPedido);
        cadena.stream().filter(d -> "PED".equals(d.getDovTip())).findFirst()
                .ifPresent(d -> mallaService.eliminarDesdePedido(contexto.empresaId(), d.getDovId()));
        cadena.forEach(d -> lineas.deleteByEmpIdAndDovId(contexto.empresaId(), d.getDovId()));
        cadena.forEach(d -> movimientos.deleteByEmpIdAndDovId(contexto.empresaId(), d.getDovId()));
        documentos.deleteAll(cadena);
    }

    private void eliminarPlanificacionPedido(DocumentoVenta pedido) {
        if (!"PED".equals(pedido.getDovTip())) return;
        reservas.findByEmpIdAndDovId(contexto.empresaId(), pedido.getDovId()).forEach(reserva -> {
            tareas.deleteByEmpIdAndResId(contexto.empresaId(), reserva.getResId());
            reservasRecursos.deleteByEmpIdAndResId(contexto.empresaId(), reserva.getResId());
            reservas.delete(reserva);
        });
    }

    @PostMapping("/{tipo}/{id}/convertir")
    @Transactional
    public DocumentoVentaDtos.Salida convertir(@PathVariable String tipo, @PathVariable Long id) {
        DocumentoVenta origen = cargar(obtener(id));
        protegerPagoBizum(origen);
        String actual = tipo(tipo);
        if (!origen.getDovTip().equals(actual)) throw negocio("Documento no válido.");
        String siguiente = "PRE".equals(actual) ? "PED" : "PED".equals(actual) ? "ALB"
                : "ALB".equals(actual) ? "FAC" : null;
        if (siguiente == null) throw negocio("La factura es el último documento de la cadena comercial.");
        validarVisibilidad(contexto.empresaId(), actual);
        validarVisibilidad(contexto.empresaId(), siguiente);
        if (documentos.existsByEmpIdAndDovIdOriAndDovTip(contexto.empresaId(), id, siguiente))
            throw negocio("El documento ya fue convertido.");

        DocumentoVenta destino = new DocumentoVenta();
        destino.setDovTip(siguiente);
        destino.setPerId(origen.getPerId());
        destino.setDovFec(LocalDate.now());
        destino.setDovEst("PED".equals(siguiente) ? "EMITIDO" : "BORRADOR");
        destino.setDovIdOri(origen.getDovId());
        destino.setDovIdRai(origen.getDovIdRai());
        destino.setDovUbi(origen.getDovUbi());
        destino.setDovOri(origen.getDovOri());
        destino.setDovMod(origen.getDovMod());
        destino.setDovDirEnv(origen.getDovDirEnv());
        destino.setDovFilMal(origen.getDovFilMal());
        destino.setDovColMal(origen.getDovColMal());
        destino.setDovImpSub(origen.getDovImpSub());
        destino.setDovImpDes(origen.getDovImpDes());
        destino.setDovImpIva(origen.getDovImpIva());
        destino.setDovImpTot(origen.getDovImpTot());
        destino.setDovObs(origen.getDovObs());
        if ("FAC".equals(siguiente)) destino.setDovTipFac(configuracion.tipoFactura(contexto.empresaId()));
        prepararNuevo(destino);
        DocumentoVenta guardado = documentos.save(destino);
        guardado.setDetalles(copiarLineas(guardado, origen.getDetalles()));
        if ("PED".equals(siguiente)) {
            sincronizarStockPedido(guardado, guardado.getDetalles());
            mallaService.sincronizarPedido(guardado);
            asignacionPedidos.asignar(guardado, guardado.getDetalles());
        }
        origen.setDovEst("CONVERTIDO");
        origen.setDovUsuMov(contexto.nombreUsuario());
        origen.setDovFecMov(contexto.fechaActual());
        documentos.save(origen);
        registrarMovimiento(origen, "CONVERSION", "Conversión a " + siguiente);
        registrarMovimiento(guardado, "ALTA_CONVERSION", "Creado desde " + origen.getDovNum());
        if ("PED".equals(siguiente)) facturacionPedidos.generar(guardado, guardado.getDetalles(), contexto.nombreUsuario());
        return DocumentoVentaDtos.Salida.desde(guardado);
    }

    private void prepararNuevo(DocumentoVenta documento) {
        documento.setDovId(null);
        documento.setEmpId(contexto.empresaId());
        if (documento.getDovFec() == null) documento.setDovFec(LocalDate.now());
        if (vacio(documento.getDovEst())) documento.setDovEst("BORRADOR");
        documento.setDovNum(numerador.siguiente(contexto.empresaId(), documento.getDovTip()));
        documento.setDovUsuMov(contexto.nombreUsuario());
        documento.setDovFecMov(contexto.fechaActual());
        documento.setDovAct(true);
        if (vacio(documento.getDovOri())) documento.setDovOri("INTERNO");
        if ("FAC".equals(documento.getDovTip()) && vacio(documento.getDovTipFac()))
            documento.setDovTipFac(configuracion.tipoFactura(contexto.empresaId()));
    }

    private void validar(DocumentoVenta documento) {
        if ("PED".equals(documento.getDovTip())) {
            if ((documento.getDovPlanIni() == null) != (documento.getDovPlanFin() == null))
                throw negocio("Indique el inicio y el fin de la franja de preparación.");
            if (documento.getDovPlanIni() != null
                    && (!documento.getDovPlanIni().isBefore(documento.getDovPlanFin())
                    || !documento.getDovPlanIni().toLocalDate().equals(documento.getDovPlanFin().toLocalDate())))
                throw negocio("La franja de preparación debe comenzar y terminar el mismo día.");
        }
        if ("PED".equals(documento.getDovTip()) && "DOMICILIO".equals(documento.getDovMod())
                && vacio(documento.getDovDirEnv())) throw negocio("La dirección de envío es obligatoria.");
        if ((documento.getDovFilMal() == null) != (documento.getDovColMal() == null))
            throw negocio("La fila y la columna de la malla deben informarse juntas.");
        Persona persona = personas.findByEmpIdAndPerIdAndPerActTrue(contexto.empresaId(), documento.getPerId())
                .filter(p -> !"B".equals(p.getPerTipMov()))
                .orElseThrow(() -> negocio("Persona cliente no válida."));
        if ("FAC".equals(documento.getDovTip())) {
            if (vacio(documento.getDovTipFac())) documento.setDovTipFac(configuracion.tipoFactura(contexto.empresaId()));
            if ("NORMAL".equals(documento.getDovTipFac()) && !"BORRADOR".equals(documento.getDovEst())
                    && !Boolean.TRUE.equals(persona.getPerDatCom()))
                throw negocio("Complete los datos de la persona antes de emitir una factura normal.");
        } else documento.setDovTipFac(null);
        if (documento.getDetalles() == null || documento.getDetalles().isEmpty())
            throw negocio("El documento debe incluir al menos una línea.");
    }

    private void normalizarLineasYTotales(DocumentoVenta documento) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuento = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        documento.getDetalles().forEach(this::normalizarLinea);
        if ("PED".equals(documento.getDovTip())) aplicarPromociones(documento);
        for (DocumentoVentaDetalle linea : documento.getDetalles()) {
            var calculo = com.jbrempresa.backend.shared.ImportesLinea.calcular(linea.getDvdCan(), linea.getDvdPre(), linea.getDvdDes(), linea.getDvdIva());
            BigDecimal base = calculo.base();
            BigDecimal importeDescuento = calculo.descuento();
            BigDecimal importeIva = calculo.iva();
            BigDecimal importe = calculo.total();
            linea.setDvdImp(importe);
            subtotal = subtotal.add(base);
            descuento = descuento.add(importeDescuento);
            iva = iva.add(importeIva);
            total = total.add(importe);
        }
        documento.setDovImpSub(subtotal.setScale(2, RoundingMode.HALF_UP));
        documento.setDovImpDes(descuento.setScale(2, RoundingMode.HALF_UP));
        documento.setDovImpIva(iva.setScale(2, RoundingMode.HALF_UP));
        documento.setDovImpTot(total.setScale(2, RoundingMode.HALF_UP));
    }

    private void aplicarPromociones(DocumentoVenta documento) {
        List<PromocionCalculoService.Linea> candidatas = new java.util.ArrayList<>();
        for (int i=0;i<documento.getDetalles().size();i++) {var l=documento.getDetalles().get(i);if(!"P".equals(l.getDvdTipLin()))continue;var p=productos.findByEmpIdAndProIdAndProActTrue(contexto.empresaId(),l.getProId()).orElseThrow();BigDecimal neto=l.getDvdPre().multiply(BigDecimal.ONE.subtract(l.getDvdDes().divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP)));BigDecimal finalUnitario=neto.multiply(BigDecimal.ONE.add(l.getDvdIva().divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP)));candidatas.add(new PromocionCalculoService.Linea(i,p.getProId(),p.getProTipPro(),l.getDvdCan(),finalUnitario));}
        var resultado=calculoPromociones.calcular(contexto.empresaId(),candidatas,"INTERNO");
        resultado.descuentos().forEach((indice,importe)->{var l=documento.getDetalles().get(indice);BigDecimal netoOriginal=l.getDvdPre().multiply(BigDecimal.valueOf(l.getDvdCan()));BigDecimal brutoActual=netoOriginal.multiply(BigDecimal.ONE.subtract(l.getDvdDes().divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP))).multiply(BigDecimal.ONE.add(l.getDvdIva().divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP)));BigDecimal brutoNuevo=brutoActual.subtract(importe).max(BigDecimal.ZERO);BigDecimal netoNuevo=brutoNuevo.divide(BigDecimal.ONE.add(l.getDvdIva().divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP)),10,RoundingMode.HALF_UP);l.setDvdDes(netoOriginal.signum()==0?BigDecimal.ZERO:netoOriginal.subtract(netoNuevo).multiply(BigDecimal.valueOf(100)).divide(netoOriginal,4,RoundingMode.HALF_UP));});
        if(!resultado.promociones().isEmpty()){String texto="Promociones: "+resultado.promociones().stream().map(x->x.nombre()+" (-"+x.descuento()+" €)").collect(java.util.stream.Collectors.joining(", "));String actual=documento.getDovObs()==null?"":documento.getDovObs().trim();documento.setDovObs((actual.isBlank()?texto:actual+" | "+texto).substring(0,Math.min(500,(actual.isBlank()?texto:actual+" | "+texto).length())));}
    }

    private void normalizarLinea(DocumentoVentaDetalle linea) {
        if ("P".equals(linea.getDvdTipLin())) {
            var producto = productos.findByEmpIdAndProIdAndProActTrue(contexto.empresaId(), linea.getProId())
                    .filter(p -> !"B".equals(p.getProTipMov()))
                    .orElseThrow(() -> negocio("Producto no válido."));
            linea.setSerId(null);
            linea.setDvdNom(producto.getProNom());
            if (vacio(linea.getDvdTam())) linea.setDvdTam(null);
            else if (!com.jbrempresa.backend.service.PreciosTamanoProducto.codigos().contains(linea.getDvdTam()))
                throw negocio("Tamaño de producto no válido.");
            linea.setDvdDurUni(producto.getProDurMin() == null ? 0 : producto.getProDurMin());
        } else if ("S".equals(linea.getDvdTipLin())) {
            var servicio = servicios.findByEmpIdAndSerIdAndSerActTrue(contexto.empresaId(), linea.getSerId())
                    .filter(s -> !"B".equals(s.getSerTipMov()))
                    .orElseThrow(() -> negocio("Servicio no válido."));
            linea.setProId(null);
            linea.setDvdNom(servicio.getSerNom());
            linea.setDvdTam(null);
            linea.setDvdCmpSel(null);
            linea.setDvdDurUni(servicio.getSerDurMin());
        } else {
            throw negocio("Tipo de línea no válido.");
        }
        linea.setDvdDurTot(linea.getDvdDurUni() * linea.getDvdCan());
    }

    private List<DocumentoVentaDetalle> guardarLineas(DocumentoVenta documento,
            List<DocumentoVentaDetalle> entrada) {
        return entrada.stream().map(linea -> {
            linea.setDvdId(null);
            prepararLinea(linea, documento.getDovId());
            return lineas.save(linea);
        }).toList();
    }

    private List<DocumentoVentaDetalle> copiarLineas(DocumentoVenta documento,
            List<DocumentoVentaDetalle> entrada) {
        return entrada.stream().map(linea -> {
            DocumentoVentaDetalle copia = new DocumentoVentaDetalle();
            prepararLinea(copia, documento.getDovId());
            copia.setDvdTipLin(linea.getDvdTipLin());
            copia.setProId(linea.getProId());
            copia.setSerId(linea.getSerId());
            copia.setDvdNom(linea.getDvdNom());
            copia.setDvdObs(linea.getDvdObs());
            copia.setDvdCan(linea.getDvdCan());
            copia.setDvdPre(linea.getDvdPre());
            copia.setDvdDes(linea.getDvdDes());
            copia.setDvdIva(linea.getDvdIva());
            copia.setDvdImp(linea.getDvdImp());
            copia.setDvdDurUni(linea.getDvdDurUni());
            copia.setDvdDurTot(linea.getDvdDurTot());
            copia.setDvdTam(linea.getDvdTam());
            copia.setDvdCmpSel(linea.getDvdCmpSel());
            return lineas.save(copia);
        }).toList();
    }

    private void prepararLinea(DocumentoVentaDetalle linea, Long documentoId) {
        linea.setEmpId(contexto.empresaId());
        linea.setDovId(documentoId);
        linea.setDvdUsuMov(contexto.nombreUsuario());
        linea.setDvdFecMov(contexto.fechaActual());
        linea.setDvdAct(true);
    }

    private DocumentoVenta obtener(Long id) {
        denegarGestionEmpleado();
        DocumentoVenta documento = documentos.findByEmpIdAndDovId(contexto.empresaId(), id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Documento no encontrado."));
        validarVisibilidad(contexto.empresaId(), documento.getDovTip());
        return documento;
    }

    private DocumentoVenta obtenerParaRegistro(Long id) {
        if (!contexto.empleado()) return obtener(id);
        return documentos.pedidoCreadoPor(contexto.empresaId(), id, contexto.nombreUsuario())
                .orElseThrow(this::accesoDenegado);
    }

    private DocumentoVenta cargar(DocumentoVenta documento) {
        documento.setDetalles(lineas.findByEmpIdAndDovIdOrderByDvdId(documento.getEmpId(), documento.getDovId()));
        return documento;
    }

    private void registrarMovimiento(DocumentoVenta documento, String tipoMovimiento, String causa) {
        DocumentoVentaMovimiento movimiento = new DocumentoVentaMovimiento();
        movimiento.setEmpId(documento.getEmpId()); movimiento.setDovId(documento.getDovId());
        movimiento.setDovTip(documento.getDovTip()); movimiento.setDovNum(documento.getDovNum());
        movimiento.setPerId(documento.getPerId()); movimiento.setDovFec(documento.getDovFec());
        movimiento.setDovEst(documento.getDovEst()); movimiento.setDovTipFac(documento.getDovTipFac()); movimiento.setDovImpTot(documento.getDovImpTot());
        movimiento.setDovUbi(documento.getDovUbi());
        movimiento.setDovOri(documento.getDovOri()); movimiento.setDovMod(documento.getDovMod());
        movimiento.setDovDirEnv(documento.getDovDirEnv());
        movimiento.setDovFilMal(documento.getDovFilMal()); movimiento.setDovColMal(documento.getDovColMal());
        movimiento.setDvmTipMov(tipoMovimiento); movimiento.setDvmCauMov(causa);
        movimiento.setDvmUsuMov(contexto.nombreUsuario()); movimiento.setDvmFecMov(contexto.fechaActual());
        movimientos.save(movimiento);
    }

    private void liberarPosicionCadena(DocumentoVenta documento) {
        Long raiz = documento.getDovIdRai() == null ? documento.getDovId() : documento.getDovIdRai();
        documentos.findByEmpIdAndDovIdRai(contexto.empresaId(), raiz).stream()
                .filter(d -> "PED".equals(d.getDovTip())).findFirst()
                .ifPresent(pedido -> mallaService.eliminarDesdePedido(contexto.empresaId(), pedido.getDovId()));
    }

    // Devuelve al inventario todo lo consumido por el pedido.
    private void revertirStockPedido(DocumentoVenta documento) {
        if (!"PED".equals(documento.getDovTip())) return;
        inventario.revertirPedido(documento, contexto.nombreUsuario());
        if ("CATALOGO".equals(documento.getDovOri())) mallaService.eliminarDesdePedido(contexto.empresaId(), documento.getDovId());
    }

    // Ajusta el consumo de productos y componentes a las líneas vigentes del pedido.
    private void sincronizarStockPedido(DocumentoVenta documento, List<DocumentoVentaDetalle> detalles) {
        if (!"PED".equals(documento.getDovTip())) return;
        inventario.sincronizarPedido(documento, detalles, contexto.nombreUsuario());
    }

    private String tipo(String valor) {
        String normalizado = valor.toUpperCase();
        if (!List.of("PRE", "PED", "ALB", "FAC").contains(normalizado))
            throw negocio("Tipo documental no válido.");
        return normalizado;
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private void validarVisibilidad(Long empresaId, String tipoDocumento) {
        if (!configuracion.documentoVisible(empresaId, tipoDocumento))
            throw negocio("Este tipo de documento no está habilitado para la empresa.");
    }

    private ReglaNegocioException negocio(String mensaje) {
        return new ReglaNegocioException("DOCUMENTO_VENTA", mensaje);
    }

    private void denegarGestionEmpleado() {
        if (contexto.empleado()) throw accesoDenegado();
    }

    private ResponseStatusException accesoDenegado() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN,
                "El empleado solo puede consultar y gestionar los pedidos creados por él mismo.");
    }
}
