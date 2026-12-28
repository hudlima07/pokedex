package com.hudlima.pokedex.controller;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import com.hudlima.pokedex.service.PokemonService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/pokemon") @CrossOrigin(origins="http://localhost:5173")
public class PokemonController{
 private final PokemonService service; public PokemonController(PokemonService s){this.service=s;}
 @GetMapping("/{nomeOuId}") public PokemonDTO buscar(@PathVariable String nomeOuId){ return service.buscar(nomeOuId); }
 @ExceptionHandler(PokemonNaoEncontradoException.class)
 public ResponseEntity<Map<String,String>> naoEncontrado(PokemonNaoEncontradoException e){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro",e.getMessage())); }
}
