package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cliente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cliente {

    @Id
    @Column(name = "cod_cliente", length = 20)
    private String codCliente;

    @Column(name = "nom_cliente", nullable = false, length = 100)
    private String nomCliente;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
