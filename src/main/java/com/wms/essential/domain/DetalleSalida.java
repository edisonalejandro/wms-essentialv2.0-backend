package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_salida")
@IdClass(DetalleSalidaId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleSalida {

    @Id
    @Column(name = "nro_documento", nullable = false, length = 20)
    private String nroDocumento;

    @Id
    @Column(name = "nro_linea", nullable = false, length = 4)
    private String nroLinea;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cantidad_solicitada", precision = 12, scale = 3)
    private BigDecimal cantidadSolicitada;

    @Builder.Default
    @Column(name = "cantidad_pickeada", precision = 12, scale = 3)
    private BigDecimal cantidadPickeada = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "cantidad_empacada", precision = 12, scale = 3)
    private BigDecimal cantidadEmpacada = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "cantidad_despachada", precision = 12, scale = 3)
    private BigDecimal cantidadDespachada = BigDecimal.ZERO;

    /** PE=Pendiente, PK=Pickeado, EP=Empacado, DE=Despachado */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "PE";

    @Column(name = "lote", length = 50)
    private String lote;

    @Column(name = "lote_destino", length = 50)
    private String loteDestino;

    @Column(name = "cod_operador", length = 20)
    private String codOperador;

    @Column(name = "observaciones", length = 200)
    private String observaciones;
}
