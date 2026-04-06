package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cross_dock")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CrossDock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cross_dock")
    private Long idCrossDock;

    @Column(name = "nro_doc_entrada", nullable = false, length = 20)
    private String nroDocEntrada;

    @Column(name = "nro_linea_ent", nullable = false, length = 4)
    private String nroLineaEnt;

    @Column(name = "nro_doc_salida", nullable = false, length = 20)
    private String nroDocSalida;

    @Column(name = "nro_linea_sal", nullable = false, length = 4)
    private String nroLineaSal;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cantidad", precision = 12, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "cod_ubicacion", length = 20)
    private String codUbicacion;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Column(name = "lote", length = 50)
    private String lote;

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Builder.Default
    @Column(name = "fecha_operacion", nullable = false)
    private Instant fechaOperacion = Instant.now();
}
