package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "lpn")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Lpn {

    @Id
    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_ubicacion", nullable = false, length = 20)
    private String codUbicacion;

    /** S=Single item, M=Multi item */
    @Column(name = "tipo_lpn", nullable = false, length = 1)
    private String tipoLpn;

    /** D=Disponible, N=No Disponible, R=Retenido */
    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "D";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha_modificacion", nullable = false)
    private Instant fechaModificacion = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = Instant.now();
    }
}
