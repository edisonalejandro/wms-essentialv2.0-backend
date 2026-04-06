package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "codigo_barra")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CodigoBarra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_codigo_barra")
    private Long idCodigoBarra;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "codigo", nullable = false, length = 100)
    private String codigo;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo = "EAN13";

    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal = false;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
