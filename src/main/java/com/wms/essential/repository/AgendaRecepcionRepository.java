package com.wms.essential.repository;

import com.wms.essential.domain.AgendaRecepcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AgendaRecepcionRepository extends JpaRepository<AgendaRecepcion, Long> {

    List<AgendaRecepcion> findByCodAlmacenAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            String codAlmacen, LocalDate desde, LocalDate hasta);

    List<AgendaRecepcion> findByCodAlmacenAndFechaOrderByHoraInicioAsc(
            String codAlmacen, LocalDate fecha);
}
