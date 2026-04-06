package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "detalle_entrada")
@IdClass(DetalleEntradaId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleEntrada {

    @Id
    @Column(name = "nro_documento", nullable = false, length = 20)
    private String nroDocumento;

    @Id
    @Column(name = "nro_linea", nullable = false, length = 4)
    private String nroLinea;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cantidad_solicitada", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadSolicitada;

    @Builder.Default
    @Column(name = "cantidad_recibida", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadRecibida = BigDecimal.ZERO;

    /** PE=Pendiente, RC=Recibido, CE=Cerrado */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "PE";

    @Column(name = "lote", length = 50)
    private String lote;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "observaciones", length = 200)
    private String observaciones;
}
