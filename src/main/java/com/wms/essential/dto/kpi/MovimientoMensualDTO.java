package com.wms.essential.dto.kpi;

import java.math.BigDecimal;

public record MovimientoMensualDTO(
        int anio,
        int mes,
        String codProducto,
        String nombreProducto,
        BigDecimal totalEntradas,
        BigDecimal totalSalidas,
        BigDecimal totalAjustes
) {}
