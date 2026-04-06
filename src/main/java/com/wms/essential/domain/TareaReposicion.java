package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tarea_reposicion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TareaReposicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarea")
    private Long idTarea;

    @Column(name = "nro_tarea", nullable = false, unique = true, length = 20)
    private String nroTarea;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    /** Ubicación de picking destino (tipo PP o SM) que necesita reposición */
    @Column(name = "cod_ubicacion_destino", nullable = false, length = 20)
    private String codUbicacionDestino;

    /** Ubicación bulk de origen (SS/RR); se determina al asignar/ejecutar */
    @Column(name = "cod_ubicacion_origen", length = 20)
    private String codUbicacionOrigen;

    @Column(name = "cod_lpn_origen", length = 30)
    private String codLpnOrigen;

    @Column(name = "cantidad_solicitada", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadSolicitada;

    @Column(name = "cantidad_repuesta", precision = 12, scale = 3)
    private BigDecimal cantidadRepuesta = BigDecimal.ZERO;

    /** PE=Pendiente, AS=Asignada, RC=Completada, AN=Anulada */
    @Column(name = "cod_estado", nullable = false, length = 2)
    private String codEstado = "PE";

    @Column(name = "cod_usuario_genera", nullable = false, length = 20)
    private String codUsuarioGenera;

    @Column(name = "cod_usuario_ejecuta", length = 20)
    private String codUsuarioEjecuta;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha_ejecucion")
    private Instant fechaEjecucion;
}
