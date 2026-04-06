package com.wms.essential.repository;

import com.wms.essential.domain.Merma;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MermaRepository extends JpaRepository<Merma, Long> {
    Optional<Merma> findByNroMerma(String nroMerma);
    Page<Merma> findByCodAlmacenOrderByFechaCreacionDesc(String codAlmacen, Pageable pageable);
    List<Merma> findByCodAlmacenAndFechaMermaBetweenOrderByFechaMermaDesc(String codAlmacen, LocalDate desde, LocalDate hasta);
    long countByCodAlmacen(String codAlmacen);
    String findTopByCodAlmacenOrderByNroMermaDescNroMerma(String codAlmacen);
}
