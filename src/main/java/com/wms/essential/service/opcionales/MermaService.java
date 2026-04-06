package com.wms.essential.service.opcionales;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.Merma;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.MermaRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class MermaService {

    private final MermaRepository mermaRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final MovimientoHelper movimientoHelper;

    public Page<Merma> listar(String codAlmacen, Pageable pageable) {
        return mermaRepo.findByCodAlmacenOrderByFechaCreacionDesc(codAlmacen, pageable);
    }

    public List<Merma> listarPorFecha(String codAlmacen, LocalDate desde, LocalDate hasta) {
        return mermaRepo.findByCodAlmacenAndFechaMermaBetweenOrderByFechaMermaDesc(codAlmacen, desde, hasta);
    }

    @Transactional
    public Merma registrar(String codAlmacen, String codProducto, String codUbicacion,
                           String codLpn, BigDecimal cantidad, String motivo,
                           String observaciones, String codUsuario) {

        // Validar stock disponible
        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, codUbicacion != null ? codUbicacion : "", codProducto, codLpn != null ? codLpn : "")
                .orElseThrow(() -> WmsException.unprocessable("No hay stock disponible para este producto/ubicación", "codProducto"));

        if (inv.getCantidadDisponible().compareTo(cantidad) < 0) {
            throw WmsException.unprocessable("Stock insuficiente: disponible=" + inv.getCantidadDisponible(), "cantidad");
        }

        // Descontar stock
        inv.setCantidadDisponible(inv.getCantidadDisponible().subtract(cantidad));
        inventarioRepo.save(inv);

        // Número correlativo
        String nroMerma = generarNro(codAlmacen);

        Merma merma = Merma.builder()
                .nroMerma(nroMerma)
                .codAlmacen(codAlmacen)
                .codProducto(codProducto)
                .codUbicacion(codUbicacion)
                .codLpn(codLpn)
                .cantidad(cantidad)
                .motivo(motivo)
                .observaciones(observaciones)
                .codUsuario(codUsuario)
                .codEstado("P")
                .fechaMerma(LocalDate.now())
                .build();

        mermaRepo.save(merma);

        // Transacción tipo 500 = MERMA
        movimientoHelper.registrar(500, codAlmacen, codUsuario,
                codUbicacion, null, codProducto, codLpn,
                nroMerma, null, cantidad, null, null, null);

        return merma;
    }

    @Transactional
    public Merma anular(String nroMerma, String codUsuario) {
        Merma merma = mermaRepo.findByNroMerma(nroMerma)
                .orElseThrow(() -> WmsException.notFound("Merma", nroMerma));

        if ("A".equals(merma.getCodEstado())) {
            throw WmsException.conflict("La merma ya está anulada");
        }

        // Reintegrar stock
        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(merma.getCodAlmacen(),
                        merma.getCodUbicacion() != null ? merma.getCodUbicacion() : "",
                        merma.getCodProducto(),
                        merma.getCodLpn() != null ? merma.getCodLpn() : "")
                .orElse(null);

        if (inv != null) {
            inv.setCantidadDisponible(inv.getCantidadDisponible().add(merma.getCantidad()));
            inventarioRepo.save(inv);
        }

        merma.setCodEstado("A");
        return mermaRepo.save(merma);
    }

    private String generarNro(String codAlmacen) {
        long count = mermaRepo.countByCodAlmacen(codAlmacen) + 1;
        return "MER-" + codAlmacen + "-" + String.format("%06d", count);
    }
}
