package br.com.empregamare.enums;

// Regiao do trabalho. A ordem da lista segue a prioridade de localizacao
// do projeto: Mare primeiro, depois bairros proximos, resto do Rio,
// Zona Oeste, Baixada e outras cidades.
public enum Regiao {

    MARE("Maré", 1),
    PROXIMO_MARE("Bairros próximos à Maré", 2),
    RIO("Outros bairros do Rio", 3),
    ZONA_OESTE("Zona Oeste", 4),
    BAIXADA("Baixada Fluminense", 5),
    OUTRA("Outra cidade", 6),
    // O anuncio nao diz onde e. Vai para o fim da lista de vagas e nao aparece no filtro.
    NAO_INFORMADO("Região não informada", 7);

    // Texto que aparece para as pessoas no site
    private final String descricao;

    // 1 = mais perto da Mare. Usado para ordenar as vagas (Dia 5)
    private final int prioridade;

    Regiao(String descricao, int prioridade) {
        this.descricao = descricao;
        this.prioridade = prioridade;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getPrioridade() {
        return prioridade;
    }
}
