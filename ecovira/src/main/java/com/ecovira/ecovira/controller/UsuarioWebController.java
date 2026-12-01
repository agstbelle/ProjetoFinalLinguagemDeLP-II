package com.ecovira.ecovira.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecovira.ecovira.dto.CadastroUsuarioDto;
import com.ecovira.ecovira.dto.LoginDto;
import com.ecovira.ecovira.service.UsuarioService;

// Controller das páginas web: mostra os formulários e chama o mesmo serviço da API.
@Controller
public class UsuarioWebController {

    private final UsuarioService service;

    public UsuarioWebController(UsuarioService service) {
        this.service = service;
    }

    // Mostra o formulário de cadastro.
    @GetMapping("/cadastro")
    public String paginaCadastro() {
        return "cadastro";
    }

    // Recebe o formulário, cadastra e avisa o resultado na próxima página.
    @PostMapping("/cadastro")
    public String cadastrar(
            @RequestParam String nome,
            @RequestParam String usuario,
            @RequestParam String senha,
            RedirectAttributes mensagens) {

        if (nome.isBlank() || usuario.isBlank() || senha.isBlank()) {
            mensagens.addFlashAttribute("erro", "Preencha todos os campos.");
            return "redirect:/cadastro";
        }

        try {
            service.cadastrar(new CadastroUsuarioDto(nome, usuario, senha));
            mensagens.addFlashAttribute("mensagem", "Cadastro realizado! Agora faça login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            mensagens.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cadastro";
        }
    }

    // Mostra o formulário de login.
    @GetMapping("/login")
    public String paginaLogin() {
        return "login";
    }

    // Confere as credenciais e avisa o resultado na próxima página.
    @PostMapping("/login")
    public String login(
            @RequestParam String usuario,
            @RequestParam String senha,
            RedirectAttributes mensagens) {

        if (usuario.isBlank() || senha.isBlank()) {
            mensagens.addFlashAttribute("erro", "Preencha usuário e senha.");
            return "redirect:/login";
        }

        if (service.login(new LoginDto(usuario, senha))) {
            mensagens.addFlashAttribute("mensagem", "Login realizado! Bem-vindo, " + usuario + ".");
            return "redirect:/";
        }

        mensagens.addFlashAttribute("erro", "Usuário ou senha incorretos.");
        return "redirect:/login";
    }
}
