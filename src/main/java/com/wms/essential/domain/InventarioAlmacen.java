package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "inventario_almacen")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventarioAlmacen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    private Long idInventario;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_ubicacion", nullable = false, length = 20)
    private String codUbicacion;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    /** Número de lote del producto (capturado en recepción). */
    @Column(name = "lote", length = 50)
    private String lote;

    /** Fecha de vencimiento del lote — activa lógica FEFO en picking. */
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "cantidad_disponible", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadDisponible = BigDecimal.ZERO;

    /** Cantidad comprometida por DetallePicking pendientes (no pickeados aún). */
    @Builder.Default
    @Column(name = "cantidad_reservada", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadReservada = BigDecimal.ZERO;

    /** D=Disponible, N=No Disponible, R=Retenido */
    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "D";

    @Column(name = "fecha_ingreso", nullable = false, updatable = false)
    private Instant fechaIngreso = Instant.now();

    @Column(name = "fecha_modificacion", nullable = false)
    private Instant fechaModificacion = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = Instant.now();
    }
}
