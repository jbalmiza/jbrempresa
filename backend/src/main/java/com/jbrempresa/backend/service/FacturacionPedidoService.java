package com.jbrempresa.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.entity.DocumentoVentaDetalle;
import com.jbrempresa.backend.repository.DocumentoVentaDetalleRepository;
import com.jbrempresa.backend.repository.DocumentoVentaRepository;

@Service
public class FacturacionPedidoService {
    private final DocumentoVentaRepository documentos;
    private final DocumentoVentaDetalleRepository detalles;
    private final NumeradorDocumentoVentaService numerador;
    private final ConfiguracionDocumentosVentaService configuracion;
    public FacturacionPedidoService(DocumentoVentaRepository documentos, DocumentoVentaDetalleRepository detalles,
            NumeradorDocumentoVentaService numerador, ConfiguracionDocumentosVentaService configuracion) {
        this.documentos=documentos; this.detalles=detalles; this.numerador=numerador; this.configuracion=configuracion;
    }
    /**
     * Genera los documentos automáticos de un pedido. Con albaranes habilitados la cadena es PED → ALB → FAC
     * (cada documento es el sucesor del anterior); sin albaranes, PED → FAC. No duplica documentos ya generados.
     */
    public DocumentoVenta generar(DocumentoVenta pedido, List<DocumentoVentaDetalle> lineas, String usuario) {
        if (!"PED".equals(pedido.getDovTip())) return null;
        Long raiz = pedido.getDovIdRai() == null ? pedido.getDovId() : pedido.getDovIdRai();
        List<DocumentoVenta> cadena = documentos.findByEmpIdAndDovIdRai(pedido.getEmpId(), raiz);
        if (cadena.stream().anyMatch(d -> "FAC".equals(d.getDovTip()))) return null;
        DocumentoVenta origen = pedido;
        if (configuracion.obtener(pedido.getEmpId()).mostrarAlbaranes())
            origen = cadena.stream().filter(d -> "ALB".equals(d.getDovTip()) && pedido.getDovId().equals(d.getDovIdOri())).findFirst()
                    .orElseGet(() -> crear("ALB", pedido, lineas, usuario));
        return crear("FAC", origen, lineas, usuario);
    }

    /** El albarán sucesor del pedido refleja su entrega: ENTREGADO cuando el pedido termina (o se entrega si va a domicilio). */
    public void sincronizarAlbaran(DocumentoVenta pedido, String usuario) {
        if (!"PED".equals(pedido.getDovTip())) return;
        String estado = entregado(pedido) ? "ENTREGADO" : "BORRADOR";
        Long raiz = pedido.getDovIdRai() == null ? pedido.getDovId() : pedido.getDovIdRai();
        documentos.findByEmpIdAndDovIdRai(pedido.getEmpId(), raiz).stream()
                .filter(d -> "ALB".equals(d.getDovTip()) && pedido.getDovId().equals(d.getDovIdOri()) && !estado.equals(d.getDovEst()))
                .forEach(albaran -> { albaran.setDovEst(estado); albaran.setDovUsuMov(usuario); albaran.setDovFecMov(LocalDateTime.now()); documentos.save(albaran); });
    }

    private static boolean entregado(DocumentoVenta pedido) {
        return "ENTREGADO".equals(pedido.getDovEst()) || "FINALIZADO".equals(pedido.getDovEst()) && !"DOMICILIO".equalsIgnoreCase(pedido.getDovMod());
    }

    private DocumentoVenta crear(String tipo, DocumentoVenta origen, List<DocumentoVentaDetalle> lineas, String usuario) {
        DocumentoVenta documento=new DocumentoVenta(); documento.setEmpId(origen.getEmpId()); documento.setDovTip(tipo);
        if ("FAC".equals(tipo)) documento.setDovTipFac(configuracion.tipoFactura(origen.getEmpId()));
        documento.setDovNum(numerador.siguiente(origen.getEmpId(),tipo)); documento.setPerId(origen.getPerId());
        documento.setDovFec(LocalDate.now()); documento.setDovEst("ALB".equals(tipo) ? (entregado(origen) ? "ENTREGADO" : "BORRADOR") : "SIMPLIFICADA".equals(documento.getDovTipFac()) ? "EMITIDO" : "BORRADOR");
        documento.setDovIdOri(origen.getDovId()); documento.setDovIdRai(origen.getDovIdRai()); documento.setDovOri(origen.getDovOri());
        documento.setDovMod(origen.getDovMod()); documento.setDovUbi(origen.getDovUbi()); documento.setDovDirEnv(origen.getDovDirEnv());
        documento.setDovFilMal(origen.getDovFilMal()); documento.setDovColMal(origen.getDovColMal());
        documento.setDovImpSub(origen.getDovImpSub()); documento.setDovImpDes(origen.getDovImpDes());
        documento.setDovImpIva(origen.getDovImpIva()); documento.setDovImpTot(origen.getDovImpTot()); documento.setDovObs(origen.getDovObs());
        documento.setDovPag(Boolean.TRUE.equals(origen.getDovPag())); documento.setDovUsuMov(usuario);
        documento.setDovFecMov(LocalDateTime.now()); documento.setDovAct(true); documento=documentos.save(documento);
        for(DocumentoVentaDetalle linea:lineas){DocumentoVentaDetalle copia=new DocumentoVentaDetalle();copia.setEmpId(documento.getEmpId());copia.setDovId(documento.getDovId());copia.setDvdTipLin(linea.getDvdTipLin());copia.setProId(linea.getProId());copia.setSerId(linea.getSerId());copia.setDvdNom(linea.getDvdNom());copia.setDvdObs(linea.getDvdObs());copia.setDvdCan(linea.getDvdCan());copia.setDvdPre(linea.getDvdPre());copia.setDvdDes(linea.getDvdDes());copia.setDvdIva(linea.getDvdIva());copia.setDvdImp(linea.getDvdImp());copia.setDvdDurUni(linea.getDvdDurUni());copia.setDvdDurTot(linea.getDvdDurTot());copia.setDvdTam(linea.getDvdTam());copia.setDvdCmpSel(linea.getDvdCmpSel());copia.setDvdUsuMov(usuario);copia.setDvdFecMov(LocalDateTime.now());copia.setDvdAct(true);detalles.save(copia);}
        return documento;
    }
}
