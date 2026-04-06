package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parametro")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@IdClass(ParametroId.class)
public class Parametro {

    @Id
    @Column(name = "cod_parametro", length = 50)
    private String codParametro;

    @Id
    @Column(name = "cod_almacen", length = 10)
    private String codAlmacen;

    @Column(name = "valor", nullable = false, length = 200)
    private String valor;

    @Column(name = "descripcion", length = 200)
    private String descripcion;
}
