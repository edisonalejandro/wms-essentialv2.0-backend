package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "devolucion_cliente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DevolucionCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devolucion_cliente")
    private Long idDevolucionCliente;

    @Column(name = "nro_devolucion", nullable = false, unique = true, length = 20)
    private String nroDevolucion;

    @Column(name = "nro_doc_salida", length = 20)
    private String nroDocSalida;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "lote", length = 50)
    private String lote;

    @Column(name = "cantidad_esperada", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadEsperada;

    @Column(name = "cantidad_buena", precision = 12, scale = 3)
    private BigDecimal cantidadBuena = BigDecimal.ZERO;

    @Column(name = "cantidad_danada", precision = 12, scale = 3)
    private BigDecimal cantidadDanada = BigDecimal.ZERO;

    @Column(name = "cantidad_destruir", precision = 12, scale = 3)
    private BigDecimal cantidadDestruir = BigDecimal.ZERO;

    @Column(name = "cod_ubicacion_destino", length = 20)
    private String codUbicacionDestino;

    @Column(name = "cod_ubicacion_cuarentena", length = 20)
    private String codUbicacionCuarentena;

    @Column(name = "motivo", nullable = false, length = 200)
    private String motivo;

    @Column(name = "observaciones")
    private String observaciones;

    /** PE=Pendiente, RC=Recibido, AN=Anulado */
    @Column(name = "cod_estado", nullable = false, length = 2)
    private String codEstado = "PE";

    @Column(name = "cod_usuario_registro", nullable = false, length = 20)
    private String codUsuarioRegistro;

    @Column(name = "cod_usuario_recepcion", length = 20)
    private String codUsuarioRecepcion;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion = LocalDate.now();

    @Column(name = "fecha_recepcion")
    private Instant fechaRecepcion;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
