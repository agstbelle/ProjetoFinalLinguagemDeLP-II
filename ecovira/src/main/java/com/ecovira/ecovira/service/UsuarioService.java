package com.ecovira.ecovira.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecovira.ecovira.dto.CadastroUsuarioDto;
import com.ecovira.ecovira.dto.LoginDto;
import com.ecovira.ecovira.model.Pessoa;
import com.ecovira.ecovira.repository.PessoaRepository;

// Serviço: concentra as regras de cadastro e login. Não conhece HTTP.
@Service
public class UsuarioService {

    private final PessoaRepository repository;

    // O Spring entrega o repositório pronto no construtor.
    public UsuarioService(PessoaRepository repository) {
        this.repository = repository;
    }

    // Padroniza e-mail/usuário: sem espaços nas pontas e sempre em minúsculas.
    // Locale.ROOT evita surpresas com configurações de idioma do computador.
    private String normalizarUsuario(String usuario) {
        return usuario.trim().toLowerCase(Locale.ROOT);
    }

    // Cadastra o usuário se o e-mail/usuário ainda não estiver em uso.
    public void cadastrar(CadastroUsuarioDto dados) {
        String email = normalizarUsuario(dados.usuario());

        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse e-mail/usuário.");
        }

        Pessoa novaPessoa = new Pessoa(dados.nome().trim(), email, dados.senha().trim());
        repository.save(novaPessoa);
    }

    // Retorna verdadeiro se o usuário existe e a senha confere.
    public boolean login(LoginDto dados) {
        Optional<Pessoa> encontrada = repository.findByEmail(normalizarUsuario(dados.usuario()));

        if (encontrada.isEmpty()) {
            return false;
        }

        return encontrada.get().getSenha().equals(dados.senha().trim());
    }
}
