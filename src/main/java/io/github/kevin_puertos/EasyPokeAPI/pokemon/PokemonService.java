package io.github.kevin_puertos.EasyPokeAPI.pokemon;

import io.github.kevin_puertos.EasyPokeAPI.client.service.IPokeApiClient;
import io.github.kevin_puertos.EasyPokeAPI.exception.exeptions.ResourceNotFound;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.AbilityDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.IAbilityService;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.*;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.ITypeService;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.TypeDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.IMovementService;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.MovementDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.IStatsMapper;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.StatsDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class PokemonService implements IPokemonService {

    private final ObjectMapper objectMapper;
    private final IPokemonMapper pokemonMapper;
    private final IPokeApiClient pokeApiClient;
    private final IPokemonRepository pokemonRepository;
    private final IAbilityService abilityService;
    private final ITypeService typeService;
    private final IMovementService movementService;
    private final IStatsMapper statsMapper;

    //Testeado - Falta negativo
    @Override
    public Boolean pokemonExistByName(String pokemonName) {
        return pokemonRepository.findByName(pokemonName).isPresent();
    }
    //Testeado - Falta negativo    @Override
    public Boolean pokemonExistById(Long Id) {
        return pokemonRepository.findById(Id).isPresent();
    }

    //Testeado - Falta negativo
    @Override
    public Pokemon getPokemonById(Long id) {
        return pokemonRepository.findById(id).orElseThrow(() -> new ResourceNotFound("Pokemon not found"));
    }
    //Testeado - Falta negativo
    @Override
    public Pokemon getPokemonByName(String name) {
        return pokemonRepository.findByName(name).orElseThrow(() -> new ResourceNotFound("Pokemon Not Found"));
    }

    //Teasteado - Falta negativo
    @Override
    @Transactional
    public PokemonViewDetailDto viewPokemon(String pokemonName) {
        return pokemonMapper.pokemonToDetailDto(this.pokemonByName(pokemonName));
    }

    @Override
    public StatsDto processStats(JsonNode root) {

        JsonNode stats = root.get("stats");

        StatsDto statsDto = new StatsDto();

        for (JsonNode item : stats) {

            String statName = item.get("stat").get("name").asString();

            switch (statName) {
                case "hp":
                    statsDto.setHp(item.get("base_stat").asLong());
                    break;
                case "attack":
                    statsDto.setAtk(item.get("base_stat").asLong());
                    break;
                case "defense":
                    statsDto.setDef(item.get("base_stat").asLong());
                    break;
                case "special-attack":
                    statsDto.setAtaEsp(item.get("base_stat").asLong());
                    break;
                case "special-defense":
                    statsDto.setDefEsp(item.get("base_stat").asLong());
                    break;
                case "speed":
                    statsDto.setSpe(item.get("base_stat").asLong());
                    break;
                default:
                    break;
            }
        }
        return statsDto;
    }

    //Testeado - Falta test negativo
    @Override
    public PokemonByType getPokemonByType(String type) {

        String json = pokeApiClient.getTypeJson(type);

        JsonNode root = objectMapper.readTree(json);


        List<PokemonWithTypeDto> pokemonWithtype = new ArrayList<>();

        String name = root.get("name").asString();

        JsonNode pokemon = root.get("pokemon");

        if (pokemon.isArray()) {

            for (JsonNode item : pokemon) {
                Long slot = item.get("slot").asLong();
                String pokemonName = item.get("pokemon").get("name").asString();

                PokemonWithTypeDto aux = new PokemonWithTypeDto(slot, pokemonName);

                pokemonWithtype.add(aux);

            }
        }
        return new PokemonByType(name, pokemonWithtype);
    }


    @Override
    public ArrayList<PokemonSimpleDto> getAllPokemons() {
        return pokemonMapper.pokemonsToListSimple(pokemonRepository.findAll(Sort.by(Sort.Direction.ASC,"id")));
    }

    @Override
    public void loadAllPokemons() {
    String json = pokeApiClient.getAllPokemons();

    JsonNode root = objectMapper.readTree(json);
    JsonNode results = root.get("results");

    if (results.isArray()){
        for(JsonNode item : results){

            String name = item.get("name").asString();

            if (!this.pokemonExistByName(name)) {
                String pokemonJson = pokeApiClient.getPokemonJsonByName(name);
                this.loadPokemon(this.createPokemonLoadDto(pokemonJson));
            }
        }
    }


    }

    @Override
    public PokemonLoadDto createPokemonLoadDto(String json) {

        JsonNode root = objectMapper.readTree(json);
        Long id = root.get("id").asLong();

        String name = root.get("name").asString();

        List<AbilityDto> abilitiesDtos = abilityService.processAbilities(root);

        StatsDto statDtos = processStats(root);

        String imageUrl = root.get("sprites").get("other").get("official-artwork").get("front_default").asString();

        List<TypeDto> typesDto = typeService.processTypes(root);

        List<MovementDto> movementDtos = movementService.processMovements(root);

        return new PokemonLoadDto(id, name, imageUrl, typesDto, abilitiesDtos, statDtos, movementDtos);
    }


    @Override
    public Pokemon loadPokemon(PokemonLoadDto pokemon) {

        Pokemon pokeToSave = new Pokemon();

        pokeToSave.setId(pokemon.id());
        pokeToSave.setName(pokemon.name());
        pokeToSave.setImage_url(pokemon.image_url());
        typeService.createRelation(pokemon, pokeToSave);
        movementService.createRelation(pokemon, pokeToSave);
        abilityService.createRelation(pokemon, pokeToSave);

        pokeToSave.setStats(statsMapper.pokemonStats(pokemon.stats()));
        pokeToSave.getStats().setPokemon(pokeToSave);
        return pokemonRepository.save(pokeToSave);
    }


    //Testeado - Falta test negativo
    @Override
    public Pokemon pokemonByName(String pokemonName) {
        return pokemonRepository.findByName(pokemonName)//Si existe retorna el pokemon
                .orElseGet(() -> {
                    //Si no encuentra el Pokemon entonces el optional está vacio y se ejecuta este bloque sin la necesidad de consultar dos veces la base de datos

                    String json = pokeApiClient.getPokemonJsonByName(pokemonName);
                    this.loadPokemon(this.createPokemonLoadDto(json));
                    return this.getPokemonByName(pokemonName);
                });
    }

    @Override
    public PokemonViewDetailDto pokemonViewDetailDtoById(Long id) {

        return pokemonMapper.pokemonToDetailDto(pokemonRepository.findById(id)
                .orElseGet( () ->{
                    String json = pokeApiClient.getPokemonJsonById(id);
                    PokemonLoadDto poke = this.createPokemonLoadDto(json);
                    return this.loadPokemon(poke);
                })

        );
    }

    @Override
    @Transactional
    public PokemonSimpleDto viewSimplePokemonByName(String pokemonName) {

        Pokemon pokemon = pokemonRepository.findByName(pokemonName)
                .orElseGet(() -> {
                    String json = pokeApiClient.getPokemonJsonByName(pokemonName);
                    PokemonLoadDto pokeToLoad = createPokemonLoadDto(json);
                    return this.loadPokemon(pokeToLoad);
                });
        return pokemonMapper.pokemonToSimpleDto(pokemon);
    }


    @Override
    public PokemonSimpleDto viewSimplePokemonByid(Long id) {
        Pokemon pokemon = pokemonRepository.findById(id)
                .orElseGet(() -> {
                    String json = pokeApiClient.getPokemonJsonById(id);
                    PokemonLoadDto pokeToLoad = createPokemonLoadDto(json);
                    return this.loadPokemon(pokeToLoad);
                });
        return pokemonMapper.pokemonToSimpleDto(pokemon);
    }





}
