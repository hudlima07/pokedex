package com.hudlima.pokedex.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.hudlima.pokedex.dto.PaginaPokemonDTO;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.dto.PokemonResumoDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PokemonService {

    static final int LIMIT_PADRAO = 20;
    static final int LIMIT_MAXIMO = 100;

    private final RestClient client;
    private final Map<String, PokemonDTO> cache = new ConcurrentHashMap<>();

    public PokemonService(RestClient.Builder builder, @Value("${pokeapi.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    /** Detalhe completo de um Pokémon por nome ou número. */
    public PokemonDTO buscar(String nomeOuId) {
        String chave = nomeOuId.trim().toLowerCase(Locale.ROOT);
        return cache.computeIfAbsent(chave, k -> {
            JsonNode n;
            try {
                n = client.get().uri("/pokemon/{id}", k).retrieve().body(JsonNode.class);
            } catch (HttpClientErrorException.NotFound e) {
                throw new PokemonNaoEncontradoException(k);
            }
            return converter(n);
        });
    }

    /** Lista paginada de Pokémon (resumo para a grade de cards). */
    public PaginaPokemonDTO listar(int limit, int offset) {
        int limite = normalizarLimit(limit);
        int deslocamento = Math.max(0, offset);
        JsonNode n = client.get()
                .uri(uri -> uri.path("/pokemon")
                        .queryParam("limit", limite)
                        .queryParam("offset", deslocamento)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        List<String> nomes = new ArrayList<>();
        n.path("results").forEach(r -> nomes.add(r.path("name").asText()));
        return new PaginaPokemonDTO(n.path("count").asInt(), limite, deslocamento, resumos(nomes));
    }

    /** Pokémon de um tipo (ex.: fire, water), paginado no nosso backend. */
    public PaginaPokemonDTO listarPorTipo(String tipo, int limit, int offset) {
        int limite = normalizarLimit(limit);
        int deslocamento = Math.max(0, offset);
        String tipoNormalizado = tipo.trim().toLowerCase(Locale.ROOT);
        JsonNode n;
        try {
            n = client.get().uri("/type/{tipo}", tipoNormalizado).retrieve().body(JsonNode.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new PokemonNaoEncontradoException("tipo " + tipoNormalizado);
        }

        List<String> nomes = new ArrayList<>();
        n.path("pokemon").forEach(p -> nomes.add(p.path("pokemon").path("name").asText()));

        int total = nomes.size();
        int inicio = Math.min(deslocamento, total);
        int fim = Math.min(inicio + limite, total);
        return new PaginaPokemonDTO(total, limite, deslocamento, resumos(nomes.subList(inicio, fim)));
    }

    private List<PokemonResumoDTO> resumos(List<String> nomes) {
        // buscar() usa cache, então revisitar uma página não chama a PokéAPI de novo.
        return nomes.stream().map(nome -> PokemonResumoDTO.de(buscar(nome))).toList();
    }

    private int normalizarLimit(int limit) {
        if (limit <= 0) {
            return LIMIT_PADRAO;
        }
        return Math.min(limit, LIMIT_MAXIMO);
    }

    private PokemonDTO converter(JsonNode n) {
        List<String> tipos = new ArrayList<>();
        n.path("types").forEach(t -> tipos.add(t.path("type").path("name").asText()));
        List<PokemonDTO.Stat> stats = new ArrayList<>();
        n.path("stats").forEach(s -> stats.add(
                new PokemonDTO.Stat(s.path("stat").path("name").asText(), s.path("base_stat").asInt())));
        List<String> habilidades = new ArrayList<>();
        n.path("abilities").forEach(a -> habilidades.add(a.path("ability").path("name").asText()));
        String sprite = n.path("sprites").path("front_default").asText(null);
        String artwork = n.path("sprites").path("other").path("official-artwork")
                .path("front_default").asText(sprite);
        return new PokemonDTO(
                n.path("id").asInt(),
                n.path("name").asText(),
                n.path("height").asInt() / 10.0,
                n.path("weight").asInt() / 10.0,
                tipos, stats, sprite, artwork, habilidades);
    }
}
