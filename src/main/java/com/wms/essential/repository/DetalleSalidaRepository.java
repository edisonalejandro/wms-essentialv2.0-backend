package com.wms.essential.repository;

import com.wms.essential.domain.DetalleSalida;
import com.wms.essential.domain.DetalleSalidaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DetalleSalidaRepository
        extends JpaRepository<DetalleSalida, DetalleSalidaId>,
                JpaSpecificationExecutor<DetalleSalida> {

    List<DetalleSalida> findByNroDocumento(String nroDocumento);
    Optional<DetalleSalida> findByNroDocumentoAndNroLinea(String nroDocumento, String nroLinea);
    void deleteByNroDocumentoAndNroLinea(String nroDocumento, String nroLinea);
    long countByNroDocumento(String nroDocumento);

    /**
     * Cross-dock: encuentra líneas de salida pendientes (PE) del producto dado
     * cuyos documentos estén en estado apto para cross-dock (PE o LI).
     */
    @Query("""
        SELECT d FROM DetalleSalida d
        WHERE d.codProducto = :codProducto
          AND d.codEstado   = 'PE'
          AND EXISTS (
              SELECT s FROM DocumentoSalida s
              WHERE s.nroDocumento = d.nroDocumento
                AND s.codAlmacen  = :codAlmacen
                AND s.codEstado  IN ('PE','LI')
          )
        """)
    List<DetalleSalida> findOportunidadesCrossDock(
            @Param("codAlmacen") String codAlmacen,
            @Param("codProducto") String codProducto);
}
