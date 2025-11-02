package academy.maze.generation.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KruskalMazeGeneratorTest {

    private MazeGeneratorKruskal generator;

    @BeforeEach
    void setUp() {
        generator = new MazeGeneratorKruskal(new Random(42));
    }

    @Test
    @DisplayName("Kruskal: Генерация лабиринта с минимальным остовным деревом")
    void generateMazeWithSpanningTree() {
        Maze maze = generator.generate(10, 10).orElse(null);

        assertNotNull(maze);

        Point start = findFirstPathCell(maze);
        assertNotNull(start);

        int totalPathCells = countPathCells(maze);
        int reachableCells = countReachableCells(maze, start);

        assertEquals(totalPathCells, reachableCells, "All path cells should be connected in Kruskal's maze");
    }

    @Test
    @DisplayName("Kruskal: Проверка структуры лабиринта")
    void testMazeStructure() {
        Maze maze = generator.generate(8, 8).orElse(null);

        assert maze != null;
        List<List<CellType>> cells = maze.cells();
        int isolatedWalls = countIsolatedWalls(cells);

        assertFalse(isolatedWalls > 0, "Should have some walls");
    }

    @Test
    @DisplayName("Kruskal: Генерация лабиринта с нечетными размерами")
    void generateMazeWithOddDimensions() {
        Maze maze = generator.generate(7, 9).orElse(null);

        assertNotNull(maze);
        assertTrue(maze.getWidth() > 0);
        assertTrue(maze.getHeight() > 0);

        int pathCells = countPathCells(maze);
        assertTrue(pathCells > 0);
    }

    @Test
    @DisplayName("Kruskal: Сравнение с другими алгоритмами")
    void compareWithOtherAlgorithms() {
        Maze kruskalMaze = generator.generate(10, 10).orElse(null);
        MazeGeneratorDFS dfsGenerator = new MazeGeneratorDFS(new Random(42));
        Maze dfsMaze = dfsGenerator.generate(10, 10).orElse(null);

        assert kruskalMaze != null;
        assert dfsMaze != null;
        assertNotEquals(getMazeSignature(kruskalMaze), getMazeSignature(dfsMaze));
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
        for (int y = 1; y < maze.getHeight() - 1; y += 2) {
            for (int x = 1; x < maze.getWidth() - 1; x += 2) {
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

    private int countIsolatedWalls(List<List<CellType>> cells) {
        int count = 0;
        for (int y = 1; y < cells.size() - 1; y++) {
            List<CellType> row = cells.get(y);
            for (int x = 1; x < row.size() - 1; x++) {
                if (row.get(x) == CellType.WALL) {
                    if (cells.get(y - 1).get(x) == CellType.WALL
                            && cells.get(y + 1).get(x) == CellType.WALL
                            && cells.get(y).get(x - 1) == CellType.WALL
                            && cells.get(y).get(x + 1) == CellType.WALL) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private String getMazeSignature(Maze maze) {
        StringBuilder signature = new StringBuilder();
        List<List<CellType>> cells = maze.cells();
        for (List<CellType> row : cells) {
            for (CellType cell : row) {
                signature.append(cell == CellType.PATH ? '1' : '0');
            }
        }
        return signature.toString();
    }
}
