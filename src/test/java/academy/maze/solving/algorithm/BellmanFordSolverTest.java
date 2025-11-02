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

class BellmanFordSolverTest {

    private BellmanFordSolver solver;
    private Maze simpleMaze;

    @BeforeEach
    void setUp() {
        solver = new BellmanFordSolver();

        List<List<CellType>> simpleGrid = new ArrayList<>();
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleMaze = new Maze(simpleGrid);
    }

    @Test
    @DisplayName("Bellman-Ford: Нахождение пути в стандартном лабиринте")
    void findPathInStandardMaze() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        List<Point> points = mazePath.points();

        assertEquals(start, points.getFirst());
        assertEquals(end, points.getLast());
        assertTrue(isPathValid(simpleMaze, points));
    }

    @Test
    @DisplayName("Bellman-Ford: Сравнение с другими алгоритмами")
    void compareWithOtherAlgorithms() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> bellmanPath = solver.solve(simpleMaze, start, end);
        Optional<MazePath> dijkstraPath = new DijkstraSolver().solve(simpleMaze, start, end);
        Optional<MazePath> bfsPath = new BFSSolver().solve(simpleMaze, start, end);

        assertTrue(bellmanPath.isPresent());
        assertTrue(dijkstraPath.isPresent());
        assertTrue(bfsPath.isPresent());

        MazePath bellmanMazePath =
                bellmanPath.orElseThrow(() -> new AssertionError("Expected Bellman path to be present"));
        MazePath dijkstraMazePath =
                dijkstraPath.orElseThrow(() -> new AssertionError("Expected Dijkstra path to be present"));
        MazePath bfsMazePath = bfsPath.orElseThrow(() -> new AssertionError("Expected BFS path to be present"));

        assertEquals(bellmanMazePath.points().size(), dijkstraMazePath.points().size());
        assertEquals(bellmanMazePath.points().size(), bfsMazePath.points().size());
    }

    @Test
    @DisplayName("Bellman-Ford: Обработка сложных графов")
    void handleComplexGraphs() {
        List<List<CellType>> complexGrid = new ArrayList<>();
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        Maze complexMaze = new Maze(complexGrid);

        Point start = new Point(0, 0);
        Point end = new Point(4, 4);

        Optional<MazePath> path = solver.solve(complexMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue(isPathValid(complexMaze, mazePath.points()));
    }

    @Test
    @DisplayName("Bellman-Ford: Производительность на средних лабиринтах")
    void performanceOnMediumMazes() {
        List<List<CellType>> mediumGrid = createMediumMaze();
        Maze mediumMaze = new Maze(mediumGrid);

        Point start = new Point(1, 1);
        Point end = new Point(8, 8);

        long startTime = System.currentTimeMillis();
        Optional<MazePath> path = solver.solve(mediumMaze, start, end);
        long endTime = System.currentTimeMillis();

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue((endTime - startTime) < 2000, "Bellman-Ford should complete within 2 seconds");
    }

    @Test
    @DisplayName("Bellman-Ford: Восстановление пути после многократной релаксации")
    void testPathReconstructionAfterMultipleRelaxations() {
        Point start = new Point(0, 2);
        Point end = new Point(2, 0);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));

        List<Point> points = mazePath.points();
        assertTrue(points.size() >= 5);

        for (int i = 1; i < points.size(); i++) {
            int dx = Math.abs(points.get(i).x() - points.get(i - 1).x());
            int dy = Math.abs(points.get(i).y() - points.get(i - 1).y());
            assertEquals(1, dx + dy, "Consecutive points should be adjacent");
        }
    }

    private boolean isPathValid(Maze maze, List<Point> path) {
        if (path.isEmpty()) return false;

        for (Point point : path) {
            if (!maze.isPassable(point)) {
                return false;
            }
        }

        for (int i = 1; i < path.size(); i++) {
            int dx = Math.abs(path.get(i).x() - path.get(i - 1).x());
            int dy = Math.abs(path.get(i).y() - path.get(i - 1).y());
            if (dx + dy != 1) {
                return false;
            }
        }

        return true;
    }

    private List<List<CellType>> createMediumMaze() {
        List<List<CellType>> grid = new ArrayList<>();
        for (int y = 0; y < 10; y++) {
            List<CellType> row = new ArrayList<>();
            for (int x = 0; x < 10; x++) {
                if (x == 0 || x == 10 - 1 || y == 0 || y == 10 - 1) {
                    row.add(CellType.WALL);
                } else if (x % 3 == 0 && y % 3 == 0) {
                    row.add(CellType.WALL);
                } else {
                    row.add(CellType.PATH);
                }
            }
            grid.add(row);
        }

        return grid;
    }
}
