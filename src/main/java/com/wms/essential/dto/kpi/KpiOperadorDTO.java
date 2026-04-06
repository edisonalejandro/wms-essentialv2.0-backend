package com.wms.essential.dto.kpi;

import java.math.BigDecimal;

public record KpiOperadorDTO(
        String codUsuario,
        String nombreUsuario,
        long totalDocumentos,
        long totalLineas,
        BigDecimal totalUnidades,
        Double promLineasPorDocumento
) {}
