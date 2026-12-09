package br.com.empregamare.dto;

import jakarta.validation.constraints.NotBlank;

// Formulario "Trocar minha senha": senha atual + nova senha (herdada de NovaSenhaForm).
// Pedir a senha atual impede que alguem troque a senha de quem esqueceu o computador aberto.
public class TrocaSenhaForm extends NovaSenhaForm {

    @NotBlank(message = "Informe a sua senha atual.")
    private String senhaAtual;

    public String getSenhaAtual() { return senhaAtual; }
    public void setSenhaAtual(String senhaAtual) { this.senhaAtual = senhaAtual; }
}
