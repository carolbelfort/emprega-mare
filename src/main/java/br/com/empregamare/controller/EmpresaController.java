package br.com.empregamare.controller;

import br.com.empregamare.dto.VagaEmpresaForm;
import br.com.empregamare.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequestMapping("/empresa")
public class EmpresaController {

    private final VagaService vagaService;

    public EmpresaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    // Roda antes de cada pagina deste controller:
    // entrega as opcoes das listas (o codigo fica no AjudaFormulario).
    @ModelAttribute
    public void opcoes(Model model) {
        AjudaFormulario.adicionarOpcoes(model);
    }

    // Mostra o formulario vazio
    @GetMapping("/divulgar")
    public String formulario(Model model) {
        model.addAttribute("form", new VagaEmpresaForm());
        model.addAttribute("erros", Map.of()); // nenhum erro ainda
        model.addAttribute("tituloPagina", "Divulgar vaga grátis – Emprega Maré");
        return "empresa/divulgar";
    }

    // Recebe o formulario.
    // @Valid = confere as regras do VagaEmpresaForm (e as que ele herda do VagaForm).
    // BindingResult = a lista de erros encontrados (precisa vir logo depois do form).
    @PostMapping("/divulgar")
    public String enviar(@Valid @ModelAttribute("form") VagaEmpresaForm form,
                         BindingResult resultado,
                         Model model) {

        if (resultado.hasErrors()) {
            // Volta para o formulario, com o que a pessoa digitou e as mensagens de erro
            model.addAttribute("erros", AjudaFormulario.montarErros(resultado));
            model.addAttribute("tituloPagina", "Erro no envio – Divulgar vaga grátis – Emprega Maré");
            return "empresa/divulgar";
        }

        vagaService.receberDeEmpresa(form);

        // Redireciona: se a pessoa apertar F5 na pagina de confirmacao, a vaga nao e enviada de novo
        return "redirect:/empresa/divulgar/enviada";
    }

    // Pagina "Vaga enviada!"
    @GetMapping("/divulgar/enviada")
    public String enviada() {
        return "empresa/enviada";
    }
}