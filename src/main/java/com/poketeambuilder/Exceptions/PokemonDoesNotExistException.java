package com.poketeambuilder.Exceptions;

public class PokemonDoesNotExistException extends RuntimeException {

    public PokemonDoesNotExistException(String message) {
        super(message + " does not exist");
    }
}
