package br.com.empregamare.controller;

import br.com.empregamare.dto.VagaEmpresaForm;
import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;
import br.com.empregamare.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/empresa")
public class EmpresaController {

    // Ordem dos campos na tela. O resumo de erros segue esta ordem,
    // para a pessoa corrigir de cima para baixo.
    private static final List<String> ORDEM_CAMPOS = List.of(
            "titulo", "nomeEmpresa", "areaProfissional", "descricao", "requisitos",
            "escolaridade", "experiencia", "regiao", "bairro", "modalidade",
            "tipoContratacao", "salario", "linkCandidatura", "nomeResponsavel",
            "telefoneResponsavel", "emailResponsavel", "declaracao");

    private final VagaService vagaService;

    public EmpresaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    // Roda antes de cada pagina deste controller:
    // entrega as opcoes das listas, tiradas direto dos enums.
    @ModelAttribute
    public void opcoes(Model model) {
        model.addAttribute("areas", AreaProfissional.values());
        model.addAttribute("escolaridades", Escolaridade.values());
        model.addAttribute("regioes", Regiao.values());
        model.addAttribute("modalidades", Modalidade.values());
        model.addAttribute("tiposContratacao", TipoContratacao.values());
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
    // @Valid = confere as regras do VagaEmpresaForm.
    // BindingResult = a lista de erros encontrados (precisa vir logo depois do form).
    @PostMapping("/divulgar")
    public String enviar(@Valid @ModelAttribute("form") VagaEmpresaForm form,
                         BindingResult resultado,
                         Model model) {

        if (resultado.hasErrors()) {
            // Volta para o formulario, com o que a pessoa digitou e as mensagens de erro
            model.addAttribute("erros", montarErros(resultado));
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

    // Monta "campo -> mensagem", um erro por campo, na ordem da tela.
    // LinkedHashMap = um Map que guarda a ordem em que os itens foram colocados.
    private Map<String, String> montarErros(BindingResult resultado) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (String campo : ORDEM_CAMPOS) {
            FieldError erro = resultado.getFieldError(campo);
            if (erro != null) {
                // "isBindingFailure" = o valor enviado nem e uma opcao valida
                // (ex.: alguem mexeu no codigo da pagina e mandou regiao=XYZ)
                String mensagem = erro.isBindingFailure()
                        ? "Escolha uma opção da lista."
                        : erro.getDefaultMessage();
                erros.put(campo, mensagem);
            }
        }
        return erros;
    }
}