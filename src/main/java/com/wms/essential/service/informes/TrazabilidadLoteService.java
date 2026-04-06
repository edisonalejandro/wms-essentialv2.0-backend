package com.wms.essential.service.informes;

import com.wms.essential.domain.DetallePicking;
import com.wms.essential.repository.DetallePickingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Trazabilidad de lote: dado un número de lote, devuelve qué pedidos
 * incluyeron unidades de ese lote y en qué ubicaciones se pickearon.
 */
@Service
@RequiredArgsConstructor
public class TrazabilidadLoteService {

    private final DetallePickingRepository detallePickingRepo;

    /** DTO de respuesta por documento. */
    public record TrazabilidadItem(
            String nroDocumento,
            String nroLinea,
            String codProducto,
            String codUbicacion,
            String codLpn,
            java.math.BigDecimal cantidadSolicitada,
            java.math.BigDecimal cantidadPickeada,
            String codEstado,
            String codUsuario
    ) {}

    /** DTO agrupado por documento. */
    public record TrazabilidadPorDocumento(
            String nroDocumento,
            List<TrazabilidadItem> lineas
    ) {}

    /**
     * Retorna todos los movimientos de picking que involucran el lote dado.
     * Opcionalmente filtrado por almacén.
     */
    public List<TrazabilidadPorDocumento> buscarPorLote(String lote, String codAlmacen) {
        List<DetallePicking> registros = (codAlmacen != null && !codAlmacen.isBlank())
                ? detallePickingRepo.findByLoteIgnoreCaseAndCodAlmacen(lote, codAlmacen)
                : detallePickingRepo.findByLoteIgnoreCase(lote);

        Map<String, List<TrazabilidadItem>> agrupado = registros.stream()
                .map(dp -> new TrazabilidadItem(
                        dp.getNroDocumento(),
                        dp.getNroLinea(),
                        dp.getCodProducto(),
                        dp.getCodUbicacion(),
                        dp.getCodLpn(),
                        dp.getCantidadSolicitada(),
                        dp.getCantidadPickeada(),
                        dp.getCodEstado(),
                        dp.getCodUsuario()
                ))
                .collect(Collectors.groupingBy(TrazabilidadItem::nroDocumento));

        return agrupado.entrySet().stream()
                .map(e -> new TrazabilidadPorDocumento(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(TrazabilidadPorDocumento::nroDocumento))
                .collect(Collectors.toList());
    }
}
