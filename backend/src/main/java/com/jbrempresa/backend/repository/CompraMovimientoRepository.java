package com.jbrempresa.backend.repository;
import java.util.List;import org.springframework.data.jpa.repository.JpaRepository;import com.jbrempresa.backend.entity.CompraMovimiento;
public interface CompraMovimientoRepository extends JpaRepository<CompraMovimiento,Long>{List<CompraMovimiento> findByEmpIdAndCompraIdOrderByIdDesc(Long empresa,Long compra);void deleteByEmpIdAndCompraId(Long empresa,Long compra);}
