package br.com.empregamare.controller;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Ajudantes usados pelos DOIS formularios de vaga:
// o da empresa (EmpresaController) e o da equipe (AdminController).
// Antes este codigo ficava dentro do EmpresaController; agora fica aqui para nao repetir.
// "final" + construtor privado = classe so de ajudantes, ninguem cria objetos dela.
final class AjudaFormulario {

    // Ordem dos campos na tela. O resumo de erros segue esta ordem,
    // para a pessoa corrigir de cima para baixo.
    // Tem os campos dos dois formularios: campo que nao existe num formulario simplesmente nunca tem erro.
    private static final List<String> ORDEM_CAMPOS = List.of(
            "titulo", "nomeEmpresa", "siteEmpresa", "areaProfissional", "descricao", "requisitos",
            "escolaridade", "experiencia", "regiao", "bairro", "modalidade",
            "tipoContratacao", "salario", "linkCandidatura", "comoCandidatar", "nomeResponsavel",
            "telefoneResponsavel", "emailResponsavel", "declaracao", "ficticia");

    private AjudaFormulario() {
    }

    // Entrega as opcoes das listas (selects), tiradas direto dos enums
    static void adicionarOpcoes(Model model) {
        model.addAttribute("areas", AreaProfissional.values());
        model.addAttribute("escolaridades", Escolaridade.values());
        model.addAttribute("regioes", Regiao.values());
        model.addAttribute("modalidades", Modalidade.values());
        model.addAttribute("tiposContratacao", TipoContratacao.values());
    }

    // Monta "campo -> mensagem", um erro por campo, na ordem da tela.
    // LinkedHashMap = um Map que guarda a ordem em que os itens foram colocados.
    static Map<String, String> montarErros(BindingResult resultado) {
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
            // A regra "link OU instrucoes" nao pertence a um campo so.
            // Mostramos a mensagem no campo do link (e o primeiro dos dois), se ele ainda nao tiver erro.
            if (campo.equals("linkCandidatura") && !erros.containsKey("linkCandidatura")) {
                FieldError semCandidatura = resultado.getFieldError("formaDeCandidaturaInformada");
                if (semCandidatura != null) {
                    erros.put("linkCandidatura", semCandidatura.getDefaultMessage());
                }
            }
        }
        return erros;
    }
}
