package com.wms.essential.domain;

import java.io.Serializable;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class DetalleEntradaId implements Serializable {
    private String nroDocumento;
    private String nroLinea;
}
