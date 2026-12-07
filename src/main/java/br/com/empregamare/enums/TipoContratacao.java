package br.com.empregamare.enums;

// Forma de contratacao.
public enum TipoContratacao {

    CLT("Carteira assinada (CLT)"),
    TEMPORARIO("Temporário"),
    ESTAGIO("Estágio"),
    JOVEM_APRENDIZ("Jovem aprendiz"),
    PJ("Pessoa jurídica (PJ)"),
    AUTONOMO("Autônomo ou freelancer");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    TipoContratacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}