package com.wms.essential.repository;

import com.wms.essential.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    List<Usuario> findByCodAlmacenAndCodEstado(String codAlmacen, String codEstado);
}
