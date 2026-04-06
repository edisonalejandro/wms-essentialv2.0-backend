package com.wms.essential.repository;

import com.wms.essential.domain.UbicacionFisica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UbicacionFisicaRepository extends JpaRepository<UbicacionFisica, String> {

    List<UbicacionFisica> findByCodAlmacenAndTipoUbicacionAndCodEstado(
            String codAlmacen, String tipoUbicacion, String codEstado);

    List<UbicacionFisica> findByCodAlmacenAndCodEstado(String codAlmacen, String codEstado);

    Optional<UbicacionFisica> findByCodUbicacionAndCodAlmacen(String codUbicacion, String codAlmacen);
}
