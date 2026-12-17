package com.jbrempresa.backend.entity;
import jakarta.persistence.*;import java.time.LocalDateTime;
@Entity @Table(name="compras_movimiento")
public class CompraMovimiento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long empId;
 @Column(nullable=false) public Long compraId;
 @Column(nullable=false) public String tipo;
 public String causa;
 public String usuario;
 public LocalDateTime fecha;
 @Column(columnDefinition="text") public String documento;
}
