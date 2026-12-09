package br.com.empregamare.controller;

import br.com.empregamare.dto.VagaEquipeForm;
import br.com.empregamare.entity.Vaga;
import br.com.empregamare.enums.StatusVaga;
import br.com.empregamare.service.AdzunaService;
import br.com.empregamare.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

// Paginas da area da equipe (administradores).
// Quem confere e-mail e senha e o Spring Security (ver SecurityConfig):
// aqui mostramos as telas e recebemos os botoes do painel.
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final VagaService vagaService;
    private final AdzunaService adzunaService;

    public AdminController(VagaService vagaService, AdzunaService adzunaService) {
        this.vagaService = vagaService;
        this.adzunaService = adzunaService;
    }

    // Mostra a tela de login.
    // "erro" e "saiu" chegam pelo endereco: /admin/login?erro ou /admin/login?saiu
    @GetMapping("/login")
    public String login(Authentication authentication,
                        @RequestParam(name = "erro", required = false) String erro,
                        @RequestParam(name = "saiu", required = false) String saiu,
                        @RequestParam(name = "desativado", required = false) String desativado,
                        Model model) {
        // Se a pessoa ja entrou, nao faz sentido mostrar o login de novo
        if (authentication != null) {
            return "redirect:/admin";
        }

        boolean deuErro = (erro != null);
        model.addAttribute("erroLogin", deuErro);
        model.addAttribute("saiu", saiu != null);
        // Chega aqui quando alguem da equipe desativou o acesso desta pessoa (AdminAtivoInterceptor)
        model.addAttribute("desativado", desativado != null);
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

        // true = as chaves do Adzuna existem (o painel mostra o formulario de busca)
        model.addAttribute("adzunaConfigurado", adzunaService.estaConfigurado());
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

    // ---------- Importar vagas do Adzuna ----------
    // So acontece quando a equipe clica no botao. As vagas entram como PENDENTE.
    @PostMapping("/importar-adzuna")
    public String importarAdzuna(@RequestParam(name = "oQue", required = false) String oQue,
                                 @RequestParam(name = "onde", required = false) String onde,
                                 RedirectAttributes redirect) {
        try {
            AdzunaService.Resultado resultado = adzunaService.importar(oQue, onde);
            redirect.addFlashAttribute("mensagemSucesso", resultado.mensagem());
        } catch (IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin";
    }

    // ---------- Cadastrar e editar vaga ----------
    // Os dois usam a mesma pagina (admin/vaga-form.html), o mesmo formulario (VagaEquipeForm)
    // e as mesmas regras de validacao do formulario da empresa.

    // Mostra o formulario vazio para cadastrar
    @GetMapping("/vagas/nova")
    public String novaVaga(Model model) {
        prepararFormulario(model, new VagaEquipeForm(), null, Map.of());
        return "admin/vaga-form";
    }

    // Recebe o cadastro
    @PostMapping("/vagas/nova")
    public String cadastrar(@Valid @ModelAttribute("form") VagaEquipeForm form,
                            BindingResult resultado,
                            Model model,
                            RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            prepararFormulario(model, form, null, AjudaFormulario.montarErros(resultado));
            return "admin/vaga-form";
        }

        Vaga vaga = vagaService.cadastrarManual(form);
        redirect.addFlashAttribute("mensagemSucesso",
                "Vaga “" + vaga.getTitulo() + "” cadastrada. Ela está em “Aguardando análise”: confira e clique em “Aprovar e publicar”.");
        return "redirect:/admin";
    }

    // Mostra o formulario de edicao, ja preenchido com os dados da vaga
    @GetMapping("/vagas/{id:\\d+}/editar")
    public String editarVaga(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        try {
            Vaga vaga = vagaService.buscarParaEditar(id);
            prepararFormulario(model, VagaEquipeForm.de(vaga), vaga, Map.of());
            return "admin/vaga-form";
        } catch (IllegalArgumentException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
            return "redirect:/admin";
        }
    }

    // Recebe a edicao
    @PostMapping("/vagas/{id:\\d+}/editar")
    public String salvarEdicao(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("form") VagaEquipeForm form,
                               BindingResult resultado,
                               Model model,
                               RedirectAttributes redirect) {
        try {
            if (resultado.hasErrors()) {
                // Busca a vaga de novo so para mostrar o quadro "Sobre esta vaga"
                Vaga vaga = vagaService.buscarParaEditar(id);
                prepararFormulario(model, form, vaga, AjudaFormulario.montarErros(resultado));
                return "admin/vaga-form";
            }

            Vaga vaga = vagaService.editar(id, form);
            redirect.addFlashAttribute("mensagemSucesso",
                    "Alterações salvas na vaga “" + vaga.getTitulo() + "”.");
        } catch (IllegalArgumentException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin";
    }

    // Coloca no Model tudo o que a pagina admin/vaga-form.html precisa.
    // vaga == null: cadastrar.  vaga preenchida: editar.
    private void prepararFormulario(Model model, VagaEquipeForm form, Vaga vaga, Map<String, String> erros) {
        AjudaFormulario.adicionarOpcoes(model);
        model.addAttribute("form", form);
        model.addAttribute("vaga", vaga);
        model.addAttribute("erros", erros);

        String titulo = (vaga == null) ? "Cadastrar vaga" : "Editar vaga";
        model.addAttribute("acao", (vaga == null) ? "/admin/vagas/nova" : "/admin/vagas/" + vaga.getId() + "/editar");
        model.addAttribute("tituloPagina", (erros.isEmpty() ? "" : "Erro no envio – ")
                + titulo + " – Painel da equipe – Emprega Maré");
    }
}
