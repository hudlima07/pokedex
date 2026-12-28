package com.hudlima.pokedex.controller;

import com.hudlima.pokedex.dto.PaginaPokemonDTO;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import com.hudlima.pokedex.service.PokemonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/pokemon")
@CrossOrigin(origins = "http://localhost:5173")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    /** Lista paginada: GET /api/pokemon?limit=20&offset=0 */
    @GetMapping
    public PaginaPokemonDTO listar(@RequestParam(defaultValue = "20") int limit,
                                   @RequestParam(defaultValue = "0") int offset) {
        return service.listar(limit, offset);
    }

    /** Filtro por tipo: GET /api/pokemon/tipo/fire?limit=20&offset=0 */
    @GetMapping("/tipo/{tipo}")
    public PaginaPokemonDTO listarPorTipo(@PathVariable String tipo,
                                          @RequestParam(defaultValue = "20") int limit,
                                          @RequestParam(defaultValue = "0") int offset) {
        return service.listarPorTipo(tipo, limit, offset);
    }

    /** Detalhe/busca: GET /api/pokemon/pikachu ou /api/pokemon/25 */
    @GetMapping("/{nomeOuId}")
    public PokemonDTO buscar(@PathVariable String nomeOuId) {
        return service.buscar(nomeOuId);
    }

    @ExceptionHandler(PokemonNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(PokemonNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
    }
}
