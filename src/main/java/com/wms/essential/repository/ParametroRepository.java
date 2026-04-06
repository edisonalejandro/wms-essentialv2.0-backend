package com.wms.essential.repository;

import com.wms.essential.domain.Parametro;
import com.wms.essential.domain.ParametroId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParametroRepository extends JpaRepository<Parametro, ParametroId> {
    List<Parametro> findByCodAlmacen(String codAlmacen);
}
