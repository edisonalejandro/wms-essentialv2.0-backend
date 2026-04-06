package com.wms.essential.service.entradas;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecepcionADMService {

    private final DocumentoEntradaRepository documentoRepo;
    private final DetalleEntradaRepository detalleRepo;

    // ─────────────────────── consultas ───────────────────────

    public Page<DocumentoEntrada> buscar(String codAlmacen, String estado,
                                         String codProveedor, LocalDate desde,
                                         LocalDate hasta, Pageable pageable) {
        Specification<DocumentoEntrada> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            if (estado != null && !estado.isBlank())
                ps.add(cb.equal(root.get("codEstado"), estado));
            if (codProveedor != null && !codProveedor.isBlank())
                ps.add(cb.equal(root.get("codProveedor"), codProveedor));
            if (desde != null)
                ps.add(cb.greaterThanOrEqualTo(root.get("fechaEmision"), desde));
            if (hasta != null)
                ps.add(cb.lessThanOrEqualTo(root.get("fechaEmision"), hasta));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return documentoRepo.findAll(spec, pageable);
    }

    public DocumentoEntrada obtener(String nroDocumento) {
        return documentoRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoEntrada", nroDocumento));
    }

    public List<DetalleEntrada> obtenerDetalles(String nroDocumento) {
        documentoRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoEntrada", nroDocumento));
        return detalleRepo.findByNroDocumento(nroDocumento);
    }

    public List<DetalleEntrada> obtenerDiferencias(String nroDocumento) {
        return detalleRepo.findByNroDocumento(nroDocumento).stream()
                .filter(d -> d.getCantidadRecibida().compareTo(d.getCantidadSolicitada()) != 0)
                .toList();
    }

    // ─────────────────────── escritura cabecera ───────────────────────

    @Transactional
    public DocumentoEntrada crear(String nroDocumento, String codAlmacen, String tipoDocumento,
                                   String codProveedor, String nroDocOrigen,
                                   LocalDate fechaEmision, String observaciones, String codUsuario) {
        if (documentoRepo.existsById(nroDocumento))
            throw WmsException.conflict("Ya existe un documento con número: " + nroDocumento);

        DocumentoEntrada doc = DocumentoEntrada.builder()
                .nroDocumento(nroDocumento)
                .codAlmacen(codAlmacen)
                .tipoDocumento(tipoDocumento != null ? tipoDocumento : "CO")
                .codProveedor(codProveedor)
                .nroDocOrigen(nroDocOrigen)
                .fechaEmision(fechaEmision != null ? fechaEmision : LocalDate.now())
                .codEstado("PE")
                .codUsuario(codUsuario)
                .observaciones(observaciones)
                .fechaCreacion(Instant.now())
                .build();
        return documentoRepo.save(doc);
    }

    @Transactional
    public DocumentoEntrada actualizarCabecera(String nroDocumento, String codProveedor,
                                                String nroDocOrigen, LocalDate fechaEmision,
                                                String observaciones) {
        DocumentoEntrada doc = obtener(nroDocumento);
        if ("RC".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se puede modificar un documento en estado " + doc.getCodEstado());

        if (codProveedor != null) doc.setCodProveedor(codProveedor);
        if (nroDocOrigen != null) doc.setNroDocOrigen(nroDocOrigen);
        if (fechaEmision != null) doc.setFechaEmision(fechaEmision);
        if (observaciones != null) doc.setObservaciones(observaciones);
        return documentoRepo.save(doc);
    }

    @Transactional
    public void anular(String nroDocumento) {
        DocumentoEntrada doc = obtener(nroDocumento);
        if ("RC".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se puede anular un documento en estado " + doc.getCodEstado());
        doc.setCodEstado("CE");
        documentoRepo.save(doc);
    }

    // ─────────────────────── escritura líneas ───────────────────────

    @Transactional
    public DetalleEntrada agregarLinea(String nroDocumento, String codProducto,
                                        BigDecimal cantidadSolicitada, String lote,
                                        LocalDate fechaVencimiento, String observaciones) {
        DocumentoEntrada doc = obtener(nroDocumento);
        if ("RC".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se pueden agregar líneas a un documento en estado " + doc.getCodEstado());

        long total = detalleRepo.countByNroDocumento(nroDocumento);
        String nroLinea = String.format("%04d", total + 1);

        DetalleEntrada detalle = DetalleEntrada.builder()
                .nroDocumento(nroDocumento)
                .nroLinea(nroLinea)
                .codProducto(codProducto)
                .cantidadSolicitada(cantidadSolicitada)
                .cantidadRecibida(BigDecimal.ZERO)
                .codEstado("PE")
                .lote(lote)
                .fechaVencimiento(fechaVencimiento)
                .observaciones(observaciones)
                .build();

        if (doc.getCodEstado().equals("PE")) {
            doc.setCodEstado("ER");
            documentoRepo.save(doc);
        }
        return detalleRepo.save(detalle);
    }

    @Transactional
    public DetalleEntrada actualizarLinea(String nroDocumento, String nroLinea,
                                           BigDecimal cantidadSolicitada, String lote,
                                           LocalDate fechaVencimiento, String observaciones) {
        DetalleEntrada d = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleEntrada", nroDocumento + "/" + nroLinea));
        if ("RC".equals(d.getCodEstado()))
            throw WmsException.conflict("No se puede modificar una línea ya recibida");

        if (cantidadSolicitada != null) d.setCantidadSolicitada(cantidadSolicitada);
        if (lote != null) d.setLote(lote);
        if (fechaVencimiento != null) d.setFechaVencimiento(fechaVencimiento);
        if (observaciones != null) d.setObservaciones(observaciones);
        return detalleRepo.save(d);
    }

    @Transactional
    public void eliminarLinea(String nroDocumento, String nroLinea) {
        DetalleEntrada d = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleEntrada", nroDocumento + "/" + nroLinea));
        if ("RC".equals(d.getCodEstado()))
            throw WmsException.conflict("No se puede eliminar una línea ya recibida");

        detalleRepo.deleteByNroDocumentoAndNroLinea(nroDocumento, nroLinea);
    }

    // ─────────────────────── confirmar ───────────────────────

    @Transactional
    public DocumentoEntrada confirmar(String nroDocumento) {
        DocumentoEntrada doc = obtener(nroDocumento);
        if (!"ER".equals(doc.getCodEstado()) && !"PE".equals(doc.getCodEstado()))
            throw WmsException.conflict("Solo se pueden confirmar documentos en estado PE o ER");

        List<DetalleEntrada> detalles = detalleRepo.findByNroDocumento(nroDocumento);
        if (detalles.isEmpty())
            throw WmsException.conflict("El documento no tiene líneas");

        boolean completo = detalles.stream()
                .allMatch(d -> d.getCantidadRecibida().compareTo(d.getCantidadSolicitada()) >= 0);

        doc.setCodEstado(completo ? "RC" : "CE");
        doc.setFechaRecepcion(Instant.now());
        return documentoRepo.save(doc);
    }
}
