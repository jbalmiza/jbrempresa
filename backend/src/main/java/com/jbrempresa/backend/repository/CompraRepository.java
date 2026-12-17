package com.jbrempresa.backend.repository;

import java.util.List;
import java.util.Optional;

import com.jbrempresa.backend.entity.Compra;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    @Query("SELECT COALESCE(MAX(c.comId),0) + 1 FROM Compra c WHERE c.empId=:empId")
    Long obtenerSiguienteId(@org.springframework.data.repository.query.Param("empId") Long empId);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compra c where c.empId=:empresa and c.comId=:id")
    Optional<Compra> bloquear(@org.springframework.data.repository.query.Param("empresa") Long empresa,@org.springframework.data.repository.query.Param("id") Long id);

    // Obtiene únicamente las ventas de un cliente
    List<Compra> findByEmpId(Long empId);
    List<Compra> findAllByOrderByEmpIdAscComIdAsc();

    // Busca una venta concreta perteneciente a un cliente
    Optional<Compra> findByEmpIdAndComId(
            Long empId,
            Long comId);

}
