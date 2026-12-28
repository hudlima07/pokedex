package com.hudlima.pokedex.service;

import com.hudlima.pokedex.dto.PaginaPokemonDTO;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PokemonServiceTest {

    private static final String BASE = "https://pokeapi.co/api/v2";

    private MockRestServiceServer server;
    private PokemonService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new PokemonService(builder, BASE);
    }

    private static String pokemonJson(int id, String nome, String tipo) {
        return """
                {"id":%d,"name":"%s","height":4,"weight":60,
                 "types":[{"type":{"name":"%s"}}],
                 "stats":[{"base_stat":35,"stat":{"name":"hp"}}],
                 "abilities":[{"ability":{"name":"static"}}],
                 "sprites":{"front_default":"sprite.png",
                            "other":{"official-artwork":{"front_default":"artwork.png"}}}}
                """.formatted(id, nome, tipo);
    }

    @Test
    void buscarConverteRespostaDaPokeApi() {
        server.expect(requestTo(BASE + "/pokemon/pikachu"))
                .andRespond(withSuccess(pokemonJson(25, "pikachu", "electric"), MediaType.APPLICATION_JSON));

        PokemonDTO p = service.buscar(" Pikachu ");

        assertEquals(25, p.id());
        assertEquals("pikachu", p.nome());
        assertEquals(0.4, p.altura());
        assertEquals(6.0, p.peso());
        assertEquals("electric", p.tipos().get(0));
        assertEquals("artwork.png", p.artwork());
        assertEquals(35, p.stats().get(0).valor());
        server.verify();
    }

    @Test
    void buscarInexistenteLancaExcecaoAmigavel() {
        server.expect(requestTo(BASE + "/pokemon/missingno"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(PokemonNaoEncontradoException.class, () -> service.buscar("missingno"));
        server.verify();
    }

    @Test
    void listarRetornaPaginaDeResumos() {
        server.expect(requestTo(BASE + "/pokemon?limit=2&offset=0"))
                .andRespond(withSuccess("""
                        {"count":1302,"results":[
                          {"name":"bulbasaur","url":"x"},
                          {"name":"ivysaur","url":"y"}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/pokemon/bulbasaur"))
                .andRespond(withSuccess(pokemonJson(1, "bulbasaur", "grass"), MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/pokemon/ivysaur"))
                .andRespond(withSuccess(pokemonJson(2, "ivysaur", "grass"), MediaType.APPLICATION_JSON));

        PaginaPokemonDTO pagina = service.listar(2, 0);

        assertEquals(1302, pagina.total());
        assertEquals(2, pagina.resultados().size());
        assertEquals("bulbasaur", pagina.resultados().get(0).nome());
        assertEquals("grass", pagina.resultados().get(1).tipos().get(0));
        server.verify();
    }

    @Test
    void listarPorTipoPaginaNoBackend() {
        server.expect(requestTo(BASE + "/type/fire"))
                .andRespond(withSuccess("""
                        {"pokemon":[
                          {"pokemon":{"name":"charmander"}},
                          {"pokemon":{"name":"charmeleon"}},
                          {"pokemon":{"name":"charizard"}}]}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/pokemon/charmeleon"))
                .andRespond(withSuccess(pokemonJson(5, "charmeleon", "fire"), MediaType.APPLICATION_JSON));

        PaginaPokemonDTO pagina = service.listarPorTipo("Fire", 1, 1);

        assertEquals(3, pagina.total());
        assertEquals(1, pagina.resultados().size());
        assertEquals("charmeleon", pagina.resultados().get(0).nome());
        server.verify();
    }
}
