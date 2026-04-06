package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehiculo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehiculo {

    @Id
    @Column(name = "patente", length = 20)
    private String patente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_tipo_vehiculo", nullable = false)
    private TipoVehiculo tipoVehiculo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_categoria", nullable = false)
    private CategoriaVehiculo categoriaVehiculo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_transportista", nullable = false)
    private EmpresaTransportista empresaTransportista;

    @Column(name = "anno")
    private Integer anno;

    @Column(name = "marca", length = 50)
    private String marca;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
