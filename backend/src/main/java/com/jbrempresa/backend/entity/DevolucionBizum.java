package com.jbrempresa.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="devoluciones_bizum",uniqueConstraints=@UniqueConstraint(columnNames={"emp_id","clave_peticion"}))
public class DevolucionBizum {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="emp_id",nullable=false) public Long empId;
    @Column(nullable=false) public Long pagoId;
    @Column(nullable=false,length=12) public String referencia;
    @Column(name="clave_peticion",nullable=false,length=36) public String clavePeticion;
    @Column(nullable=false,precision=14,scale=2) public BigDecimal importe;
    @Column(nullable=false,length=30) public String estado;
    @Column(nullable=false,length=300) public String motivo;
    @Column(nullable=false,length=100) public String usuario;
    @Column(nullable=false) public LocalDateTime creado;
    @Column(nullable=false) public LocalDateTime actualizado;
    @Column(length=8) public String respuesta;
    @Version public Long version;
}
