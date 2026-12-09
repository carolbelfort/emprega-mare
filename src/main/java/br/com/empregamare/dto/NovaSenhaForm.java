package br.com.empregamare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Formulario com "nova senha" + "repita a nova senha".
// E usado sozinho quando alguem da equipe REDEFINE a senha de outra pessoa,
// e e a classe mae de outros dois formularios:
//  - NovoAdminForm: adicionar uma pessoa a equipe (acrescenta o e-mail);
//  - TrocaSenhaForm: trocar a PROPRIA senha (acrescenta a senha atual).
// As regras da senha ficam escritas em UM lugar so.
public class NovaSenhaForm {

    // Mesmas regras da senha do primeiro administrador (AdminInicial): de 12 a 64 caracteres
    @NotBlank(message = "Informe a nova senha.")
    @Size(min = 12, max = 64, message = "A senha precisa ter de 12 a 64 caracteres.")
    private String novaSenha;

    // Repetir a senha evita erro de digitacao. Quem confere se as duas sao iguais e o controller.
    @NotBlank(message = "Repita a nova senha.")
    private String confirmacao;

    public String getNovaSenha() { return novaSenha; }
    public void setNovaSenha(String novaSenha) { this.novaSenha = novaSenha; }

    public String getConfirmacao() { return confirmacao; }
    public void setConfirmacao(String confirmacao) { this.confirmacao = confirmacao; }
}
