package com.wms.essential.repository;

import com.wms.essential.domain.ClaseArticulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface ClaseArticuloRepository extends JpaRepository<ClaseArticulo, String>, JpaSpecificationExecutor<ClaseArticulo> {
    List<ClaseArticulo> findByCodFamiliaAndCodEstado(String codFamilia, String codEstado);
}
