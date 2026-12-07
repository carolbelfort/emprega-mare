package br.com.empregamare.enums;

// Onde o trabalho e feito.
public enum Modalidade {

    PRESENCIAL("Presencial"),
    HIBRIDO("Híbrido (parte em casa)"),
    REMOTO("Remoto (de casa)");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    Modalidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}