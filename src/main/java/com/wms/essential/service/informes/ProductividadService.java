package com.wms.essential.service.informes;

import com.wms.essential.repository.DetallePickingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Calcula KPIs de productividad de operadores de picking.
 * Métrica principal: líneas pickeadas por hora (líneas completadas / tiempo total en horas).
 */
@Service
@RequiredArgsConstructor
public class ProductividadService {

    private final DetallePickingRepository detallePickingRepo;

    public record ProductividadOperador(
            String codUsuario,
            long totalLineas,
            double totalPickeado,
            double tiempoTotalMin,
            double lineasPorHora
    ) {}

    public List<ProductividadOperador> calcular(String codAlmacen,
                                                LocalDateTime desde,
                                                LocalDateTime hasta) {
        List<Object[]> rows = detallePickingRepo.productividadPorOperador(codAlmacen, desde, hasta);
        return rows.stream().map(r -> {
            String usuario        = (String) r[0];
            long   totalLineas    = ((Number) r[1]).longValue();
            double totalPickeado  = ((Number) r[2]).doubleValue();
            double tiempoTotalMin = ((Number) r[3]).doubleValue();
            double horas          = tiempoTotalMin / 60.0;
            double lineasPorHora  = horas > 0 ? totalLineas / horas : 0.0;
            return new ProductividadOperador(usuario, totalLineas, totalPickeado, tiempoTotalMin, lineasPorHora);
        }).toList();
    }
}
