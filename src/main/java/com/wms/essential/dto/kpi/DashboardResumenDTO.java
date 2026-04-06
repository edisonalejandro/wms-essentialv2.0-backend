package com.wms.essential.dto.kpi;

import java.math.BigDecimal;

public record DashboardResumenDTO(
        // Recepciones
        long recepcionesHoy,
        long recepcionesSemana,
        long recepcionesMes,
        long lineasRecibidasHoy,

        // Picking
        long olasCompletadasHoy,
        long olasCompletadasSemana,
        long lineasPickeadasHoy,

        // Packing / Despacho
        long documentosDespachadosHoy,
        long documentosDespachadosSemana,
        long bultosDespachadosHoy,

        // Inventario
        long alertasStockMinimo,

        // Movimientos del día
        BigDecimal unidadesIngresoHoy,
        BigDecimal unidadesSalidaHoy
) {}
