package br.com.empregamare.enums;

// Forma de contratacao.
public enum TipoContratacao {

    CLT("Carteira assinada (CLT)"),
    TEMPORARIO("Temporário"),
    ESTAGIO("Estágio"),
    JOVEM_APRENDIZ("Jovem aprendiz"),
    PJ("Pessoa jurídica (PJ)"),
    AUTONOMO("Autônomo ou freelancer"),
    // O anuncio nao diz. Nao aparece no filtro.
    NAO_INFORMADO("Não informada");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    TipoContratacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
