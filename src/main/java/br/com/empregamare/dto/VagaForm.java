package br.com.empregamare.dto;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Experiencia;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Os campos de uma vaga que aparecem no site, com as regras de validacao.
// Esta classe e a "base" (classe mae) de dois formularios:
//  - VagaEmpresaForm: o formulario publico "Divulgar vaga gratis" (acrescenta o contato e a declaracao);
//  - VagaEquipeForm: o formulario da equipe para cadastrar e editar (acrescenta "vaga ficticia").
// Assim as regras ficam escritas em UM lugar so: se mudar aqui, muda nos dois formularios.
// "abstract" = ninguem cria um VagaForm sozinho; so as classes filhas.
public abstract class VagaForm {

    // ---------- 1. Sobre a vaga ----------

    @NotBlank(message = "Informe o nome do cargo.")
    @Size(max = 100, message = "O nome do cargo pode ter até 100 caracteres.")
    private String titulo;

    // Opcional aqui (a equipe as vezes recebe vagas sem o nome da empresa).
    // No formulario da EMPRESA continua obrigatorio: veja VagaEmpresaForm.getNomeEmpresa().
    @Size(max = 100, message = "O nome da empresa pode ter até 100 caracteres.")
    private String nomeEmpresa;

    // Opcional. Mesma regra do link de candidatura: vazio, ou comecando com http:// ou https://
    // (isso tambem impede enderecos perigosos, como os que comecam com "javascript:").
    @Size(max = 300, message = "O site pode ter até 300 caracteres.")
    @Pattern(regexp = "^$|^https?://\\S+$", flags = Pattern.Flag.CASE_INSENSITIVE,
             message = "O site precisa começar com https:// (ou http://). Exemplo: https://www.minhaempresa.com.br")
    private String siteEmpresa;

    @NotNull(message = "Escolha a área da vaga.")
    private AreaProfissional areaProfissional;

    @NotBlank(message = "Conte o que a pessoa vai fazer.")
    @Size(max = 3000, message = "A descrição pode ter até 3000 caracteres.")
    private String descricao;

    @Size(max = 1500, message = "Os requisitos podem ter até 1500 caracteres.")
    private String requisitos;

    @NotNull(message = "Escolha a escolaridade mínima.")
    private Escolaridade escolaridade;

    @NotNull(message = "Diga se a vaga precisa de experiência.")
    private Experiencia experiencia;

    // ---------- 2. Onde e como ----------

    @NotNull(message = "Escolha a região.")
    private Regiao regiao;

    // Opcional: sem bairro, o site mostra a regiao ou "Local não informado"
    @Size(max = 80, message = "O bairro pode ter até 80 caracteres.")
    private String bairro;

    @NotNull(message = "Escolha a modalidade.")
    private Modalidade modalidade;

    @NotNull(message = "Escolha o tipo de contratação.")
    private TipoContratacao tipoContratacao;

    @Size(max = 80, message = "O salário pode ter até 80 caracteres.")
    private String salario;

    // ---------- 3. Candidatura ----------

    // Duas formas de candidatura. As duas sao opcionais, mas e preciso preencher PELO MENOS UMA
    // (quem confere isso e o metodo isFormaDeCandidaturaInformada, mais abaixo).

    // A regra (regexp) aceita vazio ou um endereco que comeca com http:// ou https:// e nao tem espacos.
    @Size(max = 500, message = "O link pode ter até 500 caracteres.")
    @Pattern(regexp = "^$|^https?://\\S+$", flags = Pattern.Flag.CASE_INSENSITIVE,
             message = "O link precisa começar com https:// (ou http://). Exemplo: https://wa.me/5521999999999")
    private String linkCandidatura;

    // Para vagas sem link. Exemplo: "Levar currículo na portaria da empresa, Rua X, 100, de 9h às 16h."
    @Size(max = 500, message = "As instruções podem ter até 500 caracteres.")
    private String comoCandidatar;

    // ---------- Regra que envolve dois campos ----------
    // @AssertTrue = o metodo precisa devolver true, senao aparece a mensagem.
    // O Spring chama "isFormaDeCandidaturaInformada" e guarda o erro com o nome "formaDeCandidaturaInformada".
    @AssertTrue(message = "Informe o link para se candidatar ou explique como se candidatar (por exemplo, o endereço para levar o currículo).")
    public boolean isFormaDeCandidaturaInformada() {
        return temTexto(linkCandidatura) || temTexto(comoCandidatar);
    }

    private static boolean temTexto(String texto) {
        return texto != null && !texto.isBlank();
    }

    // ---------- Getters e setters ----------
    // O Spring usa os setters para preencher o objeto com o que veio do formulario,
    // e o Thymeleaf usa os getters para devolver o que a pessoa digitou quando ha erro.

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }

    public String getSiteEmpresa() { return siteEmpresa; }
    public void setSiteEmpresa(String siteEmpresa) { this.siteEmpresa = siteEmpresa; }

    public AreaProfissional getAreaProfissional() { return areaProfissional; }
    public void setAreaProfissional(AreaProfissional areaProfissional) { this.areaProfissional = areaProfissional; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getRequisitos() { return requisitos; }
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }

    public Escolaridade getEscolaridade() { return escolaridade; }
    public void setEscolaridade(Escolaridade escolaridade) { this.escolaridade = escolaridade; }

    public Experiencia getExperiencia() { return experiencia; }
    public void setExperiencia(Experiencia experiencia) { this.experiencia = experiencia; }

    public Regiao getRegiao() { return regiao; }
    public void setRegiao(Regiao regiao) { this.regiao = regiao; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public Modalidade getModalidade() { return modalidade; }
    public void setModalidade(Modalidade modalidade) { this.modalidade = modalidade; }

    public TipoContratacao getTipoContratacao() { return tipoContratacao; }
    public void setTipoContratacao(TipoContratacao tipoContratacao) { this.tipoContratacao = tipoContratacao; }

    public String getSalario() { return salario; }
    public void setSalario(String salario) { this.salario = salario; }

    public String getLinkCandidatura() { return linkCandidatura; }
    public void setLinkCandidatura(String linkCandidatura) { this.linkCandidatura = linkCandidatura; }

    public String getComoCandidatar() { return comoCandidatar; }
    public void setComoCandidatar(String comoCandidatar) { this.comoCandidatar = comoCandidatar; }
}
