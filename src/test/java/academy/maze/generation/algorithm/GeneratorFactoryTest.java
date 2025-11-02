package academy.maze.generation.algorithm;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.maze.exception.MazeAlgorithmException;
import academy.maze.generation.Generator;
import academy.maze.generation.GeneratorFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GeneratorFactoryTest {

    @ParameterizedTest
    @CsvSource({
        "dfs, MazeGeneratorDFS",
        "prim, MazeGeneratorPrim",
        "kruskal, MazeGeneratorKruskal",
        "recursive, MazeGeneratorRecursiveDivision"
    })
    @DisplayName("Создание генераторов для поддерживаемых алгоритмов")
    void createSupportedGenerators(String algorithm, String expectedClassName) {
        Generator generator = GeneratorFactory.createGenerator(algorithm);

        assertNotNull(generator);
        assertEquals(expectedClassName, generator.getClass().getSimpleName());
    }

    @Test
    @DisplayName("Создание генератора для неизвестного алгоритма вызывает исключение")
    void createUnknownGeneratorThrowsException() {
        assertThrows(MazeAlgorithmException.class, () -> {
            GeneratorFactory.createGenerator("unknown");
        });
    }

    @Test
    @DisplayName("Создание генератора с регистронезависимыми названиями")
    void createGeneratorCaseInsensitive() {
        assertDoesNotThrow(() -> {
            Generator generator1 = GeneratorFactory.createGenerator("DFS");
            Generator generator2 = GeneratorFactory.createGenerator("dfs");
            Generator generator3 = GeneratorFactory.createGenerator("Dfs");

            assertNotNull(generator1);
            assertNotNull(generator2);
            assertNotNull(generator3);
        });
    }
}
