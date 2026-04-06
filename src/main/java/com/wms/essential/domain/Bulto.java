package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bulto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bulto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bulto")
    private Long idBulto;

    @Column(name = "cod_bulto", nullable = false, unique = true, length = 30)
    private String codBulto;

    @Column(name = "nro_doc_salida", nullable = false, length = 20)
    private String nroDocSalida;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    /** A=Abierto, C=Cerrado, D=Despachado */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";

    @Column(name = "peso_total", precision = 10, scale = 3)
    private BigDecimal pesoTotal;

    @Builder.Default
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
