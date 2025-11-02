package academy.maze;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.generation.Generator;
import academy.maze.generation.GeneratorFactory;
import academy.maze.solving.Solver;
import academy.maze.solving.SolverFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AlgorithmComparisonTest {

    private Random random;

    @BeforeEach
    void setUp() {
        random = new Random(42);
    }

    @Test
    @DisplayName("Сравнение всех алгоритмов решения")
    void compareAllSolvingAlgorithms() {
        Generator generator = GeneratorFactory.createGenerator("dfs");
        Maze maze = generator.generate(8, 8).orElse(null);

        assert maze != null;
        Point start = findStartPoint(maze);
        Point end = findEndPoint(maze);

        String[] algorithms = {"astar", "dijkstra", "bfs", "bellman_ford"};
        int[] pathLengths = new int[algorithms.length];

        for (int i = 0; i < algorithms.length; i++) {
            Solver solver = SolverFactory.createSolver(algorithms[i]);
            Optional<MazePath> path = solver.solve(maze, start, end);

            assertTrue(path.isPresent(), "Algorithm " + algorithms[i] + " should find a path");
            pathLengths[i] = path.orElseThrow().points().size();
        }

        for (int i = 1; i < pathLengths.length; i++) {
            assertEquals(pathLengths[0], pathLengths[i], "All algorithms should find paths of same length");
        }
    }

    @Test
    @DisplayName("Сравнение производительности алгоритмов решения")
    void compareSolvingAlgorithmPerformance() {
        Generator generator = GeneratorFactory.createGenerator("prim");
        Maze maze = generator.generate(15, 15).orElse(null);

        Point start = new Point(1, 1);
        Point end = new Point(13, 13);

        String[] algorithms = {"astar", "dijkstra", "bfs", "bellman_ford"};
        long[] times = new long[algorithms.length];

        for (int i = 0; i < algorithms.length; i++) {
            Solver solver = SolverFactory.createSolver(algorithms[i]);

            long startTime = System.currentTimeMillis();
            Optional<MazePath> path = solver.solve(maze, start, end);
            long endTime = System.currentTimeMillis();

            assertTrue(path.isPresent());
            times[i] = endTime - startTime;
        }

        assertTrue(times[0] < times[3] * 2, "A* should be faster than Bellman-Ford");
        assertTrue(times[2] < times[3] * 2, "BFS should be faster than Bellman-Ford");
    }

    @Test
    @DisplayName("Сравнение качества путей на лабиринте с несколькими маршрутами")
    void comparePathQualityOnMultiRouteMaze() {
        List<List<CellType>> grid = createMultiRouteMaze();
        Maze maze = new Maze(grid);

        Point start = new Point(0, 0);
        Point end = new Point(6, 6);

        Solver astar = SolverFactory.createSolver("astar");
        Solver dijkstra = SolverFactory.createSolver("dijkstra");

        Optional<MazePath> astarPath = astar.solve(maze, start, end);
        Optional<MazePath> dijkstraPath = dijkstra.solve(maze, start, end);

        assertTrue(astarPath.isPresent());
        assertTrue(dijkstraPath.isPresent());

        assertEquals(25, astarPath.orElseThrow().points().size());
        assertEquals(25, dijkstraPath.orElseThrow().points().size());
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

    private Point findEndPoint(Maze maze) {
        for (int y = maze.getHeight() - 2; y >= 1; y--) {
            for (int x = maze.getWidth() - 2; x >= 1; x--) {
                if (maze.isPassable(new Point(x, y))) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    private List<List<CellType>> createMultiRouteMaze() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH));
        grid.add(List.of(
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH));
        grid.add(List.of(
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH));
        grid.add(List.of(
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL));
        grid.add(List.of(
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH));
        grid.add(List.of(
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH));
        grid.add(List.of(
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH));
        return grid;
    }
}
