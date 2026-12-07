package br.com.empregamare.enums;

// Se a vaga pede experiencia anterior.
public enum Experiencia {

    NAO_EXIGE("Não exige experiência"),
    EXIGE("Exige experiência");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    Experiencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}