package com.jbrempresa.backend.controller;

import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.ByteArrayOutputStream;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.jbrempresa.backend.core.context.ContextoOperacion;
import com.jbrempresa.backend.dto.ventas.CatalogoDtos;
import com.jbrempresa.backend.entity.CatalogoPosicion;
import com.jbrempresa.backend.entity.Producto;
import com.jbrempresa.backend.repository.EmpresaRepository;
import com.jbrempresa.backend.repository.ProductoRepository;
import com.jbrempresa.backend.repository.ServicioRepository;
import com.jbrempresa.backend.repository.PromocionRepository;
import com.jbrempresa.backend.service.CatalogoService;
import com.jbrempresa.backend.service.ImagenService;
import com.jbrempresa.backend.service.ImagenCatalogoService;
import com.jbrempresa.backend.core.config.ConfiguracionRedsysBizumService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/catalogo")
@CrossOrigin(origins="http://localhost:4200")
public class CatalogoController {
    private final com.jbrempresa.backend.service.CatalogoProveedorService proveedores;
    private final CatalogoService catalogo; private final ContextoOperacion contexto;
    private final ImagenService imagenes; private final ImagenCatalogoService imagenesCatalogo; private final ProductoRepository productos; private final ServicioRepository servicios; private final PromocionRepository promociones; private final EmpresaRepository empresas;
    private final ConfiguracionRedsysBizumService configuracionRedsys;
    public CatalogoController(com.jbrempresa.backend.service.CatalogoProveedorService proveedores,CatalogoService catalogo,ContextoOperacion contexto,ImagenService imagenes,ImagenCatalogoService imagenesCatalogo,ProductoRepository productos,ServicioRepository servicios,PromocionRepository promociones,EmpresaRepository empresas,ConfiguracionRedsysBizumService configuracionRedsys){this.proveedores=proveedores;this.catalogo=catalogo;this.contexto=contexto;this.imagenes=imagenes;this.imagenesCatalogo=imagenesCatalogo;this.productos=productos;this.servicios=servicios;this.promociones=promociones;this.empresas=empresas;this.configuracionRedsys=configuracionRedsys;}

    @GetMapping("/gestion/configuracion") public CatalogoDtos.Configuracion configuracion(){return catalogo.configuracion(contexto.empresaId());}
    @PutMapping("/gestion/configuracion") public CatalogoDtos.Configuracion configurar(@Valid @RequestBody CatalogoDtos.ConfiguracionEntrada e){return catalogo.configurar(contexto.empresaId(),contexto.nombreUsuario(),e);}
    @GetMapping("/gestion/pago") public ConfiguracionRedsysBizumService.EstadoConfiguracion configuracionPago(){return configuracionRedsys.estado(contexto.empresaId());}
    @GetMapping("/gestion/posiciones") public List<CatalogoPosicion> posiciones(){return catalogo.posiciones(contexto.empresaId());}
    @PostMapping("/gestion/posiciones") public CatalogoPosicion posicion(@RequestBody CatalogoPosicion p){return catalogo.guardarPosicion(contexto.empresaId(),contexto.nombreUsuario(),p);}
    @PostMapping("/gestion/posiciones/{id}/regenerar") public CatalogoPosicion regenerar(@PathVariable Long id){return catalogo.regenerar(contexto.empresaId(),id,contexto.nombreUsuario());}
    @GetMapping(value="/gestion/posiciones/{id}/qr",produces=MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id,@RequestParam String baseUrl)throws Exception{CatalogoPosicion p=catalogo.posiciones(contexto.empresaId()).stream().filter(x->x.getCapId().equals(id)).findFirst().orElseThrow();return generarQr(baseUrl.replaceAll("/+$","")+"/catalogo/"+p.getCapToken(),p);}

    @GetMapping("/proveedores") public List<com.jbrempresa.backend.dto.administracion.EmpresaRelacionDtos.Opcion> proveedores(){return proveedores.proveedores();}
    @GetMapping("/proveedores/datos") public List<com.jbrempresa.backend.dto.administracion.EmpresaConsulta> datosProveedores(){return proveedores.consultarDatos();}
    @GetMapping("/proveedores/{id}/datos") public com.jbrempresa.backend.dto.administracion.EmpresaConsulta datosProveedor(@PathVariable Long id){return proveedores.datos(id);}
    @GetMapping("/proveedores/{id}") public CatalogoDtos.CatalogoPublico proveedor(@PathVariable Long id){return proveedores.catalogo(id);}
    @PostMapping("/proveedores/{id}/pedidos") public CatalogoDtos.PedidoConfirmacion pedirProveedor(@PathVariable Long id,@Valid @RequestBody CatalogoDtos.PedidoEntrada e){return proveedores.pedir(id,e);}
    @GetMapping("/proveedores/{proveedor}/productos/{id}/imagen") public ResponseEntity<Resource> imagenProductoProveedor(@PathVariable Long proveedor,@PathVariable Long id){Long emp=proveedores.autorizar(proveedor);return imagen(imagenesCatalogo.producto(emp,productos.findByEmpIdAndProIdAndProActTrue(emp,id).filter(p->Boolean.TRUE.equals(p.getProVisCat())&&!"B".equals(p.getProTipMov())).orElseThrow()));}
    @GetMapping("/proveedores/{proveedor}/servicios/{id}/imagen") public ResponseEntity<Resource> imagenServicioProveedor(@PathVariable Long proveedor,@PathVariable Long id){Long emp=proveedores.autorizar(proveedor);return imagen(imagenesCatalogo.servicio(emp,servicios.findByEmpIdAndSerIdAndSerActTrue(emp,id).filter(s->Boolean.TRUE.equals(s.getSerVisCat())&&!"B".equals(s.getSerTipMov())).orElseThrow()));}
    @GetMapping("/proveedores/{proveedor}/empresa/imagen") public ResponseEntity<Resource> imagenEmpresaProveedor(@PathVariable Long proveedor){Long emp=proveedores.autorizar(proveedor);return imagen(imagenes.cargar(emp,"ADMINISTRACION","empresas",empresas.findByEmpId(emp).orElseThrow().getEmpIma()));}
    @GetMapping("/proveedores/{proveedor}/promociones/{id}/imagen") public ResponseEntity<Resource> imagenPromocionProveedor(@PathVariable Long proveedor,@PathVariable Long id){Long emp=proveedores.autorizar(proveedor);var p=promociones.findByEmpIdAndPrmIdAndPrmActTrue(emp,id).orElseThrow();return imagen(imagenes.cargar(emp,"PRODUCTOS","promociones",p.getPrmIma()));}

