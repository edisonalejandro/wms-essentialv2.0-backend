package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_minimo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@IdClass(StockMinimoId.class)
public class StockMinimo {

    @Id
    @Column(name = "cod_producto", length = 30)
    private String codProducto;

    @Id
    @Column(name = "cod_almacen", length = 10)
    private String codAlmacen;

    @Column(name = "cantidad_minima", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadMinima = BigDecimal.ZERO;

    @Column(name = "cantidad_optima", precision = 12, scale = 3)
    private BigDecimal cantidadOptima;
}
