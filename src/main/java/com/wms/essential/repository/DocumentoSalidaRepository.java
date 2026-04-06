package com.wms.essential.repository;

import com.wms.essential.domain.DocumentoSalida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface DocumentoSalidaRepository
        extends JpaRepository<DocumentoSalida, String>,
                JpaSpecificationExecutor<DocumentoSalida> {

    List<DocumentoSalida> findByCodAlmacenAndCodEstadoIn(String codAlmacen, List<String> estados);

    List<DocumentoSalida> findByCodAlmacenAndCodEstadoOrderByFechaEmisionDesc(
            String codAlmacen, String codEstado);

    List<DocumentoSalida> findByCodAlmacenAndTipoDocumentoOrderByFechaCreacionDesc(
            String codAlmacen, String tipoDocumento);

    List<DocumentoSalida> findByCodAlmacenAndTipoDocumentoAndCodEstadoInOrderByFechaCreacionDesc(
            String codAlmacen, String tipoDocumento, List<String> estados);
}
