package com.wms.essential.repository;

import com.wms.essential.domain.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProveedorRepository extends JpaRepository<Proveedor, String>, JpaSpecificationExecutor<Proveedor> {
}
