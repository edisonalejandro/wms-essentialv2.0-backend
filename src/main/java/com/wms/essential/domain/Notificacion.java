package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "notificacion")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Notificacion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    /** RC = Recepción completa, PK = Pedido listo despacho, STOCK = Stock mínimo */
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "mensaje", nullable = false, length = 500)
    private String mensaje;

    @Column(name = "nro_documento", length = 30)
    private String nroDocumento;

    @Column(name = "leida", nullable = false)
    @Builder.Default
    private Boolean leida = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
