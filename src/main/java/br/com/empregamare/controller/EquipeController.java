package br.com.empregamare.controller;

import br.com.empregamare.dto.NovaSenhaForm;
import br.com.empregamare.dto.NovoAdminForm;
import br.com.empregamare.dto.TrocaSenhaForm;
import br.com.empregamare.entity.Administrador;
import br.com.empregamare.service.AdministradorService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Paginas da EQUIPE (dentro da area /admin, so para quem entrou):
//  - /admin/equipe ............... ver a equipe e adicionar pessoas
//  - /admin/equipe/{id}/senha .... definir uma senha provisoria para outra pessoa
//  - /admin/equipe/{id}/desativar e /reativar
//  - /admin/minha-senha .......... trocar a propria senha
// O SecurityConfig ja exige login em tudo que comeca com /admin.
@Controller
@RequestMapping("/admin")
public class EquipeController {

    // Ordem dos campos na tela (o resumo de erros segue esta ordem)
    private static final List<String> ORDEM_CAMPOS = List.of("email", "senhaAtual", "novaSenha", "confirmacao");

    private final AdministradorService administradorService;

    public EquipeController(AdministradorService administradorService) {
        this.administradorService = administradorService;
    }

    // ================= Equipe =================

    @GetMapping("/equipe")
    public String equipe(Authentication authentication, Model model) {
        prepararEquipe(model, authentication, new NovoAdminForm(), Map.of());
        return "admin/equipe";
    }

    @PostMapping("/equipe/adicionar")
    public String adicionar(@Valid @ModelAttribute("form") NovoAdminForm form,
                            BindingResult resultado,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirect) {
        conferirNovaSenha(form, resultado);
        if (!resultado.hasFieldErrors("email") && administradorService.emailJaExiste(form.getEmail())) {
            resultado.rejectValue("email", "duplicado", "Já existe uma pessoa na equipe com esse e-mail.");
        }
        if (resultado.hasErrors()) {
            prepararEquipe(model, authentication, form, montarErros(resultado));
            return "admin/equipe";
        }

        Administrador novo = administradorService.adicionar(form.getEmail(), form.getNovaSenha());
        redirect.addFlashAttribute("mensagemSucesso", novo.getEmail()
                + " agora faz parte da equipe. Envie a senha provisória para essa pessoa por um canal seguro e peça para ela trocar a senha no primeiro acesso.");
        return "redirect:/admin/equipe";
    }

    @PostMapping("/equipe/{id:\\d+}/desativar")
    public String desativar(@PathVariable("id") Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            Administrador admin = administradorService.desativar(id, authentication.getName());
            redirect.addFlashAttribute("mensagemSucesso", "O acesso de " + admin.getEmail() + " foi desativado.");
        } catch (IllegalArgumentException | IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin/equipe";
    }

