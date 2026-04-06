package com.wms.essential.service.opcionales;

import com.wms.essential.domain.Notificacion;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.NotificacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository repo;

    public List<Notificacion> listarRecientes(String codAlmacen) {
        return repo.findByCodAlmacenOrderByCreatedAtDesc(codAlmacen);
    }

    public long contarNoLeidas(String codAlmacen) {
        return repo.countByCodAlmacenAndLeidaFalse(codAlmacen);
    }

    @Transactional
    public Notificacion marcarLeida(Long id) {
        Notificacion n = repo.findById(id)
                .orElseThrow(() -> WmsException.notFound("Notificacion", String.valueOf(id)));
        n.setLeida(true);
        return repo.save(n);
    }

    @Transactional
    public void marcarTodasLeidas(String codAlmacen) {
        repo.marcarTodasLeidas(codAlmacen);
    }

    /** Crea una notificación de recepción completa */
    public void crearRecepcionCompleta(String codAlmacen, String nroDocumento) {
        repo.save(Notificacion.builder()
                .codAlmacen(codAlmacen)
                .tipo("RC")
                .titulo("OC Recibida Completamente")
                .mensaje("El documento de entrada " + nroDocumento + " fue recibido en su totalidad.")
                .nroDocumento(nroDocumento)
                .build());
    }

    /** Crea una notificación de pedido listo para despacho */
    public void crearPedidoListoDespacho(String codAlmacen, String nroDocumento) {
        repo.save(Notificacion.builder()
                .codAlmacen(codAlmacen)
                .tipo("PK")
                .titulo("Pedido Listo para Despacho")
                .mensaje("El pedido " + nroDocumento + " completó el picking y está listo para despachar.")
                .nroDocumento(nroDocumento)
                .build());
    }
}
