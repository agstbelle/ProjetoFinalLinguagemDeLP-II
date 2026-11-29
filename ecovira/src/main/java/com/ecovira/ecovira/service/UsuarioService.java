package com.ecovira.ecovira.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecovira.ecovira.dto.CadastroUsuarioDto;
import com.ecovira.ecovira.dto.LoginDto;
import com.ecovira.ecovira.model.Usuario;
import com.ecovira.ecovira.repository.UsuarioRepository;

// Serviço: concentra as regras de cadastro e login. Não conhece HTTP.
@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    // O Spring entrega o repositório pronto no construtor.
    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    // Padroniza e-mail/usuário: sem espaços nas pontas e sempre em minúsculas.
    // Locale.ROOT evita surpresas com configurações de idioma do computador.
    private String normalizarUsuario(String usuario) {
        return usuario.trim().toLowerCase(Locale.ROOT);
    }

    // Cadastra o usuário se o e-mail/usuário ainda não estiver em uso.
    public void cadastrar(CadastroUsuarioDto dados) {
        String usuario = normalizarUsuario(dados.usuario());

        if (repository.findByUsuario(usuario).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse e-mail/usuário.");
        }

        Usuario novoUsuario = new Usuario(dados.nome().trim(), usuario, dados.senha().trim());
        repository.save(novoUsuario);
    }

    // Retorna verdadeiro se o usuário existe e a senha confere.
    public boolean login(LoginDto dados) {
        Optional<Usuario> encontrado = repository.findByUsuario(normalizarUsuario(dados.usuario()));

        if (encontrado.isEmpty()) {
            return false;
        }

        return encontrado.get().getSenha().equals(dados.senha().trim());
    }
}
