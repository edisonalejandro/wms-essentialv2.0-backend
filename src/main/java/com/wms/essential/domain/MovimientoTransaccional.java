package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "movimiento_transaccional")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoTransaccional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "sis_transaccion", nullable = false)
    private Integer sisTransaccion;

    @Column(name = "cod_ubicacion", length = 20)
    private String codUbicacion;

    @Column(name = "cod_ubicacion2", length = 20)
    private String codUbicacion2;

    @Column(name = "cod_producto", length = 30)
    private String codProducto;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Column(name = "nro_documento", length = 20)
    private String nroDocumento;

    @Column(name = "nro_linea", length = 4)
    private String nroLinea;

    @Column(name = "cantidad", precision = 12, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "cantidad2", precision = 12, scale = 3)
    private BigDecimal cantidad2;

    @Column(name = "cod_usuario", nullable = false, length = 20)
    private String codUsuario;

    @Column(name = "cod_maquina", length = 20)
    private String codMaquina;

    @Column(name = "cod_dispositivo", length = 50)
    private String codDispositivo;

    @Column(name = "fecha_transaccion", nullable = false, updatable = false)
    private Instant fechaTransaccion = Instant.now();
}
