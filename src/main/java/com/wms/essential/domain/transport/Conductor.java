package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "conductor")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Conductor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_conductor")
    private Integer codConductor;

    @Column(name = "nom_conductor", nullable = false, length = 100)
    private String nomConductor;

    @Column(name = "rut_conductor", length = 20)
    private String rutConductor;

    @Column(name = "licencia", length = 20)
    private String licencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cod_transportista")
    private EmpresaTransportista empresaTransportista;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
