package academy.maze.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MazeTest {

    @Test
    @DisplayName("Создание лабиринта с валидной сеткой")
    void createMazeWithValidGrid() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));
        grid.add(List.of(CellType.WALL, CellType.PATH, CellType.WALL));
        grid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));

        Maze maze = new Maze(grid);

        assertNotNull(maze.cells());
        assertEquals(3, maze.getHeight());
        assertEquals(3, maze.getWidth());
    }

    @Test
    @DisplayName("Проверка проходимости клеток")
    void testIsPassable() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.START, CellType.END));

        Maze maze = new Maze(grid);

        assertFalse(maze.isPassable(new Point(0, 0))); // WALL
        assertTrue(maze.isPassable(new Point(1, 0))); // PATH
        assertTrue(maze.isPassable(new Point(0, 1))); // START
        assertTrue(maze.isPassable(new Point(1, 1))); // END
    }

    @Test
    @DisplayName("Получение стоимости клеток")
    void testGetCost() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.ROUTE, CellType.START));

        Maze maze = new Maze(grid);

        assertEquals(Double.MAX_VALUE, maze.getCost(new Point(0, 0)));
        assertEquals(1.0, maze.getCost(new Point(1, 0)));
        assertEquals(1.0, maze.getCost(new Point(0, 1)));
        assertEquals(1.0, maze.getCost(new Point(1, 1)));
    }

    @Test
    @DisplayName("Проверка граничных условий")
    void testBoundaryConditions() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH));

        Maze maze = new Maze(grid);

        assertFalse(maze.isPassable(new Point(-1, 0)));
        assertFalse(maze.isPassable(new Point(0, -1)));
        assertFalse(maze.isPassable(new Point(2, 0)));
        assertFalse(maze.isPassable(new Point(0, 2)));
    }
}
