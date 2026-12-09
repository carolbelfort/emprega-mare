package br.com.empregamare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Formulario "Adicionar pessoa a equipe": e-mail + senha provisoria (herdada de NovaSenhaForm).
public class NovoAdminForm extends NovaSenhaForm {

    @NotBlank(message = "Informe o e-mail da pessoa.")
    @Email(message = "Confira o e-mail. Exemplo: nome@email.com")
    @Size(max = 150, message = "O e-mail pode ter até 150 caracteres.")
    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
