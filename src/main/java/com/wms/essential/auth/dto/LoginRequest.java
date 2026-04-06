package com.wms.essential.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String codUsuario,
        @NotBlank String password
) {}
