package br.com.empregamare.controller;

import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.service.VagaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Paginas da area da equipe (administradores).
// Quem confere e-mail e senha e o Spring Security (ver SecurityConfig):
// aqui mostramos as telas e recebemos os botoes do painel.
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final VagaService vagaService;

    public AdminController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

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

        // Uma lista para cada status
        model.addAttribute("pendentes", vagaService.listarParaEquipe(StatusVaga.PENDENTE));
        model.addAttribute("publicadas", vagaService.listarParaEquipe(StatusVaga.PUBLICADA));
        model.addAttribute("encerradas", vagaService.listarParaEquipe(StatusVaga.ENCERRADA));
        model.addAttribute("rejeitadas", vagaService.listarParaEquipe(StatusVaga.REJEITADA));
        return "admin/painel";
    }

    // ---------- Botoes do painel ----------
    // Cada botao envia um formulario POST. Depois de agir, voltamos para o painel
    // ("redirect") com uma mensagem. Assim, se a pessoa apertar F5, a acao nao se repete.

    @PostMapping("/vagas/{id:\\d+}/aprovar")
    public String aprovar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            Vaga vaga = vagaService.aprovar(id);
            redirect.addFlashAttribute("mensagemSucesso",
                    "Vaga “" + vaga.getTitulo() + "” publicada. Ela já aparece no site.");
        } catch (IllegalArgumentException | IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/vagas/{id:\\d+}/rejeitar")
    public String rejeitar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            Vaga vaga = vagaService.rejeitar(id);
            redirect.addFlashAttribute("mensagemSucesso",
                    "Vaga “" + vaga.getTitulo() + "” recusada. Ela não aparece no site.");
        } catch (IllegalArgumentException | IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/vagas/{id:\\d+}/encerrar")
    public String encerrar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            Vaga vaga = vagaService.encerrar(id);
            redirect.addFlashAttribute("mensagemSucesso",
                    "Vaga “" + vaga.getTitulo() + "” encerrada. Ela saiu da lista do site.");
        } catch (IllegalArgumentException | IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin";
    }
}