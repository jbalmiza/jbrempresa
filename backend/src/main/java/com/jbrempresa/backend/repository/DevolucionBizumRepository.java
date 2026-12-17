package com.jbrempresa.backend.repository;

import com.jbrempresa.backend.entity.DevolucionBizum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface DevolucionBizumRepository extends JpaRepository<DevolucionBizum,Long> {
    List<DevolucionBizum> findByEmpIdAndPagoIdOrderByCreadoAsc(Long empId,Long pagoId);
    List<DevolucionBizum> findByEmpIdOrderByCreadoAsc(Long empId);
    Optional<DevolucionBizum> findByEmpIdAndId(Long empId,Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select d from DevolucionBizum d where d.empId=:empId and d.id=:id") Optional<DevolucionBizum> bloquearPorEmpresa(Long empId,Long id);
    Optional<DevolucionBizum> findByEmpIdAndClavePeticion(Long empId,String clave);
}
