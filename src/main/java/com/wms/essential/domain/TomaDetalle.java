package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "toma_detalle")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TomaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_toma_detalle")
    private Long idTomaDetalle;

    @Column(name = "id_toma", nullable = false)
    private Long idToma;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_ubicacion", nullable = false, length = 20)
    private String codUbicacion;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Builder.Default
    @Column(name = "cantidad_sistema", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadSistema = BigDecimal.ZERO;

    @Column(name = "cantidad_contada", precision = 12, scale = 3)
    private BigDecimal cantidadContada;

    /** Columna generada en DB: cantidad_contada - cantidad_sistema */
    @Column(name = "diferencia", insertable = false, updatable = false, precision = 12, scale = 3)
    private BigDecimal diferencia;

    @Builder.Default
    @Column(name = "ajustado", nullable = false)
    private Boolean ajustado = false;

    @Column(name = "cod_usuario_conteo", length = 20)
    private String codUsuarioConteo;

    @Column(name = "fecha_conteo")
    private Instant fechaConteo;
}
