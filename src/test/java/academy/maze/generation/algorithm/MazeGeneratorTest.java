package academy.maze.generation.algorithm;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.generation.Generator;
import academy.maze.generation.GeneratorFactory;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MazeGeneratorTest {

    @ParameterizedTest
    @CsvSource({"dfs, 5, 5", "prim, 10, 10", "kruskal, 8, 8", "recursive, 7, 7"})
    @DisplayName("Генерация лабиринтов разных размеров различными алгоритмами")
    void generateMazesWithDifferentAlgorithms(String algorithm, int width, int height) {
        Generator generator = GeneratorFactory.createGenerator(algorithm);
        Maze maze = generator.generate(width, height).orElse(null);

        assertNotNull(maze);
        assertTrue(maze.getWidth() > 0);
        assertTrue(maze.getHeight() > 0);

        boolean hasPath = false;
        List<List<CellType>> cells = maze.cells();
        for (List<CellType> row : cells) {
            for (CellType cell : row) {
                if (cell == CellType.PATH) {
                    hasPath = true;
                    break;
                }
            }
            if (hasPath) break;
        }
        assertTrue(hasPath, "Maze should have at least one path cell");
    }

    @Test
    @DisplayName("Генерация минимального лабиринта 1x1")
    void generateTinyMaze() {
        Generator generator = GeneratorFactory.createGenerator("dfs");
        Maze maze = generator.generate(1, 1).orElse(null);

        assertNotNull(maze);
        assertTrue(maze.getWidth() >= 1);
        assertTrue(maze.getHeight() >= 1);
    }
}
