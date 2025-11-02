package academy.maze.exception;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.util.ValidationUtils;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidationUtilsTest {

    @Test
    @DisplayName("Парсинг валидных координат")
    void parseValidPoint() {
        Point point = ValidationUtils.parsePoint("3,4");

        assertEquals(3, point.x());
        assertEquals(4, point.y());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "3", "3,4,5", "abc,def", "3,", ",4"})
    @DisplayName("Парсинг невалидных координат вызывает исключение")
    void parseInvalidPointThrowsException(String input) {
        assertThrows(Exception.class, () -> {
            ValidationUtils.parsePoint(input);
        });
    }

    @Test
    @DisplayName("Валидация точки в пределах лабиринта")
    void validatePointInMaze() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        Maze maze = new Maze(grid);
        Point validPoint = new Point(1, 1);

        assertDoesNotThrow(() -> {
            ValidationUtils.validatePointInMaze(maze, validPoint, "test");
        });
    }

    @Test
    @DisplayName("Валидация точки вне лабиринта вызывает исключение")
    void validatePointOutsideMazeThrowsException() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH));
        Maze maze = new Maze(grid);
        Point invalidPoint = new Point(5, 5);

        Exception exception = assertThrows(Exception.class, () -> {
            ValidationUtils.validatePointInMaze(maze, invalidPoint, "test");
        });

        assertTrue(exception.getMessage().contains("test"));
    }

    @Test
    @DisplayName("Валидация проходимости точки")
    void validatePassablePoint() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.WALL));
        grid.add(List.of(CellType.START, CellType.END));
        Maze maze = new Maze(grid);
        Point passablePoint = new Point(0, 1); // START

        assertDoesNotThrow(() -> {
            ValidationUtils.validatePointIsPassable(maze, passablePoint, "start");
        });
    }

    @Test
    @DisplayName("Валидация непроходимой точки вызывает исключение")
    void validateImpassablePointThrowsException() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.WALL));
        grid.add(List.of(CellType.START, CellType.END));
        Maze maze = new Maze(grid);
        Point impassablePoint = new Point(1, 0); // WALL

        Exception exception = assertThrows(Exception.class, () -> {
            ValidationUtils.validatePointIsPassable(maze, impassablePoint, "test");
        });

        assertTrue(exception.getMessage().contains("test"));
    }
}
