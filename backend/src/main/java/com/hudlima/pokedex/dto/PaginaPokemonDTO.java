package com.hudlima.pokedex.dto;

import java.util.List;

/** Página de resultados da lista ou do filtro por tipo. */
public record PaginaPokemonDTO(int total, int limit, int offset, List<PokemonResumoDTO> resultados) {
}
