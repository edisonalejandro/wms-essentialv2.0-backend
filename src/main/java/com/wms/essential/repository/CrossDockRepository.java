package com.wms.essential.repository;

import com.wms.essential.domain.CrossDock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CrossDockRepository extends JpaRepository<CrossDock, Long> {
    List<CrossDock> findByCodAlmacenOrderByFechaOperacionDesc(String codAlmacen);
    List<CrossDock> findByNroDocEntradaOrderByFechaOperacionDesc(String nroDocEntrada);
    List<CrossDock> findByNroDocSalidaOrderByFechaOperacionDesc(String nroDocSalida);
}
