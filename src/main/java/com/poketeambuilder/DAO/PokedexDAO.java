package com.poketeambuilder.DAO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

import com.poketeambuilder.DTO.Pokemon;
import com.poketeambuilder.Exceptions.PokemonAlreadyExistsException;
import com.poketeambuilder.Exceptions.PokemonDoesNotExistException;
import com.poketeambuilder.Exceptions.PokemonTypeDoesNotExistException;
import com.poketeambuilder.Mappers.PokemonMapper;

@Repository 
public class PokedexDAO {
    
    private JdbcTemplate jdbcTemplate;
    private PokemonMapper pokemonMapper;
    private TypeChartDAO typeChartDAO;

    // CONSTRUCTOR INJECTION
    public PokedexDAO(TypeChartDAO typeChartDAO) {
        this.typeChartDAO = typeChartDAO;
        typeChartDAO.setTypeChart();
    }

    // SETTER INJECTION
    @Autowired
    public void setPokemonMapper(PokemonMapper pokemonMapper) {
        this.pokemonMapper = pokemonMapper;
    }

    @Autowired 
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Pokemon> getAllPokemon() {
        String sql = "SELECT pokemon.pokemon_id, pokemon.pokemon_name, " +
        "primary_type.pokemon_type_name AS pokemon_primary_type, " +
        "secondary_type.pokemon_type_name AS pokemon_secondary_type," +
        "pokemon.pokemon_hp, pokemon.pokemon_attack, pokemon.pokemon_defence, " +
        "pokemon.pokemon_special_attack, pokemon.pokemon_special_defence, " +
        "pokemon.pokemon_speed, pokemon.pokemon_total " +
        "FROM pokemon " +
        "INNER JOIN pokemonTypes AS primary_type " +
        "ON pokemon.pokemon_primary_type = primary_type.type_id " +
        "LEFT JOIN pokemonTypes AS secondary_type " +
        "ON pokemon.pokemon_secondary_type = secondary_type.type_id " +
        "ORDER BY pokemon.pokemon_id";
    
        List<Pokemon> getPokemon = jdbcTemplate.query(sql, pokemonMapper);

        for(Pokemon pokemon : getPokemon) {
            this.setTypeMatchups(pokemon);
        }
    
        return getPokemon;
    }

    public Pokemon getPokemon(String pokemonName) {
        String sql = "SELECT pokemon.pokemon_id, pokemon.pokemon_name, " +
        "type_one.pokemon_type_name AS pokemon_primary_type, " +
        "type_two.pokemon_type_name AS pokemon_secondary_type, " + 
        "pokemon.pokemon_hp, " +
        "pokemon.pokemon_attack, pokemon.pokemon_defence, pokemon.pokemon_special_attack, " +
        "pokemon.pokemon_special_defence, pokemon.pokemon_speed, pokemon.pokemon_total " +
        "FROM pokemon " + 
        "INNER JOIN pokemonTypes AS type_one " +
        "ON pokemon.pokemon_primary_type = type_one.type_id " +
        "LEFT JOIN pokemonTypes AS type_two " +
        "ON pokemon.pokemon_secondary_type = type_two.type_id " +
        "WHERE pokemon.pokemon_name = ?";

        try {
            Pokemon pokemon = jdbcTemplate.queryForObject(sql, pokemonMapper, pokemonName);
            setTypeMatchups(pokemon);
            return pokemon;
        } catch(EmptyResultDataAccessException e) {
            throw new PokemonDoesNotExistException(pokemonName);
        }
    }

