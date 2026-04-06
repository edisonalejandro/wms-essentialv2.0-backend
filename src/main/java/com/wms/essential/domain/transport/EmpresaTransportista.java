package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "empresa_transportista")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmpresaTransportista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_transportista")
    private Integer codTransportista;

    @Column(name = "nom_transportista", nullable = false, length = 100)
    private String nomTransportista;

    @Column(name = "rut_transportista", length = 20)
    private String rutTransportista;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo", length = 100)
    private String correo;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
