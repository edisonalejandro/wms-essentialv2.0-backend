package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {

    @Id
    @Column(name = "cod_usuario", length = 20)
    private String codUsuario;

    @Column(name = "nom_usuario", nullable = false, length = 100)
    private String nomUsuario;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "cod_almacen", nullable = false, length = 10)
    private String codAlmacen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cod_perfil", nullable = false)
    private Perfil perfil;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion = Instant.now();

    @Column(name = "ultimo_acceso")
    private Instant ultimoAcceso;
}
