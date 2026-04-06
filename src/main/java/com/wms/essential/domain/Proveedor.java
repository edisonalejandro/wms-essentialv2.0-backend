package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "proveedor")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Proveedor {

    @Id
    @Column(name = "cod_proveedor", length = 20)
    private String codProveedor;

    @Column(name = "nom_proveedor", nullable = false, length = 100)
    private String nomProveedor;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
