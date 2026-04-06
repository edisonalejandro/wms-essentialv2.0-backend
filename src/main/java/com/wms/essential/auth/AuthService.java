package com.wms.essential.auth;

import com.wms.essential.auth.dto.LoginRequest;
import com.wms.essential.auth.dto.LoginResponse;
import com.wms.essential.auth.dto.RefreshRequest;
import com.wms.essential.domain.Usuario;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findById(request.codUsuario())
                .filter(u -> "A".equals(u.getCodEstado()))
                .orElseThrow(() -> new WmsException("UNAUTHORIZED", "Credenciales inválidas", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new WmsException("UNAUTHORIZED", "Credenciales inválidas", HttpStatus.UNAUTHORIZED);
        }

        return buildResponse(usuario);
    }

    public LoginResponse refresh(RefreshRequest request) {
        if (!jwtService.isTokenValid(request.refreshToken())) {
            throw new WmsException("UNAUTHORIZED", "Refresh token inválido o expirado", HttpStatus.UNAUTHORIZED);
        }
        String codUsuario = jwtService.extractUsername(request.refreshToken());
        Usuario usuario = usuarioRepository.findById(codUsuario)
                .orElseThrow(() -> new WmsException("NOT_FOUND", "Usuario no encontrado", HttpStatus.NOT_FOUND));

        return buildResponse(usuario);
    }

    private LoginResponse buildResponse(Usuario usuario) {
        Map<String, Object> claims = Map.of(
                "codAlmacen", usuario.getCodAlmacen(),
                "tipoAcceso", usuario.getPerfil().getTipoAcceso()
        );
        String token = jwtService.generateToken(usuario.getCodUsuario(), claims);
        String refreshToken = jwtService.generateRefreshToken(usuario.getCodUsuario());

        return new LoginResponse(
                token,
                refreshToken,
                jwtService.getExpirationMs() / 1000,
                new LoginResponse.UsuarioInfo(
                        usuario.getCodUsuario(),
                        usuario.getNomUsuario(),
                        usuario.getCodAlmacen(),
                        usuario.getPerfil().getTipoAcceso()
                )
        );
    }
}
