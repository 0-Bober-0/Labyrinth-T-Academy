package academy.maze.solving.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DijkstraSolverTest {

    private DijkstraSolver solver;
    private Maze simpleMaze;
    private Maze weightedMaze;

    @BeforeEach
    void setUp() {
        solver = new DijkstraSolver();

        List<List<CellType>> simpleGrid = new ArrayList<>();
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleMaze = new Maze(simpleGrid);

        List<List<CellType>> weightedGrid = new ArrayList<>();
        weightedGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        weightedGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        weightedGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        weightedMaze = new Maze(weightedGrid);
    }

    @Test
    @DisplayName("Dijkstra: Нахождение кратчайшего пути")
    void findShortestPath() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        List<Point> points = mazePath.points();

        assertEquals(start, points.getFirst());
        assertEquals(end, points.getLast());

        assertTrue(points.size() <= 5);
    }

    @Test
    @DisplayName("Dijkstra: Сравнение с A* по длине пути")
    void comparePathLengthWithAStar() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> dijkstraPath = solver.solve(simpleMaze, start, end);
        Optional<MazePath> aStarPath = new AStarSolver().solve(simpleMaze, start, end);

        assertTrue(dijkstraPath.isPresent());
        assertTrue(aStarPath.isPresent());

        MazePath dijkstraMazePath =
                dijkstraPath.orElseThrow(() -> new AssertionError("Expected Dijkstra path to be present"));
        MazePath aStarMazePath = aStarPath.orElseThrow(() -> new AssertionError("Expected A* path to be present"));

        assertEquals(dijkstraMazePath.points().size(), aStarMazePath.points().size());
    }

    @Test
    @DisplayName("Dijkstra: Обработка тупиковых ситуаций")
    void handleDeadEnds() {
        List<List<CellType>> deadEndGrid = new ArrayList<>();
        deadEndGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.WALL));
        deadEndGrid.add(List.of(CellType.WALL, CellType.PATH, CellType.WALL));
        deadEndGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        Maze deadEndMaze = new Maze(deadEndGrid);

        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(deadEndMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue(mazePath.points().size() >= 5);
    }

    @Test
    @DisplayName("Dijkstra: Путь через узкий проход")
    void pathThroughNarrowPassage() {
        List<List<CellType>> narrowGrid = new ArrayList<>();
        narrowGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        narrowGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        narrowGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        Maze narrowMaze = new Maze(narrowGrid);

        Point start = new Point(0, 0);
        Point end = new Point(2, 0);

        Optional<MazePath> path = solver.solve(narrowMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue(mazePath.points().size() > 3);
    }

    @Test
    @DisplayName("Dijkstra: Восстановление пути")
    void testPathReconstruction() {
        Point start = new Point(0, 2);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));

        List<Point> points = mazePath.points();
        for (int i = 1; i < points.size(); i++) {
            int dx = Math.abs(points.get(i).x() - points.get(i - 1).x());
            int dy = Math.abs(points.get(i).y() - points.get(i - 1).y());
            assertEquals(1, dx + dy, "Consecutive points should be adjacent");
        }
    }
}
