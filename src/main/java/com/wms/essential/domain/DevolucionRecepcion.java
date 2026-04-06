package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "devolucion_recepcion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DevolucionRecepcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devolucion")
    private Long idDevolucion;

    @Column(name = "nro_devolucion", nullable = false, unique = true, length = 20)
    private String nroDevolucion;

    @Column(name = "nro_documento_rc", nullable = false, length = 20)
    private String nroDocumentoRc;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cod_ubicacion", length = 20)
    private String codUbicacion;

    @Column(name = "cantidad", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "motivo", nullable = false, length = 200)
    private String motivo;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "P";

    @Column(name = "cod_usuario", nullable = false, length = 20)
    private String codUsuario;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion = LocalDate.now();

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
