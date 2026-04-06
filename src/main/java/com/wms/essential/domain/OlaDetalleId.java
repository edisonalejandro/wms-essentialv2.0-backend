package com.wms.essential.domain;

import java.io.Serializable;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class OlaDetalleId implements Serializable {
    private Long idOla;
    private String nroDocSalida;
}
