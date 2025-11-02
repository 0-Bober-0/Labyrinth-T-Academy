package academy.maze.solving.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AStarSolverTest {

    private AStarSolver solver;
    private Maze simpleMaze;
    private Maze complexMaze;
    private Maze impossibleMaze;

    @BeforeEach
    void setUp() {
        solver = new AStarSolver();

        List<List<CellType>> simpleGrid = new ArrayList<>();
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleMaze = new Maze(simpleGrid);

        List<List<CellType>> complexGrid = new ArrayList<>();
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        complexGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        complexGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL));
        complexGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        complexMaze = new Maze(complexGrid);

        List<List<CellType>> impossibleGrid = new ArrayList<>();
        impossibleGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        impossibleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));
        impossibleGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        impossibleMaze = new Maze(impossibleGrid);
    }

    @Test
    @DisplayName("A*: Нахождение пути в простом лабиринте")
    void findPathInSimpleMaze() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        List<Point> points = mazePath.points();

        assertEquals(start, points.getFirst());
        assertEquals(end, points.getLast());
        assertTrue(points.size() >= 3);
    }

    @Test
    @DisplayName("A*: Нахождение оптимального пути")
    void findOptimalPath() {
        Point start = new Point(0, 0);
        Point end = new Point(3, 4);

        Optional<MazePath> path = solver.solve(complexMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));

        assertEquals(14, mazePath.points().size());
    }

    @Test
    @DisplayName("A*: Отсутствие пути в непроходимом лабиринте")
    void noPathInImpossibleMaze() {
        Point start = new Point(0, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(impossibleMaze, start, end);

        assertFalse(path.isPresent());
    }

    @Test
    @DisplayName("A*: Путь длиной 1 клетка (старт = конец)")
    void pathWithSameStartAndEnd() {
        Point point = new Point(1, 0);

        Optional<MazePath> path = solver.solve(simpleMaze, point, point);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertEquals(1, mazePath.points().size());
        assertEquals(point, mazePath.points().getFirst());
    }

    @Test
    @DisplayName("A*: Путь с непроходимыми точками")
    void pathWithImpassablePoints() {
        Point wallPoint = new Point(1, 0);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, wallPoint, end);
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));

        assertTrue(path.isPresent());
    }

    @Test
    @DisplayName("A*: Эвристика Манхэттенского расстояния")
    void testManhattanHeuristic() {
        Point a = new Point(1, 1);
        Point b = new Point(4, 5);

        double expected = 7.0;

        Method method;
        try {
            method = AStarSolver.class.getDeclaredMethod("calculateHeuristic", Point.class, Point.class);
            method.setAccessible(true);
            double result = (Double) method.invoke(solver, a, b);
            assertEquals(expected, result, 0.001);
        } catch (Exception e) {
            fail("Failed to test heuristic calculation: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("A*: Обработка точек вне лабиринта")
    void handlePointsOutsideMaze() {
        Point outsidePoint = new Point(10, 10);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(simpleMaze, outsidePoint, end);

        assertFalse(path.isPresent());
    }

    @Test
    @DisplayName("A*: Производительность на большом лабиринте")
    void performanceOnLargeMaze() {
        List<List<CellType>> largeGrid = createLargeMaze();
        Maze largeMaze = new Maze(largeGrid);

        Point start = new Point(1, 1);
        Point end = new Point(18, 18);

        long startTime = System.currentTimeMillis();
        Optional<MazePath> path = solver.solve(largeMaze, start, end);
        long endTime = System.currentTimeMillis();

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue((endTime - startTime) < 1000, "A* should solve large maze within 1 second");
    }

    private List<List<CellType>> createLargeMaze() {
        List<List<CellType>> grid = new ArrayList<>();

        for (int y = 0; y < 20; y++) {
            List<CellType> row = new ArrayList<>();
            for (int x = 0; x < 20; x++) {
                if (x == 0 || x == 20 - 1 || y == 0 || y == 20 - 1) {
                    row.add(CellType.WALL);
                } else {
                    row.add(CellType.PATH);
                }
            }
            grid.add(row);
        }

        for (int y = 2; y < 20 - 2; y += 2) {
            for (int x = 2; x < 20 - 2; x += 2) {
                grid.get(y).set(x, CellType.WALL);
            }
        }

        return grid;
    }
}
