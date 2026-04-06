package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ola_detalle")
@IdClass(OlaDetalleId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OlaDetalle {

    @Id
    @Column(name = "id_ola", nullable = false)
    private Long idOla;

    @Id
    @Column(name = "nro_doc_salida", nullable = false, length = 20)
    private String nroDocSalida;
}
