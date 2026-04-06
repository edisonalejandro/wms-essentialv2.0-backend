package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "toma_inventario")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TomaInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_toma")
    private Long idToma;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    /** AB=Abierta, EP=En Proceso, CE=Cerrada, AN=Anulada */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "AB";

    @Column(name = "cod_usuario", nullable = false, length = 20)
    private String codUsuario;

    @Builder.Default
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha_cierre")
    private Instant fechaCierre;
}
