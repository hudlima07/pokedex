package com.hudlima.pokedex.controller;

import com.hudlima.pokedex.dto.PaginaPokemonDTO;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.dto.PokemonResumoDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import com.hudlima.pokedex.service.PokemonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PokemonControllerTest {

    private PokemonService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(PokemonService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PokemonController(service)).build();
    }

    @Test
    void listarUsaLimitEOffset() throws Exception {
        when(service.listar(20, 0)).thenReturn(new PaginaPokemonDTO(1302, 20, 0,
                List.of(new PokemonResumoDTO(1, "bulbasaur", List.of("grass"), "s.png", "a.png"))));

        mockMvc.perform(get("/api/pokemon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1302))
                .andExpect(jsonPath("$.resultados[0].nome").value("bulbasaur"));
    }

    @Test
    void filtrarPorTipo() throws Exception {
        when(service.listarPorTipo("fire", 20, 0)).thenReturn(new PaginaPokemonDTO(109, 20, 0,
                List.of(new PokemonResumoDTO(4, "charmander", List.of("fire"), "s.png", "a.png"))));

        mockMvc.perform(get("/api/pokemon/tipo/fire"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultados[0].tipos[0]").value("fire"));
    }

    @Test
    void buscarDetalhe() throws Exception {
        when(service.buscar("pikachu")).thenReturn(new PokemonDTO(25, "pikachu", 0.4, 6.0,
                List.of("electric"), List.of(new PokemonDTO.Stat("hp", 35)),
                "s.png", "a.png", List.of("static")));

        mockMvc.perform(get("/api/pokemon/pikachu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25))
                .andExpect(jsonPath("$.stats[0].valor").value(35));
    }

    @Test
    void naoEncontradoRetorna404ComMensagem() throws Exception {
        when(service.buscar("missingno")).thenThrow(new PokemonNaoEncontradoException("missingno"));

        mockMvc.perform(get("/api/pokemon/missingno"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Pokémon não encontrado: missingno"));
    }
}
