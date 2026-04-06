package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_packing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetallePacking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_packing")
    private Long idDetallePacking;

    @Column(name = "id_bulto", nullable = false)
    private Long idBulto;

    @Column(name = "nro_doc_salida", nullable = false, length = 20)
    private String nroDocSalida;

    @Column(name = "nro_linea", nullable = false, length = 4)
    private String nroLinea;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cantidad_empacada", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadEmpacada;
}
