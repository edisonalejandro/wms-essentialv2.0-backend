package com.wms.essential.domain;

import java.io.Serializable;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class StockMinimoId implements Serializable {
    private String codProducto;
    private String codAlmacen;
}
