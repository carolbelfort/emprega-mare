package br.com.empregamare.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// "Molde" da resposta da API do Adzuna (em JSON).
// O Spring le o JSON e preenche estes records sozinho.
// So declaramos os campos que usamos; @JsonIgnoreProperties manda ignorar o resto.
// @JsonProperty liga o nome do JSON (em ingles, com _) ao nome do campo em Java.
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdzunaResposta(List<Anuncio> results) {

    // Uma vaga (anuncio) do Adzuna
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Anuncio(
            String id,
            String title,
            String description,                                // resumo da descricao (o Adzuna nao manda o texto inteiro)
            @JsonProperty("redirect_url") String redirectUrl,  // link para a vaga
            Empresa company,
            Local location,
            Categoria category,
            @JsonProperty("contract_type") String contractType // "permanent" ou "contract" (pode vir vazio)
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Empresa(@JsonProperty("display_name") String displayName) {
    }

    // area = do mais geral para o mais especifico. Ex.: ["Brasil", "Rio de Janeiro", "Rio de Janeiro"]
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Local(List<String> area, @JsonProperty("display_name") String displayName) {
    }

    // tag = codigo da categoria. Ex.: "sales-jobs", "it-jobs"
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Categoria(String label, String tag) {
    }
}