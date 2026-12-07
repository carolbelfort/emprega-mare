package br.com.empregamare.enums;

// Escolaridade minima pedida pela vaga.
public enum Escolaridade {

    SEM_EXIGENCIA("Não exige escolaridade"),
    FUNDAMENTAL("Ensino fundamental"),
    MEDIO("Ensino médio"),
    TECNICO("Curso técnico"),
    SUPERIOR("Ensino superior");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    Escolaridade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}