package com.ecovira.ecovira.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.ecovira.ecovira.dto.CadastroUsuarioDto;
import com.ecovira.ecovira.dto.LoginDto;
import com.ecovira.ecovira.repository.UsuarioRepository;

// Testa as regras de cadastro/login com um banco H2 isolado (cada teste é desfeito no fim).
@DataJpaTest
@Import(UsuarioService.class)
class UsuarioServiceTest {

    @Autowired
    private UsuarioService service;

    @Autowired
    private UsuarioRepository repository;

    @Test
    void loginDeveIgnorarEspacosEMaiusculasNoUsuario() {
        service.cadastrar(new CadastroUsuarioDto("Ana", " ana@exemplo.com ", "senha123"));
        repository.flush();

        boolean resultado = service.login(new LoginDto("  ANA@EXEMPLO.COM  ", "senha123"));

        assertThat(resultado).isTrue();
    }

    @Test
    void cadastroNaoDeveRepetirUsuarioQueDiferSoPorMaiusculasOuEspacos() {
        service.cadastrar(new CadastroUsuarioDto("Ana", "ana@exemplo.com", "senha123"));
        repository.flush();

        CadastroUsuarioDto repetido = new CadastroUsuarioDto("Outra", " ANA@exemplo.com ", "outrasenha");

        assertThatThrownBy(() -> service.cadastrar(repetido))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
