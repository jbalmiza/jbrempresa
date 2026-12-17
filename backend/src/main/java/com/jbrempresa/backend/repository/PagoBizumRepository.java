package com.jbrempresa.backend.repository;
import com.jbrempresa.backend.entity.PagoBizum;import org.springframework.data.jpa.repository.*;import jakarta.persistence.LockModeType;import java.util.*;
public interface PagoBizumRepository extends JpaRepository<PagoBizum,Long>{
 Optional<PagoBizum> findByEmpIdAndClavePeticion(Long empId,String clave);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from PagoBizum p where p.empId=:empId and p.id=:id") Optional<PagoBizum> bloquearPorEmpresa(Long empId,Long id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from PagoBizum p where p.referencia=:referencia") Optional<PagoBizum> bloquear(String referencia);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from PagoBizum p where p.token=:token") Optional<PagoBizum> porToken(String token);
 List<PagoBizum> findByEmpIdOrderByCreadoDesc(Long empId);
 List<PagoBizum> findTop50ByEstadoOrderByCreadoAsc(String estado);
 List<PagoBizum> findTop50ByEstadoAndCaducaBeforeOrderByCreadoAsc(String estado,java.time.LocalDateTime fecha);
 boolean existsByEmpIdAndPedidoId(Long empId,Long pedidoId);
}
