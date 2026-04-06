package com.wms.essential.auth.dto;

public record LoginResponse(
        String token,
        String refreshToken,
        long expiresIn,
        UsuarioInfo usuario
) {
    public record UsuarioInfo(
            String codUsuario,
            String nomUsuario,
            String codAlmacen,
            String tipoAcceso
    ) {}
}
