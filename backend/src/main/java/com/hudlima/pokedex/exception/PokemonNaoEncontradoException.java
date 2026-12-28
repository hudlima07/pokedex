package com.hudlima.pokedex.exception;
public class PokemonNaoEncontradoException extends RuntimeException{ public PokemonNaoEncontradoException(String n){super("Pokémon não encontrado: "+n);} }
