package io.github.kevin_puertos.EasyPokeAPI.pokemon;

import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.Ability;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.AbilityDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.PokemonAbility;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.PokemonAbilityId;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.PokemonSimpleDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.PokemonViewDetailDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.MovementDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.MovementType;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.Stats;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.StatsDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.PokemonTypeId;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.PokemonTypes;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.Type;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.TypeDto;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.assertj.core.api.Assertions.assertThat;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.*;

import static org.assertj.core.api.Assertions.from;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.intThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock
    private IPokemonRepository pokemonRepository;

    @Mock
    private IPokemonMapper pokemonMapper;


    @InjectMocks
    private PokemonService pokemonService;


    private Pokemon fearowPokemon;
    private PokemonViewDetailDto fearowDetailDtoTest;
    private PokemonSimpleDto fearowSimpleDtoTest;

    private Pokemon bulbasaurPokemon;
    private PokemonSimpleDto bulbasaurSimpleDtoTest;
    private PokemonViewDetailDto bulbasaurDetailDtoTest;

    @BeforeEach
    void setUp() {
        fearowPokemon = createFearowPokemon();
        fearowDetailDtoTest = createFearowDetailDto();
        fearowSimpleDtoTest = createFearowSimpleDto();

        bulbasaurSimpleDtoTest = createBulbasaurSimpleDto();
        bulbasaurDetailDtoTest = createBulbasaurDetailDto();
        bulbasaurPokemon = createBulbasaurPokemon();
    }

    private static @NonNull Set<PokemonAbility> abilities(Pokemon fearowPokemon) {
        Ability ability1 = new Ability("keen-eye","Whatever");
        Ability ability2 = new Ability("sniper","Strengthens critical hits to inflict 3× damage rather than 2×");

        Set<PokemonAbility> abilities = new HashSet<>();

        PokemonAbility pokemonAbility1 = new PokemonAbility(new PokemonAbilityId(22L,1,false,"keen-eye"), fearowPokemon,ability1);
        PokemonAbility pokemonAbility2 = new PokemonAbility(new PokemonAbilityId(22L,3,true,"sniper"), fearowPokemon,ability2);
        abilities.add(pokemonAbility1);
        abilities.add(pokemonAbility2);
        return abilities;
    }


    private static @NonNull Set<PokemonAbility> abilitiesBulbasaur (Pokemon bulbasaurTest){
        Ability ability1 = new Ability("overgrow","descritpion example ability1");
        Ability ability2 = new Ability("chlorophyll","descritpion example ability1");

        Set<PokemonAbility> abilities = new HashSet<>();

        PokemonAbility pokemonAbility1 = new PokemonAbility(new PokemonAbilityId(1L,1,false,"overgrow"), bulbasaurTest,ability1);
        PokemonAbility pokemonAbility2 = new PokemonAbility(new PokemonAbilityId(1L,3,true,"chlorophyll"), bulbasaurTest,ability2);
        abilities.add(pokemonAbility1);
        abilities.add(pokemonAbility2);
        return abilities;
    }

    private Pokemon createFearowPokemon(){
        //Crear  datos para los tests

        //Pokemon 1°
        Pokemon pokemonTest = new Pokemon();
        pokemonTest.id = 22L;
        pokemonTest.name = "fearow";
        pokemonTest.image_url ="https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/versions/generation-i/red-and-blue/22.png";

        //Types
        Set<PokemonTypes> pokemonTypes = new HashSet<>();

        Type type1 = new Type("normal", List.of());
        Type type2 = new Type("flying", List.of());

        PokemonTypes types1 = new PokemonTypes(new PokemonTypeId(22L,"normal",1),pokemonTest,type1);
        PokemonTypes types2 = new PokemonTypes(new PokemonTypeId(22L,"flying",2),pokemonTest,type2);

        pokemonTypes.add(types1);
        pokemonTypes.add(types2);


        //Abilities
        Set<PokemonAbility> abilities = abilities(pokemonTest);

        //Stats
        Stats stats = new Stats(pokemonTest,65L,90L,65L,61L,61L,100L);

        pokemonTest.setTypes(pokemonTypes);
        pokemonTest.setAbilities(abilities);
        pokemonTest.setStats(stats);
        return  pokemonTest;
    }

    private Pokemon createBulbasaurPokemon(){
        //Crear  datos para los tests

        //Pokemon 1°
        Pokemon bulbasaurTest = new Pokemon();
        bulbasaurTest.id = 1L;
        bulbasaurTest.name = "bulbasaur";
        bulbasaurTest.image_url ="sprite example";

        //Types
        Set<PokemonTypes> pokemonTypes = new HashSet<>();

        Type type1 = new Type("grass", List.of());
        Type type2 = new Type("poison", List.of());

        PokemonTypes types1 = new PokemonTypes(new PokemonTypeId(22L,"grass",1),bulbasaurPokemon,type1);
        PokemonTypes types2 = new PokemonTypes(new PokemonTypeId(22L,"poison",2),bulbasaurPokemon,type2);

        pokemonTypes.add(types1);
        pokemonTypes.add(types2);


        //Abilities
        Set<PokemonAbility> abilities = abilitiesBulbasaur(bulbasaurPokemon);

        //Stats
        Stats stats = new Stats(bulbasaurTest,45L,49L,49L,65L,65L,45L);

        bulbasaurTest.setTypes(pokemonTypes);
        bulbasaurTest.setAbilities(abilities);
        bulbasaurTest.setStats(stats);
        return  bulbasaurTest;
    }

    private PokemonViewDetailDto createFearowDetailDto(){
        TypeDto type1 = new TypeDto(1,"normal");
        TypeDto type2 = new TypeDto(2,"flying");

        AbilityDto ability1 = new AbilityDto("keen-eye",false,1,"Prevents accuracy from being lowered.");
        AbilityDto ability2 = new AbilityDto("sniper",true,3,"Strengthens critical hits to inflict 3× damage rather than 2×");

        MovementDto mov1 = new MovementDto(13L,"razor-wind", MovementType.SPECIAL,"Requires a turn to charge before attacking",0L,80L,10L,100L);

        StatsDto stats = new StatsDto(65L,90L,40L,65L,61L,100L);

        return new PokemonViewDetailDto(22L,"fearow","https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/22.png",List.of(type1,type2),List.of(ability1,ability2),stats,List.of(mov1));
    }

    private PokemonSimpleDto createFearowSimpleDto(){
        TypeDto type1 = new TypeDto(1,"normal");
        TypeDto type2 = new TypeDto(2,"flying");

        return new PokemonSimpleDto(22L,"fearow","",new StatsDto(65L,90L,40L,65L,61L,100L),List.of(type1,type2));
    }

    private PokemonViewDetailDto createBulbasaurDetailDto(){
        TypeDto type1 = new TypeDto(1,"grass");
        TypeDto type2 = new TypeDto(2,"poison");

        AbilityDto ability1 = new AbilityDto("overgrow",false,1,"Ability description 1");
        AbilityDto ability2 = new AbilityDto("chlorophyll",true,3,"Hidden ability description 2");

        MovementDto mov1 = new MovementDto(13L,"razor-leaf", MovementType.PHYSICAL,"Mov description example",0L,55L,25L,95L);

        StatsDto stats = new StatsDto(45L,49L,49L,65L,65L,45L);

        return new PokemonViewDetailDto(1L,"bulbasaur","Bulbasaur sprite example",List.of(type1,type2),List.of(ability1,ability2),stats,List.of(mov1));

    }

    private PokemonSimpleDto createBulbasaurSimpleDto(){
        TypeDto type1 = new TypeDto(1,"grass");
        TypeDto type2 = new TypeDto(2,"poison");

        return new PokemonSimpleDto(1L,"bulbasaur","",new StatsDto(45L,49L,49L,65L,65L,45L),List.of(type1,type2));
    }


    @Test
    void pokemonExistByName_shouldReturnTrue_whenExists() {
        // Arrange: el repositorio devuelve el Optional con Fearow
        // when() siempre se aplica a las dependencias de la clase que estamos probando, nunca a la misma clase
        when(pokemonRepository.findById(22L).isPresent()).thenReturn(true);

        // Act : Se ejecuta el método real
        boolean exists = pokemonService.pokemonExistByName("fearow");

        // Assert : Se verifica el resultado e interacción
        assertTrue(exists);
        verify(pokemonRepository).findByName("fearow");
    }

    @Test
    void pokemonExistById_shouldReturnTrue_whenExists() {

        // Arrange: el repositorio devuelve el Optional con Fearow
        when(pokemonRepository.findByName("fearow").isPresent()).thenReturn(true);

        // Act : Se ejecuta el método real
        boolean exists = pokemonService.pokemonExistById(22L);

        // Assert : Se verifica el resultado e interacción
        assertTrue(exists);
        verify(pokemonRepository).findById(22L);
    }

    @Test
    void pokemonExistById_shouldReturnFalse_whenDoesNotExist(){
    }

    @Test
    void getPokemonByName_shouldReturnPokemon_whenExists() {
        //Arrange
        when(pokemonRepository.findByName("fearow")).thenReturn(Optional.of(fearowPokemon));


        // Act
        Pokemon result = pokemonService.getPokemonByName("fearow");


        //Assert
        assertAll(
                () -> assertEquals(22L, result.getId()),
                () -> assertEquals("fearow", result.getName()),
                () -> assertEquals(2, result.getTypes().size()),
                () -> assertThat(result.getTypes()) //Obtengo el set de result
                        .hasSize(2) //Se espera que tenga dos tipos
                        .extracting( pt  -> pt.getType().getName()) // Obtengo el nombre de los tipos, pt -> PokemonType
                        .containsExactlyInAnyOrder("normal","flying"),//Se espera que contenga esos tipos sin importar el orden
                () -> assertEquals(2, result.getAbilities().size()), //Se espera que el set de habilidades tenga 2
                () -> assertEquals(100L, result.stats.getSpe()));


        verify(pokemonRepository).findByName("fearow");

    }

    @Test
    void viewPokemon_shouldReturnViewPokemon_whenExists() {
        //Arrange
        when(pokemonRepository.findByName("fearow")).thenReturn(Optional.of(fearowPokemon));
        when(pokemonMapper.pokemonToDetailDto(fearowPokemon)).thenReturn(fearowDetailDtoTest);


        //Act
        PokemonViewDetailDto result = pokemonService.viewPokemon("fearow");


        //Assert
        assertAll(
                () -> assertEquals(22L, result.id()),
                () -> assertEquals("fearow", result.name()),
                () -> assertEquals(2, result.types().size()),
                () -> assertThat(result.types()) //Obtengo el set de result
                        .hasSize(2)
                        .extracting(TypeDto::typeName).containsExactlyInAnyOrder("normal","flying"),
                () -> assertEquals(2, result.abilities().size()), //Se espera que el set de habilidades tenga 2
                () -> assertEquals(100L, result.stats().getSpe()));


        verify(pokemonRepository,times(1)).findByName("fearow");
        verify(pokemonMapper,times(1)).pokemonToDetailDto(fearowPokemon);
    }

    @Test
    void getAllPokemons_shouldReturnListOfAllPokemons_whenExists(){
        //Arrange
        ArrayList<PokemonSimpleDto> listSimple = new ArrayList<>();
        listSimple.add(bulbasaurSimpleDtoTest);
        listSimple.add(fearowSimpleDtoTest);

        List<Pokemon> listPokemon = List.of(bulbasaurPokemon,fearowPokemon);

        when(pokemonRepository.findAll(Sort.by(Sort.Direction.ASC,"id"))).thenReturn(listPokemon);
        when(pokemonMapper.pokemonsToListSimple(listPokemon)).thenReturn(listSimple);

        //Act
        ArrayList<PokemonSimpleDto> result =  pokemonService.getAllPokemons();

        //Assert
        assertThat(result).hasSize(2);

        assertThat(result)
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactly(bulbasaurSimpleDtoTest,fearowSimpleDtoTest);


        verify(pokemonRepository).findAll(Sort.by(Sort.Direction.ASC,"id"));
        verify(pokemonMapper).pokemonsToListSimple(listPokemon);



    }

    @Test
    void pokemonByName_shouldReturnPokemon_whenExists(){
        //Arrange
        when(pokemonRepository.findByName("fearow")).thenReturn(Optional.of(fearowPokemon));

        //Act
        pokemonService.pokemonByName("fearow");

        //Assert
        verify(pokemonRepository).findByName("fearow");
    }


}