    public void createPokemon(Pokemon pokemon) {
        try {
            // Database stores type as id, convert user String to ID
            String getType = "SELECT type_id FROM pokemonTypes " +
            "WHERE pokemon_type_name = ?";

            int primaryPokemonType = jdbcTemplate.queryForObject(getType, Integer.class,
            pokemon.getPokemonPrimaryType());
            // Integer object, Null for DB if no secondary type
            Integer secondaryPokemonType = null; 

            if(pokemon.getPokemonSecondaryType() != null) {
                secondaryPokemonType = jdbcTemplate.queryForObject(getType, Integer.class,
                pokemon.getPokemonSecondaryType());
            }

            // Future refactor, remove type id and keep names
            String sql = "INSERT INTO pokemon (pokemon_id, pokemon_name, pokemon_primary_type, " +
            "pokemon_secondary_type, pokemon_hp, pokemon_attack, pokemon_defence, " + 
            "pokemon_special_attack, pokemon_special_defence, pokemon_speed, pokemon_total) " + 
            "VALUES(?,?,?,?,?,?,?,?,?,?,?)";

            jdbcTemplate.update(sql, pokemon.getPokedexID(), pokemon.getPokemonName(),
            primaryPokemonType, secondaryPokemonType, pokemon.getHp(),
            pokemon.getAttack(), pokemon.getDefence(), pokemon.getSpecialAttack(),
            pokemon.getSpecialDefence(), pokemon.getSpeed(), pokemon.getTotal());

        } catch(DuplicateKeyException e1) {
            throw new PokemonAlreadyExistsException("Pokemon " + pokemon.getPokedexID() + " already exists");
        } catch(EmptyResultDataAccessException e2) {
            throw new PokemonTypeDoesNotExistException("Pokemon type " + 
            pokemon.getPokemonPrimaryType() + " or " + 
            pokemon.getPokemonSecondaryType() + " does not exist"); 
        }
                
    }

    public void editPokemon(String pokemonName, Pokemon pokemon) {
        String findTypeSql = "SELECT type_id FROM pokemonTypes WHERE pokemon_type_name = ?";
        int primaryTypeID = 0;
        Integer secondaryTypeID = null;

        try {
            primaryTypeID = jdbcTemplate.queryForObject(findTypeSql, 
            Integer.class, pokemon.getPokemonPrimaryType());
        
        } catch (EmptyResultDataAccessException e1) {
            throw new PokemonTypeDoesNotExistException(pokemon.getPokemonPrimaryType() + " does not exist");
        }
        
        try {
            if(pokemon.getPokemonSecondaryType() != null) {
                secondaryTypeID = jdbcTemplate.queryForObject(findTypeSql, 
                Integer.class, pokemon.getPokemonSecondaryType());
            }
        } catch(EmptyResultDataAccessException e2) {
            throw new PokemonTypeDoesNotExistException(pokemon.getPokemonPrimaryType() + " does not exist");
        }
        
        String sql = "UPDATE pokemon " +
        "SET pokemon_id = ?, pokemon_name = ?, pokemon_primary_type = ?, " +
        "pokemon_secondary_type = ?, pokemon_hp = ?, pokemon_attack = ?, " + 
        "pokemon_defence = ?, pokemon_special_attack = ?, pokemon_special_defence = ?, " +
        "pokemon_speed = ?, pokemon_total = ? " +
        "WHERE pokemon_name = ?";

        try {
            jdbcTemplate.queryForObject("SELECT * FROM pokemon WHERE pokemon_name = ?", pokemonMapper, pokemonName);
            jdbcTemplate.update(sql, pokemon.getPokedexID(), pokemon.getPokemonName(),
            primaryTypeID, secondaryTypeID, pokemon.getHp(), pokemon.getAttack(),
            pokemon.getDefence(), pokemon.getSpecialAttack(), pokemon.getSpecialDefence(),
            pokemon.getSpeed(), pokemon.getTotal(), pokemonName);
        } catch(EmptyResultDataAccessException e3) {
            throw new PokemonDoesNotExistException(pokemonName);
        }
        
    }

    public void deletePokemon(String pokemonName) {
        try {
            jdbcTemplate.queryForObject("SELECT * FROM pokemon WHERE pokemon_name = ?", pokemonMapper, pokemonName);
            String sql = "DELETE FROM pokemon WHERE pokemon_name = ?";
            jdbcTemplate.update(sql, pokemonName);  
        } catch(EmptyResultDataAccessException e) {
            throw new PokemonDoesNotExistException(pokemonName);
        }
        
    }

    public void setTypeMatchups(Pokemon pokemon) {
        String primaryType = pokemon.getPokemonPrimaryType();
        if(pokemon.getPokemonSecondaryType() == null) {
            pokemon.setWeaknesses(typeChartDAO.getWeaknesses(primaryType));
            pokemon.setResistances(typeChartDAO.getResistances(primaryType));
            pokemon.setImmunities(typeChartDAO.getImmunities(primaryType));
        } else {
            String secondaryType = pokemon.getPokemonSecondaryType();
            pokemon.setWeaknesses(typeChartDAO.getWeaknesses(primaryType, secondaryType));
            pokemon.setResistances(typeChartDAO.getResistances(primaryType, secondaryType));
            pokemon.setImmunities(typeChartDAO.getImmunities(primaryType, secondaryType));
        }
    }

}