    @GetMapping("/publico/{token}") public CatalogoDtos.CatalogoPublico publico(@PathVariable String token){return catalogo.catalogo(token);}
    @PostMapping("/publico/{token}/pedidos") public CatalogoDtos.PedidoConfirmacion pedir(@PathVariable String token,@Valid @RequestBody CatalogoDtos.PedidoEntrada e){return catalogo.pedir(token,e);}
    @PostMapping("/empleados/pedidos") public CatalogoDtos.PedidoConfirmacion pedirEmpleado(@RequestParam String token,@Valid @RequestBody CatalogoDtos.PedidoEntrada e){
        if(!contexto.empleado())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo los empleados pueden registrar pedidos desde esta pantalla.");
        return catalogo.pedirEmpleado(token,e,contexto.empresaId(),contexto.nombreUsuario());
    }
    @GetMapping("/publico/{token}/productos/{id}/imagen") public ResponseEntity<Resource> imagenProducto(@PathVariable String token,@PathVariable Long id){var c=catalogo.contexto(token);Producto p=productos.findByEmpIdAndProIdAndProActTrue(c.empId(),id).orElseThrow();return imagen(imagenesCatalogo.producto(c.empId(),p));}
    @GetMapping("/publico/{token}/servicios/{id}/imagen") public ResponseEntity<Resource> imagenServicio(@PathVariable String token,@PathVariable Long id){var c=catalogo.contexto(token);var s=servicios.findByEmpIdAndSerIdAndSerActTrue(c.empId(),id).orElseThrow();return imagen(imagenesCatalogo.servicio(c.empId(),s));}
    @GetMapping("/publico/{token}/empresa/imagen") public ResponseEntity<Resource> imagenEmpresa(@PathVariable String token){var c=catalogo.contexto(token);var e=empresas.findByEmpId(c.empId()).orElseThrow();return imagen(imagenes.cargar(c.empId(),"ADMINISTRACION","empresas",e.getEmpIma()));}
    @GetMapping("/publico/{token}/promociones/{id}/imagen") public ResponseEntity<Resource> imagenPromocion(@PathVariable String token,@PathVariable Long id){var c=catalogo.contexto(token);var p=promociones.findByEmpIdAndPrmIdAndPrmActTrue(c.empId(),id).orElseThrow();return imagen(imagenes.cargar(c.empId(),"PRODUCTOS","promociones",p.getPrmIma()));}

    private byte[] generarQr(String texto,CatalogoPosicion posicion)throws Exception{
        BitMatrix matriz=new QRCodeWriter().encode(texto,BarcodeFormat.QR_CODE,600,600);
        BufferedImage codigo=MatrixToImageWriter.toBufferedImage(matriz);
        BufferedImage lamina=new BufferedImage(760,860,BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico=lamina.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        grafico.setColor(Color.WHITE);grafico.fillRect(0,0,lamina.getWidth(),lamina.getHeight());
        grafico.drawImage(codigo,80,55,null);
        grafico.setColor(new Color(23,32,51));
        dibujarCentrado(grafico,posicion.getCapUbi(),700,36,Font.BOLD);
        dibujarCentrado(grafico,"Fila "+posicion.getCapFil()+"  |  Columna "+posicion.getCapCol(),765,28,Font.PLAIN);
        dibujarCentrado(grafico,"Escanee para abrir el catalogo",815,20,Font.PLAIN);
        grafico.dispose();
        ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(lamina,"png",out);return out.toByteArray();
    }
    private void dibujarCentrado(Graphics2D grafico,String texto,int y,int tamanio,int estilo){
        String valor=texto==null?"":texto;
        Font fuente=new Font("SansSerif",estilo,tamanio);
        grafico.setFont(fuente);
        while(tamanio>16&&grafico.getFontMetrics().stringWidth(valor)>700){tamanio-=2;fuente=new Font("SansSerif",estilo,tamanio);grafico.setFont(fuente);}
        grafico.drawString(valor,(760-grafico.getFontMetrics().stringWidth(valor))/2,y);
    }
    private ResponseEntity<Resource> imagen(Resource r){String n=r.getFilename()==null?"":r.getFilename().toLowerCase();MediaType t=n.endsWith(".svg")?MediaType.parseMediaType("image/svg+xml"):n.endsWith(".png")?MediaType.IMAGE_PNG:n.endsWith(".webp")?MediaType.parseMediaType("image/webp"):MediaType.IMAGE_JPEG;return ResponseEntity.ok().contentType(t).cacheControl(CacheControl.noCache()).body(r);}
}
