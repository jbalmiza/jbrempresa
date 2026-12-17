package com.jbrempresa.backend.entity;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDateTime;import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Table(name="pagos_bizum",uniqueConstraints={@UniqueConstraint(columnNames={"emp_id","clave_peticion"})})
public class PagoBizum {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="emp_id",nullable=false) public Long empId;
 @Column(nullable=false) public Long pedidoId;
 @Column(nullable=false,length=60) public String numeroPedido;
 @Column(unique=true,length=12) public String referencia;
 @JsonIgnore @Column(unique=true,nullable=false,length=64) public String token;
 @JsonIgnore @Column(name="clave_peticion",nullable=false,length=36) public String clavePeticion;
 @JsonIgnore @Column(nullable=false,length=64) public String huella;
 @Column(nullable=false,precision=14,scale=2) public BigDecimal importe;
 @Column(nullable=false,length=30) public String estado;
 @Column(nullable=false) public LocalDateTime creado;
 @Column(nullable=false) public LocalDateTime actualizado;
 @Column(nullable=false) public LocalDateTime caduca;
 @Column(length=4) public String respuesta;
 @Column(nullable=false,length=9) public String comercio;
 @Column(nullable=false,length=3) public String terminal;
 @Column(nullable=false,length=12) public String entorno="PRUEBAS";
 @JsonIgnore @Column(nullable=false,length=1024) public String claveCifrada;
 @JsonIgnore @Column(nullable=false,length=8192) public String formulario;
 @Version public Long version;
}
