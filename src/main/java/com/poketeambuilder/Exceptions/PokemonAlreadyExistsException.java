package com.poketeambuilder.Exceptions;

public class PokemonAlreadyExistsException extends RuntimeException {

    public PokemonAlreadyExistsException (String message) {
        super(message);
    }
}
