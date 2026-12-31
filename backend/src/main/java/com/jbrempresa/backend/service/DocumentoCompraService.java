package com.jbrempresa.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.security.AccesoPerfilService;
import com.jbrempresa.backend.entity.*;
import com.jbrempresa.backend.repository.*;
import com.jbrempresa.backend.dto.compras.DocumentoCompraDtos.*;
import com.jbrempresa.backend.shared.ImportesLinea;

@Service @Transactional
public class DocumentoCompraService {
 private final CompraRepository compras; private final CompraDetalleRepository lineas;
 private final CompraMovimientoRepository movimientos; private final ContextoOperacion contexto;
 private final AccesoPerfilService permisos; private final PersonaRepository personas;
 private final ProductoRepository productos; private final ServicioRepository servicios;
 private final DocumentoVentaRepository ventas; private final DocumentoVentaDetalleRepository ventaLineas;
 @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager em;
 private final ObjectMapper json; private final InventarioService inventario; private final ComponenteRepository componentes;
 public DocumentoCompraService(CompraRepository compras,CompraDetalleRepository lineas,CompraMovimientoRepository movimientos,ContextoOperacion contexto,AccesoPerfilService permisos,PersonaRepository personas,ProductoRepository productos,ServicioRepository servicios,DocumentoVentaRepository ventas,DocumentoVentaDetalleRepository ventaLineas,ObjectMapper json,InventarioService inventario,ComponenteRepository componentes){this.componentes=componentes;
  this.compras=compras;this.lineas=lineas;this.movimientos=movimientos;this.contexto=contexto;this.permisos=permisos;this.personas=personas;this.productos=productos;this.servicios=servicios;this.ventas=ventas;this.ventaLineas=ventaLineas;this.json=json;this.inventario=inventario;
 }
 private void autorizar(){if(!permisos.permite(contexto.usuarioActual(),"COMPRAS"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Acceso a Compras no permitido.");}
 private String tipo(String t){if(!Set.of("PRE","PED","ALB","FAC").contains(t))throw error("Tipo de documento no válido.");return t;}
 private IllegalArgumentException error(String m){return new IllegalArgumentException(m);}
 private Compra obtener(Long id){autorizar();return cargar(compras.bloquear(contexto.empresaId(),id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Documento de compra no encontrado.")));}
 private Compra cargar(Compra c){c.setDetalles(new ArrayList<>(lineas.findByEmpIdAndComIdOrderByComDetId(c.getEmpId(),c.getComId())));c.getAlbaranes().size();return c;}
 public List<Compra> consultar(String t,boolean bajas){autorizar();tipo(t);Long emp=contexto.empresaConsulta(null);return (emp==null?compras.findAllByOrderByEmpIdAscComIdAsc():compras.findByEmpId(emp)).stream().filter(c->t.equals(c.getTipo())&&(bajas||Boolean.TRUE.equals(c.getComAct()))).map(this::cargar).toList();}
 public List<CompraMovimiento> historico(Long id){Compra c=obtener(id);return movimientos.findByEmpIdAndCompraIdOrderByIdDesc(c.getEmpId(),id);}
 private List<Compra> relacionadas(Compra c){return compras.findByEmpId(c.getEmpId());}
 private boolean tieneDependientes(Compra c){return relacionadas(c).stream().anyMatch(d->Objects.equals(d.getOrigenId(),c.getComId())||d.getAlbaranes().contains(c.getComId()));}
 private void modificable(Compra c){activo(c);if(c.getPedidoVentaId()!=null)throw error("Los cambios del pedido vinculado se aceptan desde Gestión.");if(c.getOrigenId()!=null||!c.getAlbaranes().isEmpty()||tieneDependientes(c))throw error("El documento tiene movimientos asociados; no se puede modificar independientemente.");}
 public Compra guardar(String t,Long id,Entrada e){autorizar();tipo(t);Compra c=id==null?new Compra():obtener(id);if(id!=null){if(!t.equals(c.getTipo()))throw error("Tipo incorrecto.");modificable(c);if(!Objects.equals(c.getVersion(),e.version()))throw error("El documento ha cambiado. Consulte de nuevo antes de modificar.");}
  c.setEmpId(contexto.empresaId());c.setTipo(t);c.setPerIdVen(e.perId());c.setFecha(e.fecha());c.setNumeroProveedor(e.numeroProveedor());c.setObservaciones(e.observaciones());
  var persona=personas.findByEmpIdAndPerIdAndPerActTrue(c.getEmpId(),e.perId()).filter(v->!"B".equals(v.getPerTipMov())).orElseThrow(()->error("Proveedor no válido para la empresa."));c.setProveedorNombre(persona.getPerNomCom());
  if("FAC".equals(t)&&(e.numeroProveedor()==null||e.numeroProveedor().isBlank()))throw error("El número de factura del proveedor es obligatorio.");
  validarNumeroFactura(c);
  List<CompraDetalle> nuevas=new ArrayList<>();for(Linea l:e.detalles()){
   if(java.util.stream.Stream.of(l.proId(),l.serId(),l.cmpId()).filter(Objects::nonNull).count()!=1)throw error("Seleccione un producto, un servicio o un componente por línea.");CompraDetalle d=new CompraDetalle();
   if(l.proId()!=null){var p=productos.findByEmpIdAndProIdAndProActTrue(c.getEmpId(),l.proId()).filter(v->!"B".equals(v.getProTipMov())).orElseThrow(()->error("Producto no válido."));d.setProId(p.getProId());d.setNombre(p.getProNom());}
   else if(l.cmpId()!=null){var p=componentes.findByEmpIdAndCmpIdAndCmpActTrue(c.getEmpId(),l.cmpId()).filter(v->!"B".equals(v.getCmpTipMov())).orElseThrow(()->error("Componente no válido."));d.setCmpId(p.getCmpId());d.setNombre(p.getCmpNom());}
   else{var p=servicios.findByEmpIdAndSerIdAndSerActTrue(c.getEmpId(),l.serId()).filter(v->!"B".equals(v.getSerTipMov())).orElseThrow(()->error("Servicio no válido."));d.setSerId(p.getSerId());d.setNombre(p.getSerNom());}
   d.setObservaciones(l.observaciones());d.setComDetCan(l.cantidad());d.setComDetPre(l.precio());d.setComDetDes(l.descuento());d.setComDetIva(l.iva());nuevas.add(d);
  }
  if(id!=null)lineas.deleteByEmpIdAndComId(c.getEmpId(),id);c.setDetalles(nuevas);return persistir(c,id==null?"ALTA":"MODIFICACION","Registro del documento");
 }
 private boolean mismoProveedor(Compra a,Compra b){return Objects.equals(a.getProveedorEmpresaId(),b.getProveedorEmpresaId())&&Objects.equals(a.getPerIdVen(),b.getPerIdVen());}
 private void validarNumeroFactura(Compra c){if(!"FAC".equals(c.getTipo()))return;em.find(Empresa.class,c.getEmpId(),jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);if(c.getNumeroProveedor()==null||c.getNumeroProveedor().isBlank())throw error("Número de factura del proveedor obligatorio.");c.setNumeroProveedor(c.getNumeroProveedor().trim());if(relacionadas(c).stream().anyMatch(d->"FAC".equals(d.getTipo())&&!Objects.equals(d.getComId(),c.getComId())&&mismoProveedor(c,d)&&c.getNumeroProveedor().equalsIgnoreCase(d.getNumeroProveedor())))throw error("Ya existe esa factura del proveedor.");}
 private Compra persistir(Compra c,String movimiento,String causa){
  c.setComUsuMov(contexto.nombreUsuario());c.setComFecMov(contexto.fechaActual());if(c.getComAct()==null)c.setComAct(true);if(c.getFecha()==null)c.setFecha(LocalDate.now());
  BigDecimal sub=BigDecimal.ZERO,des=BigDecimal.ZERO,iva=BigDecimal.ZERO,total=BigDecimal.ZERO;
  for(CompraDetalle d:c.getDetalles()){var imp=ImportesLinea.calcular(d.getComDetCan(),d.getComDetPre(),d.getComDetDes(),d.getComDetIva());d.setComDetImp(imp.total());sub=sub.add(imp.base());des=des.add(imp.descuento());iva=iva.add(imp.iva());total=total.add(imp.total());}
  c.setComImpSub(sub);c.setComImpDes(des);c.setComImpIva(iva);c.setComImpTot(total);if(c.getComImpPag()==null)c.setComImpPag(BigDecimal.ZERO);c.setComImpPen(total.subtract(c.getComImpPag()));
  compras.saveAndFlush(c);if(c.getNumero()==null)c.setNumero(c.getTipo()+"-"+c.getComId());if(c.getRaizId()==null)c.setRaizId(c.getComId());
  for(CompraDetalle d:c.getDetalles()){d.setEmpId(c.getEmpId());d.setComId(c.getComId());d.setComDetUsuMov(c.getComUsuMov());d.setComDetFecMov(c.getComFecMov());d.setComDetAct(true);lineas.save(d);}compras.saveAndFlush(c);
  CompraMovimiento m=new CompraMovimiento();m.empId=c.getEmpId();m.compraId=c.getComId();m.tipo=movimiento;m.causa=causa;m.usuario=c.getComUsuMov();m.fecha=c.getComFecMov();m.documento=json.writeValueAsString(c);movimientos.save(m);return c;
 }
 private Compra derivado(Compra origen,String t){Compra c=new Compra();c.setEmpId(origen.getEmpId());c.setTipo(t);c.setPerIdVen(origen.getPerIdVen());c.setProveedorEmpresaId(origen.getProveedorEmpresaId());c.setProveedorNombre(origen.getProveedorNombre());c.setOrigenId(origen.getComId());c.setRaizId(origen.getRaizId()==null?origen.getComId():origen.getRaizId());c.setEstado("BORRADOR");c.setFecha(LocalDate.now());c.setComAct(true);return c;}
 private CompraDetalle copiar(CompraDetalle d){CompraDetalle n=new CompraDetalle();BeanUtils.copyProperties(d,n);n.setComDetId(null);n.setComId(null);n.setOrigenLineaId(d.getComDetId());return n;}
 public Compra convertir(Long id){Compra c=obtener(id);activo(c);if(!"PRE".equals(c.getTipo())||tieneDependientes(c))throw error("Solo se convierte un presupuesto sin pedido asociado.");Compra n=derivado(c,"PED");n.setDetalles(c.getDetalles().stream().map(this::copiar).toList());persistir(n,"ALTA","Conversión de presupuesto");c.setEstado("CONVERTIDO");persistir(c,"CONVERSION","Convertido a "+n.getNumero());return n;}
 private void activo(Compra c){if(!Boolean.TRUE.equals(c.getComAct()))throw error("El documento está de baja.");}
 public Map<Long,Integer> recibidas(Long id){Compra c=obtener(id);return cantidadesRecibidas(c);}
 private Map<Long,Integer> cantidadesRecibidas(Compra c){Map<Long,Integer> r=new HashMap<>();for(Compra a:relacionadas(c))if("ALB".equals(a.getTipo())&&Objects.equals(a.getOrigenId(),c.getComId()))for(CompraDetalle d:cargar(a).getDetalles())if(d.getOrigenLineaId()!=null)r.merge(d.getOrigenLineaId(),d.getComDetCan(),Integer::sum);return r;}
 // Entrada de stock en el producto o componente propio elegido para la línea recibida; sin destino no se mueve stock.
 private InventarioService.Consumo entradaRecepcion(Compra c,CompraDetalle d,RecepcionLinea l){
  // Una línea de componente entra siempre en el stock de ese componente.
  if(d.getCmpId()!=null){inventario.validarDestino(c.getEmpId(),InventarioService.COMPONENTE,d.getCmpId());return new InventarioService.Consumo(InventarioService.COMPONENTE,d.getCmpId(),BigDecimal.valueOf(l.cantidad()));}
  if(l.productoDestinoId()!=null&&l.componenteDestinoId()!=null)throw error("Elija un único destino de stock por línea.");
  if(l.productoDestinoId()==null&&l.componenteDestinoId()==null)return null;
  if(d.getProId()==null)throw error("Un servicio no genera entrada de stock.");
  String clase=l.productoDestinoId()!=null?InventarioService.PRODUCTO:InventarioService.COMPONENTE;Long destino=l.productoDestinoId()!=null?l.productoDestinoId():l.componenteDestinoId();
  inventario.validarDestino(c.getEmpId(),clase,destino);
  return new InventarioService.Consumo(clase,destino,BigDecimal.valueOf(l.cantidad()));
 }
 public Compra recibir(Long id,Recepcion e){Compra c=obtener(id);activo(c);if(!"PED".equals(c.getTipo()))throw error("Solo se reciben pedidos.");Map<Long,Integer> recibidas=cantidadesRecibidas(c);Set<Long> ids=new HashSet<>();Compra a=derivado(c,"ALB");a.setFecha(e.fecha());a.setNumeroProveedor(e.numeroProveedor());a.setEstado("RECIBIDO");List<CompraDetalle> nuevas=new ArrayList<>();List<InventarioService.Consumo> entradas=new ArrayList<>();
  for(RecepcionLinea l:e.lineas()){if(!ids.add(l.lineaId()))throw error("Línea repetida.");CompraDetalle d=c.getDetalles().stream().filter(v->v.getComDetId().equals(l.lineaId())).findFirst().orElseThrow(()->error("Línea ajena al pedido."));int pendiente=d.getComDetCan()-recibidas.getOrDefault(d.getComDetId(),0);if(l.cantidad()>pendiente)throw error("La cantidad supera lo pendiente de recibir.");CompraDetalle n=copiar(d);n.setComDetCan(l.cantidad());n.setProductoDestinoId(l.productoDestinoId());n.setComponenteDestinoId(d.getCmpId()!=null?d.getCmpId():l.componenteDestinoId());InventarioService.Consumo entrada=entradaRecepcion(c,d,l);if(entrada!=null)entradas.add(entrada);nuevas.add(n);recibidas.merge(d.getComDetId(),l.cantidad(),Integer::sum);}
  a.setDetalles(nuevas);persistir(a,"RECEPCION","Entrega parcial o completa del pedido "+c.getNumero());inventario.registrarRecepcion(c.getEmpId(),a.getComId(),a.getNumero(),entradas,contexto.nombreUsuario());c.setEstado(c.getDetalles().stream().allMatch(d->recibidas.getOrDefault(d.getComDetId(),0).equals(d.getComDetCan()))?"RECIBIDO":"PARCIAL");persistir(c,"RECEPCION","Recepción registrada: "+a.getNumero());return a;
 }
 public Compra facturar(Factura e){autorizar();List<Long> ids=e.albaranes().stream().distinct().sorted().toList();if(ids.size()!=e.albaranes().size())throw error("Albarán repetido.");List<Compra> albs=ids.stream().map(this::obtener).toList();Compra primero=albs.get(0);for(Compra a:albs){activo(a);if(!"ALB".equals(a.getTipo())||!mismoProveedor(primero,a))throw error("Seleccione albaranes del mismo proveedor.");if(relacionadas(a).stream().anyMatch(f->f.getAlbaranes().contains(a.getComId())))throw error("Un albarán ya está facturado.");}
  Compra f=derivado(primero,"FAC");f.setNumeroProveedor(e.numeroProveedor());f.setFecha(e.fecha());f.setEstado("RECIBIDA");f.setAlbaranes(new LinkedHashSet<>(ids));f.setDetalles(albs.stream().flatMap(a->a.getDetalles().stream()).map(this::copiar).toList());validarNumeroFactura(f);persistir(f,"ALTA","Factura recibida; albaranes "+ids);for(Compra a:albs){a.setEstado("FACTURADO");persistir(a,"FACTURACION","Incluido en "+f.getNumero());}return f;
 }
 public Compra cambiarActivo(Long id,boolean activo){Compra c=obtener(id);if(Objects.equals(c.getComAct(),activo))return c;if(!activo&&(c.getOrigenId()!=null||tieneDependientes(c)))throw error("No se puede dar de baja un documento con movimientos asociados.");c.setComAct(activo);return persistir(c,activo?"REACTIVACION":"BAJA",activo?"Reactivación":"Baja del documento");}
 public void eliminar(Long id,boolean cadena){Compra c=obtener(id);if(c.getPedidoVentaId()!=null)throw error("El pedido vinculado al proveedor no se puede eliminar independientemente.");List<Compra> todos=relacionadas(c);Set<Long> ids=new HashSet<>();ids.add(id);if(cadena){Long raiz=c.getRaizId()==null?id:c.getRaizId();todos.stream().filter(d->Objects.equals(d.getRaizId(),raiz)||Objects.equals(d.getComId(),raiz)).forEach(d->ids.add(d.getComId()));}
  for(Compra d:todos){if(ids.contains(d.getComId())){if(d.getPedidoVentaId()!=null)throw error("La cadena contiene un pedido vinculado.");}else if(ids.contains(d.getOrigenId())||d.getAlbaranes().stream().anyMatch(ids::contains))throw error("Existe un documento relacionado fuera de la selección.");}
  for(Long borrado:ids){Compra d=obtener(borrado);if("ALB".equals(d.getTipo()))inventario.revertirRecepcion(d.getEmpId(),d.getComId(),d.getNumero(),contexto.nombreUsuario());movimientos.deleteByEmpIdAndCompraId(d.getEmpId(),borrado);lineas.deleteByEmpIdAndComId(d.getEmpId(),borrado);compras.delete(d);}
  compras.flush();for(Compra d:todos){if(ids.contains(d.getComId()))continue;if("PED".equals(d.getTipo())&&todos.stream().anyMatch(a->ids.contains(a.getComId())&&Objects.equals(a.getOrigenId(),d.getComId()))){cargar(d);Map<Long,Integer> r=cantidadesRecibidas(d);d.setEstado(r.isEmpty()?"PENDIENTE":d.getDetalles().stream().allMatch(l->r.getOrDefault(l.getComDetId(),0).equals(l.getComDetCan()))?"RECIBIDO":"PARCIAL");persistir(d,"REVERSION","Recepción eliminada desde Registro");}if("ALB".equals(d.getTipo())&&todos.stream().anyMatch(f->ids.contains(f.getComId())&&f.getAlbaranes().contains(d.getComId()))){cargar(d);d.setEstado("RECIBIDO");persistir(d,"REVERSION","Factura eliminada desde Registro");}}
 }
 private List<CompraDetalle> propuesta(Compra c){if(c.getPedidoVentaId()==null)throw error("El pedido no está vinculado a un proveedor.");DocumentoVenta v=em.find(DocumentoVenta.class,c.getPedidoVentaId(),jakarta.persistence.LockModeType.PESSIMISTIC_READ);if(v==null||!Objects.equals(v.getEmpId(),c.getProveedorEmpresaId()))throw error("El pedido del proveedor ya no existe.");if(!Boolean.TRUE.equals(v.getDovAct()))throw error("El pedido del proveedor está de baja; revise la incidencia con el proveedor.");return ventaLineas.findByEmpIdAndDovIdOrderByDvdId(v.getEmpId(),v.getDovId()).stream().map(d->{CompraDetalle n=new CompraDetalle();n.setProId(d.getProId());n.setSerId(d.getSerId());n.setNombre(d.getDvdNom());n.setObservaciones(d.getDvdObs());n.setComDetCan(d.getDvdCan());n.setComDetPre(d.getDvdPre());n.setComDetDes(d.getDvdDes());n.setComDetIva(d.getDvdIva());n.setComDetImp(d.getDvdImp());return n;}).toList();}
 private String firma(List<CompraDetalle> lista){return json.writeValueAsString(lista.stream().map(d->Arrays.asList(d.getProId(),d.getSerId(),d.getNombre(),d.getObservaciones(),d.getComDetCan(),d.getComDetPre().stripTrailingZeros().toPlainString(),d.getComDetDes().stripTrailingZeros().toPlainString(),d.getComDetIva().stripTrailingZeros().toPlainString())).toList());}
 public Map<String,Object> cambios(Long id){Compra c=obtener(id);List<CompraDetalle> nuevas=propuesta(c);String revision=firma(nuevas);return Map.of("pendientes",!revision.equals(firma(c.getDetalles())),"revision",revision,"actuales",c.getDetalles(),"propuestos",nuevas);}
 public Compra aceptar(Long id,String revision){Compra c=obtener(id);activo(c);List<CompraDetalle> nuevas=propuesta(c);if(!firma(nuevas).equals(revision))throw error("La propuesta ha cambiado; revísela de nuevo.");Map<Long,Integer> recibidas=cantidadesRecibidas(c);
  List<CompraDetalle> anteriores=new ArrayList<>(c.getDetalles());
  for(CompraDetalle n:nuevas){CompraDetalle previa=anteriores.stream().filter(d->Objects.equals(d.getProId(),n.getProId())&&Objects.equals(d.getSerId(),n.getSerId())&&Objects.equals(d.getNombre(),n.getNombre())&&Objects.equals(d.getObservaciones(),n.getObservaciones())).findFirst().orElse(null);if(previa!=null){if(n.getComDetCan()<recibidas.getOrDefault(previa.getComDetId(),0))throw error("La cantidad propuesta es inferior a la ya recibida.");n.setComDetId(previa.getComDetId());anteriores.remove(previa);}}
  for(CompraDetalle d:anteriores){if(recibidas.getOrDefault(d.getComDetId(),0)>0)throw error("No se puede retirar una línea que ya tiene recepciones.");lineas.delete(d);}c.setDetalles(nuevas);
  if(!recibidas.isEmpty())c.setEstado(nuevas.stream().allMatch(d->recibidas.getOrDefault(d.getComDetId(),0).equals(d.getComDetCan()))?"RECIBIDO":"PARCIAL");return persistir(c,"ACEPTACION","Cambios de cantidades y precios del proveedor aceptados por la compradora");}
}
