package com.poketeambuilder.Exceptions;

public class PokemonDoesNotExistException extends Exception{

    public PokemonDoesNotExistException(String message) {
        super(message + " does not exist");
    }
}
