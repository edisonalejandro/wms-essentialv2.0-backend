package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipo_vehiculo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TipoVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_tipo_vehiculo")
    private Integer codTipoVehiculo;

    @Column(name = "nom_tipo_vehiculo", nullable = false, length = 50)
    private String nomTipoVehiculo;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
