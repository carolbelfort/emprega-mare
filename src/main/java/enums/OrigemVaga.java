package br.com.empregamare.enums;

// De onde a vaga veio.
public enum OrigemVaga {

    MANUAL("Cadastrada pela equipe"),
    EMPRESA("Enviada por empresa"),
    API("Importada de site parceiro");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    OrigemVaga(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}