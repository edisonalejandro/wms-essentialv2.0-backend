package com.wms.essential.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "perfil")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Perfil {

    @Id
    @Column(name = "cod_perfil", length = 10)
    private String codPerfil;

    @Column(name = "nom_perfil", nullable = false, length = 50)
    private String nomPerfil;

    @Column(name = "tipo_acceso", nullable = false, length = 5)
    private String tipoAcceso;

    @Column(name = "cod_estado", nullable = false, length = 1)
    private String codEstado = "A";
}
