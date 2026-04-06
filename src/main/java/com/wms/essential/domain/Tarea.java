package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "tarea")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarea")
    private Long idTarea;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_tarea", nullable = false, length = 5)
    private String codTarea;

    @Column(name = "nro_referencia", length = 20)
    private String nroReferencia;

    @Column(name = "prioridad", nullable = false)
    private Integer prioridad = 5;

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    /** N=Nueva, A=Asignada, C=Completada, SN=Sin Stock */
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "N";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha_asignacion")
    private Instant fechaAsignacion;

    @Column(name = "fecha_completado")
    private Instant fechaCompletado;
}
