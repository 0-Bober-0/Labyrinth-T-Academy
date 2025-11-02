package academy.maze.solving.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.solving.Solver;
import academy.maze.solving.SolverFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MazeSolverTest {

    private Maze simpleMaze;
    private Maze impossibleMaze;

    @BeforeEach
    void setUp() {
        List<List<CellType>> simpleGrid = new ArrayList<>();
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleMaze = new Maze(simpleGrid);

        List<List<CellType>> impossibleGrid = new ArrayList<>();
        impossibleGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        impossibleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));
        impossibleGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        impossibleMaze = new Maze(impossibleGrid);
    }

    @ParameterizedTest
    @CsvSource({"astar", "dijkstra", "bfs", "bellman_ford"})
    @DisplayName("Нахождение пути в проходимом лабиринте")
    void findPathInSolvableMaze(String algorithm) {
        Solver solver = SolverFactory.createSolver(algorithm);
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent(), "Path should be found for algorithm: " + algorithm);
        MazePath mazePath =
                path.orElseThrow(() -> new AssertionError("Expected path to be present for algorithm: " + algorithm));
        assertTrue(mazePath.points().size() >= 2);
        assertEquals(start, mazePath.points().get(0));
        assertEquals(end, mazePath.points().get(mazePath.points().size() - 1));
    }

    @ParameterizedTest
    @CsvSource({"astar", "dijkstra", "bfs", "bellman_ford"})
    @DisplayName("Отсутствие пути в непроходимом лабиринте")
    void noPathInImpossibleMaze(String algorithm) {
        Solver solver = SolverFactory.createSolver(algorithm);
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(impossibleMaze, start, end);

        assertFalse(path.isPresent(), "No path should be found for algorithm: " + algorithm);
    }

    @Test
    @DisplayName("Поиск пути с непроходимыми точками")
    void findPathWithImpassablePoints() {
        Solver solver = SolverFactory.createSolver("bfs");
        Point wallPoint = new Point(1, 0); // WALL
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, wallPoint, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
    }

    @Test
    @DisplayName("Поиск пути с точками вне лабиринта")
    void findPathWithPointsOutsideMaze() {
        Solver solver = SolverFactory.createSolver("bfs");
        Point outsidePoint = new Point(10, 10);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, outsidePoint, end);

        assertFalse(path.isPresent());
    }

    @Test
    @DisplayName("Поиск оптимального пути в лабиринте с несколькими маршрутами")
    void findOptimalPathInMazeWithMultipleRoutes() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL));
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        Maze maze = new Maze(grid);

        Solver solver = SolverFactory.createSolver("astar");
        Point start = new Point(0, 0);
        Point end = new Point(3, 4);

        Optional<MazePath> path = solver.solve(maze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));

        assertTrue(mazePath.points().size() <= 14);
    }
}
