package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clase_articulo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClaseArticulo {

    @Id
    @Column(name = "cod_clase", length = 20)
    private String codClase;

    @Column(name = "nom_clase", nullable = false, length = 100)
    private String nomClase;

    @Column(name = "cod_familia", length = 20)
    private String codFamilia;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
