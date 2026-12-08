package br.com.empregamare.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Paginas da area da equipe (administradores).
// Quem confere e-mail e senha e o Spring Security (ver SecurityConfig):
// aqui so mostramos as telas.
@Controller
@RequestMapping("/admin")
public class AdminController {

    // Mostra a tela de login.
    // "erro" e "saiu" chegam pelo endereco: /admin/login?erro ou /admin/login?saiu
    @GetMapping("/login")
    public String login(Authentication authentication,
                        @RequestParam(name = "erro", required = false) String erro,
                        @RequestParam(name = "saiu", required = false) String saiu,
                        Model model) {
        // Se a pessoa ja entrou, nao faz sentido mostrar o login de novo
        if (authentication != null) {
            return "redirect:/admin";
        }

        boolean deuErro = (erro != null);
        model.addAttribute("erroLogin", deuErro);
        model.addAttribute("saiu", saiu != null);
        // O titulo da aba muda quando ha erro, para o leitor de tela anunciar logo
        model.addAttribute("tituloPagina", deuErro
                ? "Erro ao entrar – Emprega Maré"
                : "Entrar na área da equipe – Emprega Maré");
        return "admin/login";
    }

    // Painel da equipe (so abre depois do login)
    @GetMapping
    public String painel(Authentication authentication, Model model) {
        // getName() devolve o "nome de usuario", que no nosso caso e o e-mail
        model.addAttribute("emailAdmin", authentication.getName());
        return "admin/painel";
    }
}