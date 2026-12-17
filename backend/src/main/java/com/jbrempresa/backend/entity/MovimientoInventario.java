package com.jbrempresa.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

// Movimiento de inventario de un producto o componente. La cantidad es positiva en las entradas y negativa en las salidas.
@Entity
@Table(name = "movimientos_inventario", indexes = {
        @Index(name = "ix_mov_inv_articulo", columnList = "emp_id,mvi_cla,mvi_art_id"),
        @Index(name = "ix_mov_inv_documento", columnList = "emp_id,mvi_doc_tip,mvi_doc_id")})
public class MovimientoInventario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "mvi_id") private Long mviId;
    @Column(name = "emp_id", nullable = false) private Long empId;
    @Column(name = "mvi_cla", nullable = false, length = 20) private String mviCla;
    @Column(name = "mvi_art_id", nullable = false) private Long mviArtId;
    @Column(name = "mvi_art_nom", length = 200) private String mviArtNom;
    @Column(name = "mvi_tip", nullable = false, length = 10) private String mviTip;
    @Column(name = "mvi_cau", nullable = false, length = 30) private String mviCau;
    @Column(name = "mvi_can", nullable = false, precision = 14, scale = 4) private BigDecimal mviCan;
    @Column(name = "mvi_sto_ant", nullable = false, precision = 14, scale = 4) private BigDecimal mviStoAnt;
    @Column(name = "mvi_sto_pos", nullable = false, precision = 14, scale = 4) private BigDecimal mviStoPos;
    @Column(name = "mvi_doc_tip", length = 20) private String mviDocTip;
    @Column(name = "mvi_doc_id") private Long mviDocId;
    @Column(name = "mvi_doc_num", length = 50) private String mviDocNum;
    @Column(name = "mvi_obs", length = 500) private String mviObs;
    @Column(name = "mvi_usu_mov", nullable = false, length = 100) private String mviUsuMov;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss") @Column(name = "mvi_fec_mov", nullable = false) private LocalDateTime mviFecMov;

    public Long getMviId() { return mviId; } public void setMviId(Long v) { mviId = v; }
    public Long getEmpId() { return empId; } public void setEmpId(Long v) { empId = v; }
    public String getMviCla() { return mviCla; } public void setMviCla(String v) { mviCla = v; }
    public Long getMviArtId() { return mviArtId; } public void setMviArtId(Long v) { mviArtId = v; }
    public String getMviArtNom() { return mviArtNom; } public void setMviArtNom(String v) { mviArtNom = v; }
    public String getMviTip() { return mviTip; } public void setMviTip(String v) { mviTip = v; }
    public String getMviCau() { return mviCau; } public void setMviCau(String v) { mviCau = v; }
    public BigDecimal getMviCan() { return mviCan; } public void setMviCan(BigDecimal v) { mviCan = v; }
    public BigDecimal getMviStoAnt() { return mviStoAnt; } public void setMviStoAnt(BigDecimal v) { mviStoAnt = v; }
    public BigDecimal getMviStoPos() { return mviStoPos; } public void setMviStoPos(BigDecimal v) { mviStoPos = v; }
    public String getMviDocTip() { return mviDocTip; } public void setMviDocTip(String v) { mviDocTip = v; }
    public Long getMviDocId() { return mviDocId; } public void setMviDocId(Long v) { mviDocId = v; }
    public String getMviDocNum() { return mviDocNum; } public void setMviDocNum(String v) { mviDocNum = v; }
    public String getMviObs() { return mviObs; } public void setMviObs(String v) { mviObs = v; }
    public String getMviUsuMov() { return mviUsuMov; } public void setMviUsuMov(String v) { mviUsuMov = v; }
    public LocalDateTime getMviFecMov() { return mviFecMov; } public void setMviFecMov(LocalDateTime v) { mviFecMov = v; }
}
