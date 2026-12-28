package com.hudlima.pokedex.dto;
import java.util.List;
public record PokemonDTO(int id,String nome,double altura,double peso,List<String> tipos,List<Stat> stats,String sprite,String artwork,List<String> habilidades){
 public record Stat(String nome,int valor){}
}
