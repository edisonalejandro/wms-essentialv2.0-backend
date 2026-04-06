package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "serie_articulo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SerieArticulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_serie")
    private Long idSerie;

    @Column(name = "nro_serie", nullable = false, length = 50)
    private String nroSerie;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @Column(name = "cod_producto", nullable = false, length = 30)
    private String codProducto;

    @Column(name = "cod_ubicacion", length = 20)
    private String codUbicacion;

    @Column(name = "cod_lpn", length = 30)
    private String codLpn;

    @Column(name = "nro_documento", length = 20)
    private String nroDocumento;

    @Column(name = "cod_estado", nullable = false, length = 2)
    private String codEstado = "DI";

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Column(name = "observaciones", length = 200)
    private String observaciones;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso = LocalDate.now();

    @Column(name = "fecha_egreso")
    private LocalDate fechaEgreso;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
