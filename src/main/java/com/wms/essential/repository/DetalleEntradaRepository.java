package com.wms.essential.repository;

import com.wms.essential.domain.DetalleEntrada;
import com.wms.essential.domain.DetalleEntradaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface DetalleEntradaRepository
        extends JpaRepository<DetalleEntrada, DetalleEntradaId>,
                JpaSpecificationExecutor<DetalleEntrada> {

    List<DetalleEntrada> findByNroDocumento(String nroDocumento);

    Optional<DetalleEntrada> findByNroDocumentoAndNroLinea(String nroDocumento, String nroLinea);

    void deleteByNroDocumentoAndNroLinea(String nroDocumento, String nroLinea);

    long countByNroDocumento(String nroDocumento);
}
