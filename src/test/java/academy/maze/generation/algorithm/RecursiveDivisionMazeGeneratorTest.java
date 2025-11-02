package academy.maze.generation.algorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RecursiveDivisionMazeGeneratorTest {

    private MazeGeneratorRecursiveDivision generator;

    @BeforeEach
    void setUp() {
        generator = new MazeGeneratorRecursiveDivision(new Random(42));
    }

    @Test
    @DisplayName("Recursive Division: Генерация лабиринта с длинными коридорами")
    void generateMazeWithLongCorridors() {
        Maze maze = generator.generate(10, 10).orElse(null);

        assertNotNull(maze);

        int longHorizontalCorridors = countLongCorridors(maze, true);
        int longVerticalCorridors = countLongCorridors(maze, false);

        assertTrue(
                longHorizontalCorridors > 0 || longVerticalCorridors > 0,
                "Recursive division should create some long corridors");
    }

    @Test
    @DisplayName("Recursive Division: Проверка рекурсивной структуры")
    void testRecursiveStructure() {
        Maze maze = generator.generate(8, 8).orElse(null);

        assert maze != null;
        boolean hasPassages = checkWallPassages(maze);
        assertTrue(hasPassages, "Should have passages through dividing walls");
    }

    @Test
    @DisplayName("Recursive Division: Генерация квадратного лабиринта")
    void generateSquareMaze() {
        Maze maze = generator.generate(10, 10).orElse(null);

        assertNotNull(maze);
        assertTrue(maze.getWidth() == maze.getHeight() || Math.abs(maze.getWidth() - maze.getHeight()) <= 2);
    }

    @Test
    @DisplayName("Recursive Division: Генерация очень маленького лабиринта")
    void generateVerySmallMaze() {
        Maze maze = generator.generate(2, 2).orElse(null);

        assertNotNull(maze);
        boolean hasPath = false;
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                if (maze.isPassable(new Point(x, y))) {
                    hasPath = true;
                    break;
                }
            }
        }
        assertTrue(hasPath);
    }

    @Test
    @DisplayName("Recursive Division: Проверка границ лабиринта")
    void testMazeBoundaries() {
        Maze maze = generator.generate(12, 12).orElse(null);

        assert maze != null;
        List<List<CellType>> cells = maze.cells();
        int height = maze.getHeight();
        int width = maze.getWidth();

        for (int x = 0; x < width; x++) {
            assertEquals(CellType.WALL, cells.getFirst().get(x), "Top border should be wall");
            assertEquals(CellType.WALL, cells.get(height - 1).get(x), "Bottom border should be wall");
        }

        for (int y = 0; y < height; y++) {
            assertEquals(CellType.WALL, cells.get(y).getFirst(), "Left border should be wall");
            assertEquals(CellType.WALL, cells.get(y).get(width - 1), "Right border should be wall");
        }
    }

    private int countLongCorridors(Maze maze, boolean horizontal) {
        int longCorridors = 0;
        List<List<CellType>> cells = maze.cells();
        int height = maze.getHeight();
        int width = maze.getWidth();

        if (horizontal) {
            for (int y = 1; y < height - 1; y++) {
                int corridorLength = 0;
                List<CellType> row = cells.get(y);
                for (int x = 1; x < width - 1; x++) {
                    if (row.get(x) == CellType.PATH) {
                        corridorLength++;
                        if (corridorLength >= 3) {
                            longCorridors++;
                            break;
                        }
                    } else {
                        corridorLength = 0;
                    }
                }
            }
        } else {
            for (int x = 1; x < width - 1; x++) {
                int corridorLength = 0;
                for (int y = 1; y < height - 1; y++) {
                    if (cells.get(y).get(x) == CellType.PATH) {
                        corridorLength++;
                        if (corridorLength >= 3) {
                            longCorridors++;
                            break;
                        }
                    } else {
                        corridorLength = 0;
                    }
                }
            }
        }

        return longCorridors;
    }

    private boolean checkWallPassages(Maze maze) {
        List<List<CellType>> cells = maze.cells();
        int height = maze.getHeight();
        int width = maze.getWidth();

        for (int y = 2; y < height - 2; y += 2) {
            List<CellType> row = cells.get(y);
            for (int x = 2; x < width - 2; x += 2) {
                if (row.get(x) == CellType.WALL) {
                    int passageCount = 0;
                    if (cells.get(y - 1).get(x) == CellType.PATH) passageCount++;
                    if (cells.get(y + 1).get(x) == CellType.PATH) passageCount++;
                    if (cells.get(y).get(x - 1) == CellType.PATH) passageCount++;
                    if (cells.get(y).get(x + 1) == CellType.PATH) passageCount++;

                    if (passageCount >= 2) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
