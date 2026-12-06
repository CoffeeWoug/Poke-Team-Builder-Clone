package com.poketeambuilder.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice 
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler{
    
    @ExceptionHandler(PokemonDoesNotExistException.class)
    public ResponseEntity<ErrorResponse> handlePokemonDoesNotExistException(PokemonDoesNotExistException ex) {
        ErrorResponse error = new ErrorResponse("POKEMON_NOT_FOUND", ex.getMessage());
        
        return ResponseEntity.status(
            HttpStatus.BAD_GATEWAY)
            .body(error);
    }
}
