package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {

    @Id
    @Column(name = "cod_producto", length = 30)
    private String codProducto;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "unidad_medida", nullable = false, length = 10)
    private String unidadMedida = "UNI";

    @Column(name = "peso", precision = 10, scale = 3)
    private java.math.BigDecimal peso;

    @Column(name = "volumen", precision = 10, scale = 3)
    private java.math.BigDecimal volumen;

    @Column(name = "rotacion", length = 1)
    private String rotacion;

    /** Si true, cada unidad recibida o pickeada debe tener número de serie registrado. */
    @Column(name = "controla_serie", nullable = false)
    @Builder.Default
    private Boolean controlaSerie = false;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
