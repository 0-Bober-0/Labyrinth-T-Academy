package academy.maze.generation.algorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrimMazeGeneratorTest {

    private MazeGeneratorPrim generator;

    @BeforeEach
    void setUp() {
        generator = new MazeGeneratorPrim(new Random(42));
    }

    @Test
    @DisplayName("Prim: Генерация стандартного лабиринта")
    void generateStandardMaze() {
        Maze maze = generator.generate(10, 10).orElse(null);

        assertNotNull(maze);
        assertTrue(maze.getWidth() > 0);
        assertTrue(maze.getHeight() > 0);

        int pathCellCount = countPathCells(maze);
        assertTrue(pathCellCount > 0);

        Point start = findFirstPathCell(maze);
        assertNotNull(start);
        int reachableCount = countReachableCells(maze, start);
        assertEquals(pathCellCount, reachableCount, "All path cells should be reachable in Prim's maze");
    }

    @Test
    @DisplayName("Prim: Генерация узкого лабиринта")
    void generateNarrowMaze() {
        Maze maze = generator.generate(2, 10).orElse(null);

        assertNotNull(maze);
        Point start = findStartPoint(maze);
        Point end = findEndPoint(maze);

        assertNotNull(start);
        assertNotNull(end);
    }

    @Test
    @DisplayName("Prim: Проверка равномерного распределения путей")
    void testUniformPathDistribution() {
        Maze maze = generator.generate(15, 15).orElse(null);

        int pathCellCount = countPathCells(maze);
        int totalCells = maze.getWidth() * maze.getHeight();
        double pathRatio = (double) pathCellCount / totalCells;

        assertTrue(pathRatio > 0.2 && pathRatio < 0.5, "Path ratio should be reasonable for Prim's algorithm");
    }

    @Test
    @DisplayName("Prim: Генерация большого лабиринта")
    void generateLargeMaze() {
        long startTime = System.currentTimeMillis();
        Maze maze = generator.generate(50, 50).orElse(null);
        long endTime = System.currentTimeMillis();

        assertNotNull(maze);

        assertTrue((endTime - startTime) < 5000, "Generation should complete within 5 seconds");

        int pathCellCount = countPathCells(maze);
        assertTrue(pathCellCount > 100, "Large maze should have many path cells");
    }

    private int countPathCells(Maze maze) {
        int count = 0;
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                if (maze.isPassable(new Point(x, y))) {
                    count++;
                }
            }
        }
        return count;
    }

    private Point findFirstPathCell(Maze maze) {
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                if (maze.isPassable(new Point(x, y))) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    private Point findStartPoint(Maze maze) {
        for (int x = 1; x < maze.getWidth() - 1; x++) {
            if (maze.isPassable(new Point(x, 1))) {
                return new Point(x, 1);
            }
        }
        return findFirstPathCell(maze);
    }

    private Point findEndPoint(Maze maze) {
        for (int x = 1; x < maze.getWidth() - 1; x++) {
            if (maze.isPassable(new Point(x, maze.getHeight() - 2))) {
                return new Point(x, maze.getHeight() - 2);
            }
        }
        return findFirstPathCell(maze);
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
}
