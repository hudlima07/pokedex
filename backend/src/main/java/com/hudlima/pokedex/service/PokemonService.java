package com.hudlima.pokedex.service;
import com.fasterxml.jackson.databind.*;
import com.hudlima.pokedex.dto.PokemonDTO;
import com.hudlima.pokedex.exception.PokemonNaoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class PokemonService{
 private final RestClient client; private final Map<String,PokemonDTO> cache=new ConcurrentHashMap<>();
 public PokemonService(@Value("${pokeapi.base-url}") String base){ this.client=RestClient.builder().baseUrl(base).build(); }
 public PokemonDTO buscar(String nomeOuId){
  String chave=nomeOuId.trim().toLowerCase(Locale.ROOT);
  return cache.computeIfAbsent(chave,k->{
   JsonNode n;
   try{ n=client.get().uri("/pokemon/{id}",k).retrieve().body(JsonNode.class); }
   catch(HttpClientErrorException.NotFound e){ throw new PokemonNaoEncontradoException(k); }
   List<String> tipos=new ArrayList<>(); n.path("types").forEach(t->tipos.add(t.path("type").path("name").asText()));
   List<PokemonDTO.Stat> stats=new ArrayList<>(); n.path("stats").forEach(s->stats.add(new PokemonDTO.Stat(s.path("stat").path("name").asText(),s.path("base_stat").asInt())));
   List<String> hab=new ArrayList<>(); n.path("abilities").forEach(a->hab.add(a.path("ability").path("name").asText()));
   String sprite=n.path("sprites").path("front_default").asText(null);
   String artwork=n.path("sprites").path("other").path("official-artwork").path("front_default").asText(sprite);
   return new PokemonDTO(n.path("id").asInt(),n.path("name").asText(),n.path("height").asInt()/10.0,n.path("weight").asInt()/10.0,tipos,stats,sprite,artwork,hab);
  });
 }
}