    @PostMapping("/equipe/{id:\\d+}/reativar")
    public String reativar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            Administrador admin = administradorService.reativar(id);
            redirect.addFlashAttribute("mensagemSucesso", "O acesso de " + admin.getEmail() + " foi reativado.");
        } catch (IllegalArgumentException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin/equipe";
    }

    // ================= Redefinir a senha de outra pessoa =================

    @GetMapping("/equipe/{id:\\d+}/senha")
    public String redefinirSenhaForm(@PathVariable("id") Long id, Authentication authentication,
                                     Model model, RedirectAttributes redirect) {
        try {
            Administrador pessoa = administradorService.buscar(id);
            if (pessoa.getEmail().equals(AdministradorService.normalizarEmail(authentication.getName()))) {
                return "redirect:/admin/minha-senha"; // a propria senha tem pagina propria
            }
            prepararSenha(model, new NovaSenhaForm(), pessoa, Map.of());
            return "admin/senha";
        } catch (IllegalArgumentException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
            return "redirect:/admin/equipe";
        }
    }

    @PostMapping("/equipe/{id:\\d+}/senha")
    public String redefinirSenha(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("form") NovaSenhaForm form,
                                 BindingResult resultado,
                                 Authentication authentication,
                                 Model model,
                                 RedirectAttributes redirect) {
        try {
            Administrador pessoa = administradorService.buscar(id);
            conferirNovaSenha(form, resultado);
            if (resultado.hasErrors()) {
                prepararSenha(model, form, pessoa, montarErros(resultado));
                return "admin/senha";
            }
            administradorService.redefinirSenha(id, form.getNovaSenha(), authentication.getName());
            redirect.addFlashAttribute("mensagemSucesso", "Nova senha provisória definida para " + pessoa.getEmail()
                    + ". Envie a senha para essa pessoa por um canal seguro e peça para ela trocar no próximo acesso.");
        } catch (IllegalArgumentException | IllegalStateException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:/admin/equipe";
    }

    // ================= Trocar a propria senha =================

    @GetMapping("/minha-senha")
    public String minhaSenhaForm(Model model) {
        prepararSenha(model, new TrocaSenhaForm(), null, Map.of());
        return "admin/senha";
    }

    @PostMapping("/minha-senha")
    public String trocarMinhaSenha(@Valid @ModelAttribute("form") TrocaSenhaForm form,
                                   BindingResult resultado,
                                   Authentication authentication,
                                   Model model,
                                   RedirectAttributes redirect) {
        if (!resultado.hasFieldErrors("senhaAtual")
                && !administradorService.senhaConfere(authentication.getName(), form.getSenhaAtual())) {
            resultado.rejectValue("senhaAtual", "errada", "A senha atual está errada.");
        }
        conferirNovaSenha(form, resultado);
        if (!resultado.hasFieldErrors("novaSenha") && form.getNovaSenha().equals(form.getSenhaAtual())) {
            resultado.rejectValue("novaSenha", "igual", "A nova senha precisa ser diferente da atual.");
        }
        if (resultado.hasErrors()) {
            prepararSenha(model, form, null, montarErros(resultado));
            return "admin/senha";
        }

        administradorService.trocarPropriaSenha(authentication.getName(), form.getNovaSenha());
        redirect.addFlashAttribute("mensagemSucesso", "Sua senha foi trocada. Use a nova senha no próximo acesso.");
        return "redirect:/admin";
    }

    // ================= Ajudantes =================

    // Regras extras da nova senha, que as anotacoes (@NotBlank, @Size) nao cobrem
    private void conferirNovaSenha(NovaSenhaForm form, BindingResult resultado) {
        String nova = form.getNovaSenha();
        if (!resultado.hasFieldErrors("novaSenha") && nova != null
                && nova.getBytes(StandardCharsets.UTF_8).length > 72) {
            // O BCrypt so usa os primeiros 72 bytes. Letras com acento e simbolos ocupam mais de 1 byte.
            resultado.rejectValue("novaSenha", "grande", "A senha ficou grande demais. Use uma senha mais curta ou com menos acentos e símbolos.");
        }
        if (!resultado.hasFieldErrors("confirmacao") && nova != null && !nova.equals(form.getConfirmacao())) {
            resultado.rejectValue("confirmacao", "diferente", "As duas senhas não são iguais. Digite de novo.");
        }
    }

    // "campo -> mensagem", um erro por campo, na ordem da tela
    private Map<String, String> montarErros(BindingResult resultado) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (String campo : ORDEM_CAMPOS) {
            FieldError erro = resultado.getFieldError(campo);
            if (erro != null) {
                erros.put(campo, erro.getDefaultMessage());
            }
        }
        return erros;
    }

    private void prepararEquipe(Model model, Authentication authentication, NovoAdminForm form, Map<String, String> erros) {
        model.addAttribute("equipe", administradorService.listar());
        model.addAttribute("emailLogado", AdministradorService.normalizarEmail(authentication.getName()));
        model.addAttribute("form", form);
        model.addAttribute("erros", erros);
        model.addAttribute("tituloPagina", (erros.isEmpty() ? "" : "Erro no envio – ") + "Equipe – Painel da equipe – Emprega Maré");
    }

    // pessoa == null: trocar a PROPRIA senha.  pessoa preenchida: redefinir a senha de outra pessoa.
    private void prepararSenha(Model model, NovaSenhaForm form, Administrador pessoa, Map<String, String> erros) {
        model.addAttribute("form", form);
        model.addAttribute("pessoa", pessoa);
        model.addAttribute("erros", erros);
        model.addAttribute("acao", (pessoa == null) ? "/admin/minha-senha" : "/admin/equipe/" + pessoa.getId() + "/senha");
        model.addAttribute("rotuloSenha", (pessoa == null) ? "Nova senha" : "Nova senha provisória");
        String titulo = (pessoa == null) ? "Trocar minha senha" : "Nova senha provisória";
        model.addAttribute("tituloPagina", (erros.isEmpty() ? "" : "Erro no envio – ") + titulo + " – Painel da equipe – Emprega Maré");
    }
}
