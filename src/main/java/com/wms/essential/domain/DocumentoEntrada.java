package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "documento_entrada")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentoEntrada {

    @Id
    @Column(name = "nro_documento", length = 20)
    private String nroDocumento;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    /** CO=Compra, DE=Devolución, TR=Traspaso */
    @Column(name = "tipo_documento", nullable = false, length = 5)
    private String tipoDocumento;

    @Column(name = "cod_proveedor", length = 20)
    private String codProveedor;

    @Column(name = "nro_doc_origen", length = 20)
    private String nroDocOrigen;

    @Column(name = "fecha_emision", nullable = false)
    private java.time.LocalDate fechaEmision;

    @Column(name = "fecha_recepcion")
    private Instant fechaRecepcion;

    /** PE=Pendiente, ER=En Recepción, RC=Recibido Completo, CE=Cerrado */
    @Column(name = "cod_estado", nullable = false, length = 5)
    private String codEstado = "PE";

    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();
}
