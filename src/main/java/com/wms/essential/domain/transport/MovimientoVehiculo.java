package com.wms.essential.domain.transport;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "movimiento_vehiculo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patente", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_conductor", nullable = false)
    private Conductor conductor;

    @Column(name = "tipo_movimiento", nullable = false, length = 5)
    private String tipoMovimiento; // "ENTRA" | "SALE"

    @Column(name = "viene_cargado", nullable = false)
    private Boolean vieneCargado = false;

    @Column(name = "nro_documento", length = 50)
    private String nroDocumento;

    @Column(name = "cod_portero", nullable = false, length = 20)
    private String codPortero;

    @Column(name = "fec_movimiento", nullable = false)
    private Instant fecMovimiento;

    @Column(name = "observacion", length = 200)
    private String observacion;

    @PrePersist
    void prePersist() {
        if (fecMovimiento == null) fecMovimiento = Instant.now();
    }
}
