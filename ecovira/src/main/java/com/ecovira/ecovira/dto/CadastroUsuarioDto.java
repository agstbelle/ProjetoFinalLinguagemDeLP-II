package com.ecovira.ecovira.dto;

import jakarta.validation.constraints.NotBlank;

// Dados recebidos no cadastro de um usuário.
public record CadastroUsuarioDto(
        @NotBlank String nome,
        @NotBlank String usuario,
        @NotBlank String senha) {
}
