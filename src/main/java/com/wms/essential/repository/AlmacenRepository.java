package com.wms.essential.repository;

import com.wms.essential.domain.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlmacenRepository extends JpaRepository<Almacen, String> {
    List<Almacen> findByCodEstado(String codEstado);
}
