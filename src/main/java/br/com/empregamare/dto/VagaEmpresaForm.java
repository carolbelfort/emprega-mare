package br.com.empregamare.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Formulario publico "Divulgar vaga gratis".
// "extends VagaForm" = herda todos os campos da vaga (cargo, empresa, area...) e as regras deles.
// Aqui ficam so os campos que existem APENAS no formulario da empresa:
// o contato de quem envia e a declaracao.
// A empresa continua sem poder escolher status, origem ou "ficticia": esses campos nao existem aqui.
public class VagaEmpresaForm extends VagaForm {

    // ---------- 4. Quem esta enviando (nunca aparece no site) ----------

    @NotBlank(message = "Informe o seu nome.")
    @Size(max = 100, message = "O nome pode ter até 100 caracteres.")
    private String nomeResponsavel;

    // Aceita vazio (o @NotBlank avisa) ou de 10 a 13 numeros, com espacos, parenteses, + e -.
    @NotBlank(message = "Informe um telefone ou WhatsApp.")
    @Pattern(regexp = "^$|^(?=(?:\\D*\\d){10,13}\\D*$)[0-9()+\\-\\s]{10,20}$",
             message = "Informe o telefone com DDD. Exemplo: 21 99999-9999")
    private String telefoneResponsavel;

    // Obrigatorio: muita gente erra o telefone, e o e-mail e outro jeito de a equipe falar com a empresa
    @NotBlank(message = "Informe um e-mail para contato.")
    @Email(message = "Confira o e-mail. Exemplo: nome@email.com")
    @Size(max = 120, message = "O e-mail pode ter até 120 caracteres.")
    private String emailResponsavel;

    // A caixinha "Declaro que esta vaga e real..." precisa estar marcada
    @AssertTrue(message = "Marque a declaração para enviar a vaga.")
    private boolean declaracao;

    // ---------- Getters e setters ----------

    public String getNomeResponsavel() { return nomeResponsavel; }
    public void setNomeResponsavel(String nomeResponsavel) { this.nomeResponsavel = nomeResponsavel; }

    public String getTelefoneResponsavel() { return telefoneResponsavel; }
    public void setTelefoneResponsavel(String telefoneResponsavel) { this.telefoneResponsavel = telefoneResponsavel; }

    public String getEmailResponsavel() { return emailResponsavel; }
    public void setEmailResponsavel(String emailResponsavel) { this.emailResponsavel = emailResponsavel; }

    public boolean isDeclaracao() { return declaracao; }
    public void setDeclaracao(boolean declaracao) { this.declaracao = declaracao; }

    // ---------- Nome da empresa: obrigatorio SO neste formulario ----------
    // No VagaForm (base) o nome da empresa e opcional, porque a equipe as vezes recebe vagas sem ele.
    // Mas quem divulga pelo formulario publico E a empresa: ela sabe o proprio nome,
    // e a equipe precisa dele para conferir se a vaga e verdadeira.
    // @Override = "reescreve" o getter herdado, so para colocar a regra @NotBlank nele.
    @Override
    @NotBlank(message = "Informe o nome da empresa ou do comércio.")
    public String getNomeEmpresa() {
        return super.getNomeEmpresa();
    }
}
