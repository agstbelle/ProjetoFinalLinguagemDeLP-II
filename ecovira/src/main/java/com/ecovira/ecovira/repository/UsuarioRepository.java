package com.ecovira.ecovira.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecovira.ecovira.model.Usuario;

// Repositório: fala com o banco. O Spring cria a implementação automaticamente.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca pelo e-mail/usuário. O nome do método gera a consulta SQL.
    Optional<Usuario> findByUsuario(String usuario);
}
