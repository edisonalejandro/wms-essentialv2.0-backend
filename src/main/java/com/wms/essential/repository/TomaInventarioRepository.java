package com.wms.essential.repository;

import com.wms.essential.domain.TomaInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TomaInventarioRepository extends JpaRepository<TomaInventario, Long>,
        JpaSpecificationExecutor<TomaInventario> {
}
