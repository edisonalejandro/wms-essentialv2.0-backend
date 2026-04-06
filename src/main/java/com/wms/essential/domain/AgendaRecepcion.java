package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "agenda_recepcion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AgendaRecepcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "muelle", nullable = false, length = 10)
    private String muelle;

    @Column(name = "cod_proveedor", length = 20)
    private String codProveedor;

    @Column(name = "nom_proveedor_libre", length = 100)
    private String nomProveedorLibre;

    @Column(name = "patente", length = 20)
    private String patente;

    /** OC vinculada cuando el camión llega. */
    @Column(name = "nro_documento", length = 20)
    private String nroDocumento;

    /**
     * PE=Pendiente, CO=Confirmado, AR=Llegó (truck arrived),
     * AT=Atendido (reception complete), CA=Cancelado
     */
    @Builder.Default
    @Column(name = "cod_estado", nullable = false, length = 2)
    private String codEstado = "PE";

    @Column(name = "observacion", length = 300)
    private String observacion;

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
