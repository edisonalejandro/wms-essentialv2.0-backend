package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "documento_salida")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentoSalida {

    @Id
    @Column(name = "nro_documento", length = 20)
    private String nroDocumento;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    /** NO=Normal, EX=Express, TR=Traspaso, DV=Devolución, VV=Venta Verde */
    @Column(name = "tipo_documento", nullable = false, length = 5)
    private String tipoDocumento;

    @Column(name = "cod_cliente", length = 20)
    private String codCliente;

    @Column(name = "fecha_emision", nullable = false)
    private java.time.LocalDate fechaEmision;

    @Column(name = "fecha_despacho")
    private Instant fechaDespacho;

    @Column(name = "nro_guia", length = 50)
    private String nroGuia;

    /** PE/LI/EP/PC/EE/EM/ED/DE/CE */
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "PE";

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "cod_transportista")
    private Integer codTransportista;

    @Column(name = "patente_vehiculo", length = 20)
    private String patenteVehiculo;
}
