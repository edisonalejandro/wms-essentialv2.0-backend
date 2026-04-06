package com.wms.essential.repository;

import com.wms.essential.domain.Lpn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LpnRepository extends JpaRepository<Lpn, String> {
    Optional<Lpn> findByCodLpnAndCodAlmacen(String codLpn, String codAlmacen);
    List<Lpn> findByCodAlmacenAndCodUbicacion(String codAlmacen, String codUbicacion);
}
