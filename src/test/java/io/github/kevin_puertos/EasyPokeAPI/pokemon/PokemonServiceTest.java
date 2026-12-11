package io.github.kevin_puertos.EasyPokeAPI.pokemon;

import io.github.kevin_puertos.EasyPokeAPI.HelpersFunctions;
import io.github.kevin_puertos.EasyPokeAPI.client.service.IPokeApiClient;
import io.github.kevin_puertos.EasyPokeAPI.exception.exeptions.InvalidJSON;
import io.github.kevin_puertos.EasyPokeAPI.exception.exeptions.ResourceNotFound;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.ability.*;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.PokemonLoadDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.PokemonSimpleDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.dto.PokemonViewDetailDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.IMovementService;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.MovementDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.movements.MovementType;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.IStatsMapper;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.Stats;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.stats.StatsDto;
import io.github.kevin_puertos.EasyPokeAPI.pokemon.type.*;
import org.hibernate.mapping.Any;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.assertj.core.api.Assertions.assertThat;

import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
    private  IPokemonMapper pokemonMapper ;

    @Mock
    private  IPokeApiClient pokeApiClient;

    @Mock
    private IMovementService movementService ;

    @Mock
    private IAbilityService abilityService;

    @Mock
    private ITypeService typeService;

    @Mock
    private  IStatsMapper statsMapper;

    @Spy
    private HelpersFunctions helpersFunctions;

    //Para evitar errores se usa un objeto de ObjectMapper real, tambien se asume que funciona bien
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private PokemonService pokemonService;


    private Pokemon fearowPokemon;
    private PokemonViewDetailDto fearowDetailDtoTest;
    private PokemonSimpleDto fearowSimpleDtoTest;

    private Pokemon bulbasaurPokemon;
    private PokemonSimpleDto bulbasaurSimpleDtoTest;
    private PokemonViewDetailDto bulbasaurDetailDtoTest;
    private PokemonLoadDto bulbasaurLoadDto;

    @BeforeEach
    void setUp() {
        fearowPokemon = createFearowPokemon();
        fearowDetailDtoTest = createFearowDetailDto();
        fearowSimpleDtoTest = createFearowSimpleDto();

        bulbasaurSimpleDtoTest = createBulbasaurSimpleDto();
        bulbasaurDetailDtoTest = createBulbasaurDetailDto();
        bulbasaurPokemon = createBulbasaurPokemon();
        bulbasaurLoadDto = createBulbasaurLoadDto();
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

    private static @NonNull List<AbilityDto> abilitiesBulbasaurList (){

        List<AbilityDto> abilities = new ArrayList<>();

        AbilityDto pokemonAbility1 = new AbilityDto("overgrow",false,1,"descritpion example ability1");
        AbilityDto pokemonAbility2 = new AbilityDto("chlorophyll",true,3,"descritpion example ability2");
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


    private String loadBulbasaurJson() throws IOException {

        try (InputStream input = getClass()
                .getResourceAsStream("/pokemon/bulbasaur.json")) {

            return new String(
                    Objects.requireNonNull(input).readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private String loadInvalidBulbasaurJson() throws IOException {

        try (InputStream input = getClass()
                .getResourceAsStream("/pokemon/invalidBulbasaur.json")) {

            return new String(
                    Objects.requireNonNull(input).readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }



    private String loadPokeApiAllPokemonsJson() throws IOException {

        try (InputStream input = getClass()
                .getResourceAsStream("/pokemon/pokeApiAllPokemons.json")) {

            return new String(
                    Objects.requireNonNull(input).readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }


    private PokemonLoadDto createBulbasaurLoadDto(){
        //Crear  datos para los tests

        //Pokemon 1°

        //Types
        List<TypeDto> pokemonTypes = new ArrayList<>();

        TypeDto type1 = new TypeDto(1,"grass");
        TypeDto type2 = new TypeDto(2,"poison");

        pokemonTypes.add(type1);
        pokemonTypes.add(type2);

        //Abilities
        List<AbilityDto> abilities = abilitiesBulbasaurList();



        return new PokemonLoadDto(
                1L,
                "bulbasaur",
                "",
                pokemonTypes,
                abilities,
                new StatsDto(45L,49L,49L,65L,65L,45L),
                List.of());
    }

    @Test
    void pokemonExistByName_shouldReturnTrue_whenExists() {
        // Arrange:
        when(pokemonRepository.findByName(anyString())).thenReturn(Optional.of(fearowPokemon));

        // Act
        boolean exists = pokemonService.pokemonExistByName("fearow");

        // Assert
        assertTrue(exists);
        verify(pokemonRepository).findByName("fearow");
    }
    @Test
    void pokemonExistByName_shouldReturnFalse_whenNotExists() {
        // Arrange:
        when(pokemonRepository.findByName(anyString())).thenReturn(Optional.empty());

        // Act
        boolean exists = pokemonService.pokemonExistByName("fearow");

        // Assert
        assertFalse(exists);
        verify(pokemonRepository).findByName("fearow");
    }

    @Test
    void pokemonExistById_shouldReturnTrue_whenExists() {
        // Arrange
        when(pokemonRepository.findById(anyLong())).thenReturn(Optional.of(fearowPokemon));

        // Act
        boolean exists = pokemonService.pokemonExistById(22L);

        // Assert
        assertTrue(exists);
        verify(pokemonRepository).findById(22L);
    }

    @Test
    void pokemonExistById_shouldReturnFalse_whenDoesNotExist(){
        // Arrange
        when(pokemonRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act
        boolean exists = pokemonService.pokemonExistById(22L);

        // Assert
        assertFalse(exists);
        verify(pokemonRepository).findById(22L);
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
    void getPokemonByName_shouldRise404Error_whenPokemonNotExist(){
        //Arrange
        when(pokemonRepository.findByName(anyString())).thenReturn(Optional.empty());

        //Act
        ResourceNotFound exception = assertThrows(
                ResourceNotFound.class,
                () -> pokemonService.getPokemonByName("bulbasaur")
        );

        assertEquals("Pokemon Not Found",exception.getMessage());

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
    void getAllPokemons_shouldReturnaEmptyList_whenNotExistsPokemons(){
        //Arrange
        when(pokemonRepository.findAll(Sort.by(Sort.Direction.ASC,"id"))).thenReturn(new ArrayList<>());

        //Act
        ArrayList<PokemonSimpleDto> pokemonSimpleDtoArrayList = pokemonService.getAllPokemons();

        //Assert
        assertEquals(0,pokemonSimpleDtoArrayList.size());

    }
    
    @Test
    void pokemonViewDetailDtoById_shouldReturnViewPokemon_whenExists(){
        //Arrange
        when(pokemonRepository.findById(22L)).thenReturn(Optional.of(fearowPokemon));
        when(pokemonMapper.pokemonToDetailDto(fearowPokemon)).thenReturn(fearowDetailDtoTest);


        //Act
        PokemonViewDetailDto result = pokemonService.pokemonViewDetailDtoById(22L);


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


        verify(pokemonRepository,times(1)).findById(22L);
        verify(pokemonMapper,times(1)).pokemonToDetailDto(fearowPokemon);
    }

    @Test
    void pokemonViewDetailDtoById_shouldReturnPokemonSimpleDto_and_call_PokeApiClient_whenPokemonNotExists() throws IOException {

        // Arrange
        when(pokemonRepository.findById(1L))
                .thenReturn(Optional.empty());

        when(pokeApiClient.getPokemonJsonById(1L))
                .thenReturn(loadBulbasaurJson());

        when(statsMapper.pokemonStats(any()))
                .thenReturn(new Stats(bulbasaurPokemon,45L,49L,49L,65L,65L,45L));

        when(pokemonRepository.save(any(Pokemon.class)))
                .thenReturn(bulbasaurPokemon);

        when(pokemonMapper.pokemonToDetailDto(any(Pokemon.class)))
                .thenReturn(bulbasaurDetailDtoTest);

        // Act
        PokemonViewDetailDto result = pokemonService.pokemonViewDetailDtoById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(bulbasaurDetailDtoTest, result);

        verify(pokemonRepository).findById(1L);
        verify(pokeApiClient).getPokemonJsonById(1L);
        verify(pokemonRepository).save(any(Pokemon.class));
        verify(pokemonMapper).pokemonToDetailDto(any(Pokemon.class));
    }

    @Test
    void pokemonViewDetailDtoByName_shouldReturnViewPokemon_whenExists() {
        //Arrange
        when(pokemonRepository.findByName("fearow")).thenReturn(Optional.of(fearowPokemon));
        when(pokemonMapper.pokemonToDetailDto(fearowPokemon)).thenReturn(fearowDetailDtoTest);


        //Act
        PokemonViewDetailDto result = pokemonService.pokemonViewDetailDtoByName("fearow");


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
    void pokemonViewDetailDtoByName_shouldReturnPokemonSimpleDto_and_call_PokeApiClient_whenPokemonNotExists() throws IOException {
        //Arrange
        when(pokemonRepository.findByName("bulbasaur"))
                .thenReturn(Optional.empty());

        when(pokeApiClient.getPokemonJsonByName("bulbasaur"))
                .thenReturn(loadBulbasaurJson());

        when(statsMapper.pokemonStats(any(StatsDto.class)))
                .thenReturn(new Stats(bulbasaurPokemon,45L,49L,49L,65L,65L,45L));

        when(pokemonRepository.save(any(Pokemon.class)))
                .thenReturn(bulbasaurPokemon);

        when(pokemonMapper.pokemonToDetailDto(any(Pokemon.class)))
                .thenReturn(bulbasaurDetailDtoTest);

        //Act
        PokemonViewDetailDto result = pokemonService.pokemonViewDetailDtoByName("bulbasaur");

        // Assert
        assertNotNull(result);
        assertEquals(bulbasaurDetailDtoTest, result);

        verify(pokemonRepository).findByName("bulbasaur");
        verify(pokeApiClient).getPokemonJsonByName("bulbasaur");
        verify(pokemonRepository).save(any(Pokemon.class));
        verify(pokemonMapper).pokemonToDetailDto(any(Pokemon.class));
    }

    @Test
    void viewSimplePokemonById_shouldReturnPokemonSimpleDto (){

        // Arrange
        when(pokemonRepository.findById(22L)).thenReturn(Optional.of(fearowPokemon));
        when(pokemonMapper.pokemonToSimpleDto(fearowPokemon)).thenReturn(fearowSimpleDtoTest);

        //Act
        pokemonService.viewSimplePokemonByid(22L);

        //Assert
        verify(pokemonRepository).findById(22L);
        verify(pokemonMapper).pokemonToSimpleDto(fearowPokemon);

    }

    @Test
    void viewSimplePokemonById_shouldReturnPokemonSimpleDto_and_call_PokeApiClient_whenPokemonNotExists() throws IOException {

        // Arrange
        when(pokemonRepository.findById(1L))
                .thenReturn(Optional.empty());

        when(pokeApiClient.getPokemonJsonById(1L))
                .thenReturn(loadBulbasaurJson());

        when(statsMapper.pokemonStats(any()))
                .thenReturn(new Stats(bulbasaurPokemon,45L,49L,49L,65L,65L,45L));

        when(pokemonRepository.save(any(Pokemon.class)))
                .thenReturn(bulbasaurPokemon);

        when(pokemonMapper.pokemonToSimpleDto(any(Pokemon.class)))
                .thenReturn(bulbasaurSimpleDtoTest);

        // Act
        PokemonSimpleDto result = pokemonService.viewSimplePokemonByid(1L);

        // Assert
        assertNotNull(result);
        assertEquals(bulbasaurSimpleDtoTest, result);

        verify(pokemonRepository).findById(1L);
        verify(pokeApiClient).getPokemonJsonById(1L);
        verify(pokemonRepository).save(any(Pokemon.class));
        verify(pokemonMapper).pokemonToSimpleDto(any(Pokemon.class));
    }

    @Test
    void viewSimplePokemonByName_shouldReturnPokemonSimpleDto (){

        // Arrange
        when(pokemonRepository.findByName("fearow")).thenReturn(Optional.of(fearowPokemon));
        when(pokemonMapper.pokemonToSimpleDto(fearowPokemon)).thenReturn(fearowSimpleDtoTest);

        //Act
        pokemonService.viewSimplePokemonByName("fearow");

        //Assert
        verify(pokemonRepository).findByName("fearow");
        verify(pokemonMapper).pokemonToSimpleDto(fearowPokemon);

    }

    @Test
    void viewSimplePokemonByName_shouldReturnPokemonSimpleDto_and_call_PokeApiClient_whenPokemonNotExists() throws IOException {

        // Arrange
        when(pokemonRepository.findByName("bulbasaur"))
                .thenReturn(Optional.empty());

        when(pokeApiClient.getPokemonJsonByName("bulbasaur"))
                .thenReturn(loadBulbasaurJson());

        when(statsMapper.pokemonStats(any()))
                .thenReturn(new Stats(bulbasaurPokemon,45L,49L,49L,65L,65L,45L));

        when(pokemonRepository.save(any(Pokemon.class)))
                .thenReturn(bulbasaurPokemon);

        when(pokemonMapper.pokemonToSimpleDto(any(Pokemon.class)))
                .thenReturn(bulbasaurSimpleDtoTest);

        // Act
        PokemonSimpleDto result = pokemonService.viewSimplePokemonByName("bulbasaur");

        // Assert
        assertNotNull(result);
        assertEquals(bulbasaurSimpleDtoTest, result);

        verify(pokemonRepository).findByName("bulbasaur");
        verify(pokeApiClient).getPokemonJsonByName("bulbasaur");
        verify(pokemonRepository).save(any(Pokemon.class));
        verify(pokemonMapper).pokemonToSimpleDto(any(Pokemon.class));
    }


    @Test
    void loadAllPokemons_shouldLoadAllPokemonInBd_whenNotExist() throws IOException {
        //Arrange

        when(pokeApiClient.getAllPokemons()).thenReturn(loadPokeApiAllPokemonsJson());

        when(pokemonRepository.findByName(anyString())).thenReturn(Optional.empty());

        when(pokeApiClient.getPokemonJsonByName(anyString())).thenReturn(loadBulbasaurJson());

        when(statsMapper.pokemonStats(any()))
                .thenReturn(new Stats(bulbasaurPokemon,45L,49L,49L,65L,65L,45L));

        //Act
        pokemonService.loadAllPokemons();

        //Assert
        verify(pokeApiClient).getAllPokemons();
        verify(pokemonRepository).findByName("bulbasaur");
        verify(pokeApiClient).getPokemonJsonByName("bulbasaur");
        verify(pokemonRepository).save(any(Pokemon.class));
    }

    @Test
    void createPokemonLoadDto_shouldReturnAPokemonLoadDto_whenDataIsValid() throws IOException {
        //Arrange
        List<TypeDto> pokemonTypes = new ArrayList<>();

        TypeDto type1 = new TypeDto(1,"grass");
        TypeDto type2 = new TypeDto(2,"poison");

        pokemonTypes.add(type1);
        pokemonTypes.add(type2);



        when(abilityService.processAbilities(any(JsonNode.class))).thenReturn(abilitiesBulbasaurList());

        when(typeService.processTypes(any(JsonNode.class))).thenReturn(pokemonTypes);

        when(movementService.processMovements(any(JsonNode.class))).thenReturn(List.of(new MovementDto(13L,"razor-wind",MovementType.SPECIAL,"Requires a turn to charge before attacking.",0L,80L,10L,100L)));

        //Act
        PokemonLoadDto result = pokemonService.createPokemonLoadDto(loadBulbasaurJson());


        //Assert
        assertAll(
                () -> assertEquals(1,result.id()),
                () -> assertEquals("bulbasaur", result.name()),
                () -> assertEquals(2, result.types().size()),
                () -> assertThat(result.types())
                        .hasSize(2)
                        .extracting(TypeDto::typeName).containsExactlyInAnyOrder("grass","poison"),
                () -> assertEquals(2, result.abilities().size()),
                () -> assertEquals(45L, result.stats().getSpe()));

    }

    @Test
    void createPokemonLoadDto_shouldReturnAnError_whenDataIsInvalid() throws IOException {

        //Act
        InvalidJSON exception = assertThrows(
                InvalidJSON.class,
                () -> pokemonService.createPokemonLoadDto(loadInvalidBulbasaurJson())
        );

        //Assert
        assertEquals("The JSON is missing required fields: id, name, abilities",exception.getMessage());

    }
}