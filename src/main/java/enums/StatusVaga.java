package br.com.empregamare.enums;

// Situacao da vaga no site. So as vagas PUBLICADA aparecem para o publico.
public enum StatusVaga {

    PENDENTE("Aguardando análise"),
    PUBLICADA("Publicada"),
    ENCERRADA("Encerrada"),
    REJEITADA("Rejeitada");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    StatusVaga(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}