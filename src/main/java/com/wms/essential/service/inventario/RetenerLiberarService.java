package com.wms.essential.service.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.Lpn;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.LpnRepository;
import com.wms.essential.repository.UbicacionFisicaRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RetenerLiberarService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final LpnRepository lpnRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final MovimientoHelper movimientoHelper;

    // ── RETENER / LIBERAR LPN ──────────────────────────────────────────────

    @Transactional
    public void retenerLpn(String codAlmacen, String codLpn, String codUsuario) {
        Lpn lpn = lpnRepo.findByCodLpnAndCodAlmacen(codLpn, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("LPN", codLpn));

        if (!"D".equals(lpn.getCodEstado())) {
            throw WmsException.conflict("El LPN " + codLpn + " no está en estado Disponible");
        }

        lpn.setCodEstado("R");
        lpnRepo.save(lpn);

        inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn)
                .forEach(inv -> { inv.setCodEstado("R"); inventarioRepo.save(inv); });

        movimientoHelper.registrar(700, codAlmacen, codUsuario,
                lpn.getCodUbicacion(), null, null, codLpn,
                null, null, null, null, null, null);
    }

    @Transactional
    public void liberarLpn(String codAlmacen, String codLpn, String codUsuario) {
        Lpn lpn = lpnRepo.findByCodLpnAndCodAlmacen(codLpn, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("LPN", codLpn));

        if (!"R".equals(lpn.getCodEstado())) {
            throw WmsException.conflict("El LPN " + codLpn + " no está Retenido");
        }

        lpn.setCodEstado("D");
        lpnRepo.save(lpn);

        inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn)
                .forEach(inv -> { inv.setCodEstado("D"); inventarioRepo.save(inv); });

        movimientoHelper.registrar(710, codAlmacen, codUsuario,
                lpn.getCodUbicacion(), null, null, codLpn,
                null, null, null, null, null, null);
    }

    // ── RETENER / LIBERAR UBICACIÓN ────────────────────────────────────────

    @Transactional
    public void retenerUbicacion(String codAlmacen, String codUbicacion, String codUsuario) {
        ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacion, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("Ubicación", codUbicacion));

        List<InventarioAlmacen> stocks = inventarioRepo
                .findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion)
                .stream().filter(i -> "D".equals(i.getCodEstado())).toList();

        stocks.forEach(inv -> { inv.setCodEstado("R"); inventarioRepo.save(inv); });

        lpnRepo.findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion)
                .stream().filter(l -> "D".equals(l.getCodEstado()))
                .forEach(l -> { l.setCodEstado("R"); lpnRepo.save(l); });

        movimientoHelper.registrar(720, codAlmacen, codUsuario,
                codUbicacion, null, null, null, null, null, null, null, null, null);
    }

    @Transactional
    public void liberarUbicacion(String codAlmacen, String codUbicacion, String codUsuario) {
        ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacion, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("Ubicación", codUbicacion));

        inventarioRepo.findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion)
                .stream().filter(i -> "R".equals(i.getCodEstado()))
                .forEach(inv -> { inv.setCodEstado("D"); inventarioRepo.save(inv); });

        lpnRepo.findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion)
                .stream().filter(l -> "R".equals(l.getCodEstado()))
                .forEach(l -> { l.setCodEstado("D"); lpnRepo.save(l); });

        movimientoHelper.registrar(730, codAlmacen, codUsuario,
                codUbicacion, null, null, null, null, null, null, null, null, null);
    }
}
