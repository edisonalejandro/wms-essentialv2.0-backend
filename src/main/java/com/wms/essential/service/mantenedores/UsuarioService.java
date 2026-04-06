package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Perfil;
import com.wms.essential.domain.Usuario;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.PerfilRepository;
import com.wms.essential.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarPorAlmacen(String codAlmacen) {
        return usuarioRepository.findByCodAlmacenAndCodEstado(codAlmacen, "A");
    }

    public Usuario obtener(String codUsuario) {
        return usuarioRepository.findById(codUsuario)
                .orElseThrow(() -> WmsException.notFound("Usuario", codUsuario));
    }

    @Transactional
    public Usuario crear(String codAlmacen, CrearUsuarioRequest req) {
        if (usuarioRepository.existsById(req.codUsuario()))
            throw WmsException.conflict("Ya existe usuario: " + req.codUsuario());
        Perfil perfil = perfilRepository.findById(req.codPerfil())
                .orElseThrow(() -> WmsException.notFound("Perfil", req.codPerfil()));
        Usuario u = Usuario.builder()
                .codUsuario(req.codUsuario())
                .nomUsuario(req.nomUsuario())
                .passwordHash(passwordEncoder.encode(req.password()))
                .codAlmacen(codAlmacen)
                .perfil(perfil)
                .codEstado("A")
                .build();
        return usuarioRepository.save(u);
    }

    @Transactional
    public void cambiarClave(String codUsuario, String nuevaClave) {
        Usuario u = obtener(codUsuario);
        u.setPasswordHash(passwordEncoder.encode(nuevaClave));
        usuarioRepository.save(u);
    }

    @Transactional
    public void cambiarClavePropia(String codUsuario, String claveActual, String nuevaClave) {
        Usuario u = obtener(codUsuario);
        if (!passwordEncoder.matches(claveActual, u.getPasswordHash())) {
            throw WmsException.conflict("La contraseña actual es incorrecta");
        }
        u.setPasswordHash(passwordEncoder.encode(nuevaClave));
        usuarioRepository.save(u);
    }

    @Transactional
    public void desactivar(String codUsuario) {
        Usuario u = obtener(codUsuario);
        u.setCodEstado("I");
        usuarioRepository.save(u);
    }

    public record CrearUsuarioRequest(String codUsuario, String nomUsuario, String password, String codPerfil) {}
}
