package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ubicacion_fisica")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UbicacionFisica {

    @Id
    @Column(name = "cod_ubicacion", length = 20)
    private String codUbicacion;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_zona", length = 10)
    private String codZona;

    /** R=Recepción, SS=Stock Simple, SM=Stock Multi, MA=Máquina, PP=Picking, RR=Reserva, DE=Despacho */
    @Column(name = "tipo_ubicacion", nullable = false, length = 2)
    private String tipoUbicacion;

    @Column(name = "calle", length = 5)
    private String calle;

    @Column(name = "hilera", length = 5)
    private String hilera;

    @Column(name = "columna", length = 5)
    private String columna;

    @Column(name = "nivel", length = 5)
    private String nivel;

    @Column(name = "secuencia_orden", nullable = false)
    private Integer secuenciaOrden = 0;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";

    /** Capacidad máxima en unidades. NULL = sin límite. */
    @Column(name = "capacidad_maxima", precision = 12, scale = 3)
    private BigDecimal capacidadMaxima;

    /** Unidad de la capacidad: UND, KG, M3. Default UND. */
    @Column(name = "unidad_capacidad", length = 10)
    private String unidadCapacidad = "UND";
}
