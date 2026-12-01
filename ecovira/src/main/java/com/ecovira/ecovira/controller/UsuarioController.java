package com.ecovira.ecovira.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecovira.ecovira.dto.CadastroUsuarioDto;
import com.ecovira.ecovira.dto.LoginDto;
import com.ecovira.ecovira.service.UsuarioService;

import jakarta.validation.Valid;

// Controller: recebe as requisições e devolve as respostas HTTP.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // POST /api/usuarios/cadastro
    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastrar(@Valid @RequestBody CadastroUsuarioDto dados) {
        try {
            service.cadastrar(dados);
            return ResponseEntity.status(HttpStatus.CREATED).body("Usuário cadastrado com sucesso.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Já existe um usuário com esse e-mail/usuário.");
        }
    }

    // POST /api/usuarios/login
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginDto dados) {
        if (service.login(dados)) {
            return ResponseEntity.ok("Login realizado com sucesso.");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha incorretos.");
    }

    // Campos obrigatórios vazios viram 400 com uma mensagem simples.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> camposObrigatorios(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body("Preencha todos os campos obrigatórios.");
    }
}
