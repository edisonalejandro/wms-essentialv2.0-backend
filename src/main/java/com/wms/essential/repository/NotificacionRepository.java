package com.wms.essential.repository;

import com.wms.essential.domain.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByCodAlmacenOrderByCreatedAtDesc(String codAlmacen);

    List<Notificacion> findByCodAlmacenAndLeidaFalseOrderByCreatedAtDesc(String codAlmacen);

    long countByCodAlmacenAndLeidaFalse(String codAlmacen);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.codAlmacen = :codAlmacen AND n.leida = false")
    void marcarTodasLeidas(String codAlmacen);
}
