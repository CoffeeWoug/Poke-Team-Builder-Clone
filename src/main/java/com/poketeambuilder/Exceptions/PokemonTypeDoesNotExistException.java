package com.poketeambuilder.Exceptions;

public class PokemonTypeDoesNotExistException extends RuntimeException {
    
    public PokemonTypeDoesNotExistException(String message) {
        super(message);
    }
}
