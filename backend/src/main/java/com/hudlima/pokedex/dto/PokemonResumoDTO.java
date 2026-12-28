package com.hudlima.pokedex.dto;

import java.util.List;

/** Versão resumida para a grade de cards da lista/filtro. */
public record PokemonResumoDTO(int id, String nome, List<String> tipos, String sprite, String artwork) {

    public static PokemonResumoDTO de(PokemonDTO p) {
        return new PokemonResumoDTO(p.id(), p.nome(), p.tipos(), p.sprite(), p.artwork());
    }
}
