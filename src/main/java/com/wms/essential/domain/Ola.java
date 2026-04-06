package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "ola")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ola")
    private Long idOla;

    @Column(name = "nro_ola", nullable = false, unique = true, length = 20)
    private String nroOla;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    /** PE=Pendiente, EP=En Proceso, PK=Completo Picking, CE=Cerrado */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "PE";

    @Column(name = "tipo_ola", length = 10)
    private String tipoOla;

    @Column(name = "prioridad")
    private Integer prioridad;

    @Column(name = "cod_operador", length = 20)
    private String codOperador;

    @Column(name = "fecha_inicio")
    private Instant fechaInicio;

    @Column(name = "fecha_fin")
    private Instant fechaFin;

    @Column(name = "cod_usuario_creador", length = 20)
    private String codUsuarioCreador;

    @Builder.Default
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
