package com.poketeambuilder.Excpetions;

public class PokemonDoesNotExistException extends Exception{

    public PokemonDoesNotExistException(String message) {
        super(message);
    }
}
