package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "almacen")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Almacen {

    @Id
    @Column(name = "cod_almacen", length = 10)
    private String codAlmacen;

    @Column(name = "nom_almacen", nullable = false, length = 100)
    private String nomAlmacen;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
