package br.com.empregamare.dto;

import br.com.empregamare.enums.AreaProfissional;
import br.com.empregamare.enums.Escolaridade;
import br.com.empregamare.enums.Experiencia;
import br.com.empregamare.enums.Modalidade;
import br.com.empregamare.enums.Regiao;
import br.com.empregamare.enums.TipoContratacao;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// DTO = "objeto de transferencia de dados".
// Guarda o que a empresa digitou no formulario "Divulgar vaga gratis".
// Por que nao usar a entidade Vaga direto?
//  - A empresa NAO pode escolher status, origem nem "ficticia" (isso e da equipe).
//  - Aqui ficam as regras de validacao e as mensagens de erro em portugues.
// Cada anotacao (@NotBlank, @Size...) e uma regra; "message" e o texto mostrado se a regra falhar.
public class VagaEmpresaForm {

    // ---------- 1. Sobre a vaga ----------

    @NotBlank(message = "Informe o nome do cargo.")
    @Size(max = 100, message = "O nome do cargo pode ter até 100 caracteres.")
    private String titulo;

    @NotBlank(message = "Informe o nome da empresa ou do comércio.")
    @Size(max = 100, message = "O nome da empresa pode ter até 100 caracteres.")
    private String nomeEmpresa;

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

    @NotBlank(message = "Informe o bairro ou a cidade.")
    @Size(max = 80, message = "O bairro pode ter até 80 caracteres.")
    private String bairro;

    @NotNull(message = "Escolha a modalidade.")
    private Modalidade modalidade;

    @NotNull(message = "Escolha o tipo de contratação.")
    private TipoContratacao tipoContratacao;

    @Size(max = 80, message = "O salário pode ter até 80 caracteres.")
    private String salario;

    // ---------- 3. Candidatura ----------

    // A regra (regexp) aceita vazio (quem avisa do vazio e o @NotBlank)
    // ou um endereco que comeca com http:// ou https:// e nao tem espacos.
    @NotBlank(message = "Informe o link para se candidatar.")
    @Size(max = 500, message = "O link pode ter até 500 caracteres.")
    @Pattern(regexp = "^$|^https?://\\S+$", flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "O link precisa começar com https:// (ou http://). Exemplo: https://wa.me/5521999999999")
    private String linkCandidatura;

    // ---------- 4. Quem esta enviando (nunca aparece no site) ----------

    @NotBlank(message = "Informe o seu nome.")
    @Size(max = 100, message = "O nome pode ter até 100 caracteres.")
    private String nomeResponsavel;

    // Aceita vazio (o @NotBlank avisa) ou de 10 a 13 numeros, com espacos, parenteses, + e -.
    @NotBlank(message = "Informe um telefone ou WhatsApp.")
    @Pattern(regexp = "^$|^(?=(?:\\D*\\d){10,13}\\D*$)[0-9()+\\-\\s]{10,20}$",
            message = "Informe o telefone com DDD. Exemplo: 21 99999-9999")
    private String telefoneResponsavel;

    // Opcional: vazio e aceito; se preencher, precisa ser um e-mail valido
    @Email(message = "Confira o e-mail. Exemplo: nome@email.com")
    @Size(max = 120, message = "O e-mail pode ter até 120 caracteres.")
    private String emailResponsavel;

    // A caixinha "Declaro que esta vaga e real..." precisa estar marcada
    @AssertTrue(message = "Marque a declaração para enviar a vaga.")
    private boolean declaracao;

    // ---------- Getters e setters ----------
    // O Spring usa os setters para preencher o objeto com o que veio do formulario,
    // e o Thymeleaf usa os getters para devolver o que a pessoa digitou quando ha erro.

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }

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

    public String getNomeResponsavel() { return nomeResponsavel; }
    public void setNomeResponsavel(String nomeResponsavel) { this.nomeResponsavel = nomeResponsavel; }

    public String getTelefoneResponsavel() { return telefoneResponsavel; }
    public void setTelefoneResponsavel(String telefoneResponsavel) { this.telefoneResponsavel = telefoneResponsavel; }

    public String getEmailResponsavel() { return emailResponsavel; }
    public void setEmailResponsavel(String emailResponsavel) { this.emailResponsavel = emailResponsavel; }

    public boolean isDeclaracao() { return declaracao; }
    public void setDeclaracao(boolean declaracao) { this.declaracao = declaracao; }
}