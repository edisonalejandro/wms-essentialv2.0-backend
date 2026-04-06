package com.wms.essential.config;

import com.wms.essential.auth.JwtService;
import com.wms.essential.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String codUsuario = jwtService.extractUsername(token);
        var claims = jwtService.extractClaims(token);
        String tipoAcceso = (String) claims.get("tipoAcceso");
        String codAlmacen = (String) claims.get("codAlmacen");

        var auth = new UsernamePasswordAuthenticationToken(
                codUsuario,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + tipoAcceso))
        );
        auth.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Exponer como request attributes para uso en controllers
        request.setAttribute("codUsuario", codUsuario);
        request.setAttribute("codAlmacen", codAlmacen);

        filterChain.doFilter(request, response);
    }
}
