package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categoria_vehiculo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoriaVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_categoria_vehiculo")
    private Integer codCategoriaVehiculo;

    @Column(name = "nom_categoria_vehiculo", nullable = false, length = 50)
    private String nomCategoriaVehiculo;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
