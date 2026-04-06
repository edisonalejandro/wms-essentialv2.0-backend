package com.wms.essential.repository;

import com.wms.essential.domain.FamiliaArticulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface FamiliaArticuloRepository extends JpaRepository<FamiliaArticulo, String>, JpaSpecificationExecutor<FamiliaArticulo> {
    List<FamiliaArticulo> findByCodEstado(String codEstado);
}
