package br.com.empregamare.enums;

// Se a vaga pede experiencia anterior.
public enum Experiencia {

    NAO_EXIGE("Não exige experiência"),
    EXIGE("Exige experiência"),
    // O anuncio nao diz. Aparece tambem para quem marca "primeiro emprego" (pode servir para a pessoa).
    NAO_INFORMADO("Não informada");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    Experiencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
