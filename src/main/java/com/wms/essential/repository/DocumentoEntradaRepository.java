package com.wms.essential.repository;

import com.wms.essential.domain.DocumentoEntrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DocumentoEntradaRepository
        extends JpaRepository<DocumentoEntrada, String>,
                JpaSpecificationExecutor<DocumentoEntrada> {

    List<DocumentoEntrada> findByCodAlmacenAndCodEstadoIn(String codAlmacen, List<String> estados);

    List<DocumentoEntrada> findByCodAlmacenAndTipoDocumentoAndCodEstadoIn(
            String codAlmacen, String tipoDocumento, List<String> estados);

    java.util.Optional<DocumentoEntrada> findByNroDocumento(String nroDocumento);
}
