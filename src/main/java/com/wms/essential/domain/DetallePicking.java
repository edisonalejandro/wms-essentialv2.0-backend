package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "detalle_picking")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetallePicking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_picking")
    private Long idPicking;

    @Column(name = "nro_documento", nullable = false, length = 20)
    private String nroDocumento;

    @Column(name = "nro_linea", nullable = false, length = 4)
    private String nroLinea;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cod_ubicacion", nullable = false, length = 20)
    private String codUbicacion;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Column(name = "cantidad_solicitada", precision = 12, scale = 3)
    private BigDecimal cantidadSolicitada;

    @Builder.Default
    @Column(name = "cantidad_pickeada", precision = 12, scale = 3)
    private BigDecimal cantidadPickeada = BigDecimal.ZERO;

    /** Lote del inventario de origen (propagado desde InventarioAlmacen en liberarParaPicking). */
    @Column(name = "lote", length = 50)
    private String lote;

    /** Momento en que el operador recibió la tarea (inicio de picking de línea). */
    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    /** Momento en que el operador confirmó la línea pickeada. */
    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    /** P=Pendiente, E=En Proceso, C=Completo */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "P";
}
