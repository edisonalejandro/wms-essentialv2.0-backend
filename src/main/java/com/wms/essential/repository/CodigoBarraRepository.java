package com.wms.essential.repository;

import com.wms.essential.domain.CodigoBarra;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CodigoBarraRepository extends JpaRepository<CodigoBarra, Long> {
    List<CodigoBarra> findByCodProductoAndCodEstado(String codProducto, String codEstado);
    Optional<CodigoBarra> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
