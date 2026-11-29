package com.ecovira.ecovira.dto;

import jakarta.validation.constraints.NotBlank;

// Dados recebidos no login.
public record LoginDto(
        @NotBlank String usuario,
        @NotBlank String senha) {
}
