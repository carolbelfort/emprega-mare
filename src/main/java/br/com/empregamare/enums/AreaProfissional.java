package br.com.empregamare.enums;

// Area de trabalho da vaga (mesmas opcoes dos formularios e dos filtros).
public enum AreaProfissional {

    COMERCIO("Comércio e vendas"),
    ALIMENTACAO("Alimentação"),
    LIMPEZA("Limpeza e conservação"),
    ATENDIMENTO("Atendimento ao público"),
    ADMINISTRATIVO("Administrativo"),
    CONSTRUCAO("Construção e manutenção"),
    LOGISTICA("Logística e entregas"),
    SAUDE("Saúde e cuidados"),
    BELEZA("Beleza e estética"),
    EDUCACAO("Educação"),
    TECNOLOGIA("Tecnologia"),
    // Quando o anuncio nao deixa claro. Fica por ultimo na lista e nao aparece nos filtros do site.
    NAO_INFORMADO("Não informada");

    // Texto que aparece para as pessoas no site
    private final String descricao;

    AreaProfissional(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
