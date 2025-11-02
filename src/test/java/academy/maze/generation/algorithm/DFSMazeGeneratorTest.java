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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DFSMazeGeneratorTest {

    private MazeGeneratorDFS generator;

    @BeforeEach
    void setUp() {
        generator = new MazeGeneratorDFS(new Random(42));
    }

    @Test
    @DisplayName("DFS: Генерация лабиринта 5x5")
    void generate5x5Maze() {
        Maze maze = generator.generate(5, 5).orElse(null);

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
        }
        assertTrue(hasPath);
    }

    @Test
    @DisplayName("DFS: Генерация минимального лабиринта 1x1")
    void generate1x1Maze() {
        Maze maze = generator.generate(1, 1).orElse(null);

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
    @DisplayName("DFS: Генерация прямоугольного лабиринта")
    void generateRectangularMaze() {
        Maze maze = generator.generate(8, 5).orElse(null);

        assertNotNull(maze);

        assertTrue(maze.getWidth() > 0);
        assertTrue(maze.getHeight() > 0);
    }

    @Test
    @DisplayName("DFS: Проверка связности лабиринта")
    void testMazeConnectivity() {
        Maze maze = generator.generate(10, 10).orElse(null);

        assert maze != null;
        Point start = findStartPoint(maze);
        assertNotNull(start, "Should find at least one path cell");

        int reachableCount = countReachableCells(maze, start);
        assertTrue(reachableCount > 1, "Maze should have multiple connected cells");
    }

    private Point findStartPoint(Maze maze) {
        for (int y = 1; y < maze.getHeight() - 1; y++) {
            for (int x = 1; x < maze.getWidth() - 1; x++) {
                if (maze.isPassable(new Point(x, y))) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    private int countReachableCells(Maze maze, Point start) {
        boolean[][] visited = new boolean[maze.getHeight()][maze.getWidth()];
        return dfsCount(maze, start, visited);
    }

    private int dfsCount(Maze maze, Point point, boolean[][] visited) {
        if (visited[point.y()][point.x()] || !maze.isPassable(point)) {
            return 0;
        }

        visited[point.y()][point.x()] = true;
        int count = 1;

        int[][] directions = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int[] dir : directions) {
            Point neighbor = new Point(point.x() + dir[0], point.y() + dir[1]);
            if (neighbor.x() >= 0
                    && neighbor.x() < maze.getWidth()
                    && neighbor.y() >= 0
                    && neighbor.y() < maze.getHeight()) {
                count += dfsCount(maze, neighbor, visited);
            }
        }

        return count;
    }

    @ParameterizedTest
    @CsvSource({"3, 3", "7, 7", "10, 10", "15, 15"})
    @DisplayName("DFS: Генерация лабиринтов разных размеров")
    void generateDifferentSizes(int width, int height) {
        Maze maze = generator.generate(width, height).orElse(null);

        assertNotNull(maze);
        List<List<CellType>> cells = maze.cells();

        for (int x = 0; x < maze.getWidth(); x++) {
            assertEquals(CellType.WALL, cells.getFirst().get(x), "Top border should be wall");
            assertEquals(CellType.WALL, cells.get(maze.getHeight() - 1).get(x), "Bottom border should be wall");
        }

        for (int y = 0; y < maze.getHeight(); y++) {
            assertEquals(CellType.WALL, cells.get(y).getFirst(), "Left border should be wall");
            assertEquals(CellType.WALL, cells.get(y).get(maze.getWidth() - 1), "Right border should be wall");
        }
    }
}
