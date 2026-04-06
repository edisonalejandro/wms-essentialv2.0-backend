package com.wms.essential.domain;

import java.io.Serializable;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class ParametroId implements Serializable {
    private String codParametro;
    private String codAlmacen;
}
