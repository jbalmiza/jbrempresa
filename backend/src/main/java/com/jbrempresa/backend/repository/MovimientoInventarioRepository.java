package com.jbrempresa.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.jbrempresa.backend.entity.MovimientoInventario;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByEmpIdAndMviClaAndMviArtIdOrderByMviFecMovDescMviIdDesc(Long empId, String clase, Long articulo);
    List<MovimientoInventario> findByEmpIdOrderByMviFecMovDescMviIdDesc(Long empId);
    List<MovimientoInventario> findAllByOrderByEmpIdAscMviFecMovDescMviIdDesc();
    List<MovimientoInventario> findByEmpIdAndMviDocTipAndMviDocId(Long empId, String documentoTipo, Long documentoId);
    void deleteByEmpIdAndMviClaAndMviArtId(Long empId, String clase, Long articulo);
}
