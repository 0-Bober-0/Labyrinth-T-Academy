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

class BFSSolverTest {

    private BFSSolver solver;
    private Maze simpleMaze;
    private Maze multiplePathMaze;

    @BeforeEach
    void setUp() {
        solver = new BFSSolver();

        List<List<CellType>> simpleGrid = new ArrayList<>();
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.PATH));
        simpleGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        simpleMaze = new Maze(simpleGrid);

        List<List<CellType>> multiplePathGrid = new ArrayList<>();
        multiplePathGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        multiplePathGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.WALL, CellType.PATH));
        multiplePathGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        multiplePathGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL));
        multiplePathGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        multiplePathMaze = new Maze(multiplePathGrid);
    }

    @Test
    @DisplayName("BFS: Нахождение кратчайшего пути в невзвешенном графе")
    void findShortestPathInUnweightedGraph() {
        Point start = new Point(0, 0);
        Point end = new Point(3, 4);

        Optional<MazePath> path = solver.solve(multiplePathMaze, start, end);

        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertEquals(8, mazePath.points().size());
    }

    @Test
    @DisplayName("BFS: Поиск в ширину - проверка порядка обхода")
    void testBreadthFirstSearchOrder() {
        List<List<CellType>> orderTestGrid = new ArrayList<>();
        orderTestGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        orderTestGrid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH));
        orderTestGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        orderTestGrid.add(List.of(CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL));
        orderTestGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH));
        Maze orderTestMaze = new Maze(orderTestGrid);

        Point start = new Point(0, 0);
        Point end = new Point(3, 4);

        Optional<MazePath> path = solver.solve(orderTestMaze, start, end);

        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        List<Point> points = mazePath.points();

        boolean goesLeft = false;
        for (Point point : points) {
            if (point.x() == 0 && point.y() > 0) {
                goesLeft = true;
                break;
            }
        }
        assertTrue(goesLeft, "BFS should find the shorter left path");
    }

    @Test
    @DisplayName("BFS: Обработка большого количества соседей")
    void handleMultipleNeighbors() {
        List<List<CellType>> openGrid = new ArrayList<>();
        openGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        openGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        openGrid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        Maze openMaze = new Maze(openGrid);

        Point start = new Point(1, 1);
        Point end = new Point(2, 2);

        Optional<MazePath> path = solver.solve(openMaze, start, end);

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue(mazePath.points().size() >= 2);
    }

    @Test
    @DisplayName("BFS: Эффективность на разреженных лабиринтах")
    void efficiencyOnSparseMazes() {
        List<List<CellType>> sparseGrid = createSparseMaze();
        Maze sparseMaze = new Maze(sparseGrid);

        Point start = new Point(1, 1);
        Point end = new Point(13, 13);

        long startTime = System.currentTimeMillis();
        Optional<MazePath> path = solver.solve(sparseMaze, start, end);
        long endTime = System.currentTimeMillis();

        assertTrue(path.isPresent());
        MazePath mazePath = path.orElseThrow(() -> new AssertionError("Expected path to be present"));
        assertTrue((endTime - startTime) < 1000, "BFS should handle sparse mazes efficiently");
    }

    private List<List<CellType>> createSparseMaze() {
        List<List<CellType>> grid = new ArrayList<>();

        for (int y = 0; y < 15; y++) {
            List<CellType> row = new ArrayList<>();
            for (int x = 0; x < 15; x++) {
                row.add(CellType.PATH);
            }
            grid.add(row);
        }

        for (int i = 0; i < 15 * 15 / 10; i++) {
            int x = (int) (Math.random() * (15 - 2)) + 1;
            int y = (int) (Math.random() * (15 - 2)) + 1;
            grid.get(y).set(x, CellType.WALL);
        }

        return grid;
    }
}
