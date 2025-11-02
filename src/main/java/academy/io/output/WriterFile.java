package academy.io.output;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeIOException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Реализация MazeWriter для записи лабиринтов в файлы. */
@Slf4j
public class WriterFile implements MazeWriter {

    /**
     * Записывает лабиринт в файл.
     *
     * @param maze лабиринт для записи.
     * @param filePath путь к файлу.
     * @throws MazeIOException, если запись не удалась.
     */
    @Override
    public void writeMaze(@NotNull Maze maze, @NotNull String filePath) {
        log.info("Запись лабиринта в файл: {}", filePath);
        log.debug("Размер лабиринта: {}x{}", maze.getWidth(), maze.getHeight());

        String mazeContent = mazeToString(maze);
        try {
            Files.writeString(
                    Path.of(filePath), mazeContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new MazeIOException("Failed to write maze to file: " + filePath, e);
        }

        log.debug("Лабиринт успешно записан");
    }

    /**
     * Записывает решение лабиринта в файл.
     *
     * @param maze лабиринт.
     * @param path путь решения.
     * @param filePath путь к файлу.
     * @throws MazeIOException, если запись не удалась.
     */
    @Override
    public void writeSolution(@NotNull Maze maze, @NotNull MazePath path, @NotNull String filePath) {
        log.info("Запись решения в файл: {}", filePath);
        log.debug("Длина пути: {} точек", path.points().size());

        String solutionContent = mazeToStringWithPath(maze, path);
        try {
            Files.writeString(
                    Path.of(filePath),
                    solutionContent,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new MazeIOException("Failed to write solution to file: " + filePath, e);
        }

        log.debug("Решение успешно записано");
    }

    /**
     * Преобразует лабиринт в строковое представление.
     *
     * @param maze лабиринт.
     * @return строковое представление лабиринта.
     * @throws MazeIOException, если преобразование не удалось.
     */
    @Override
    public String mazeToString(@NotNull Maze maze) {
        StringBuilder sb = new StringBuilder();
        List<List<CellType>> cells = maze.cells();

        for (List<CellType> row : cells) {
            for (CellType cell : row) {
                sb.append(cell.getSymbol());
            }
            sb.append('\n');
        }

        return sb.toString();
    }

    /**
     * Преобразует лабиринт с путем решения в строковое представление.
     *
     * @param maze лабиринт.
     * @param path путь решения.
     * @return строковое представление лабиринта с путем решения.
     * @throws MazeIOException, если преобразование не удалось.
     */
    @Override
    public String mazeToStringWithPath(@NotNull Maze maze, @NotNull MazePath path) {
        List<List<CellType>> displayCells = copyCells(maze.cells());
        List<Point> points = path.points();

        if (!points.isEmpty()) {
            markPathOnGrid(displayCells, points);
        }

        return mazeToString(new Maze(displayCells));
    }

    /**
     * Отмечает путь на сетке.
     *
     * @param grid сетка лабиринта
     * @param points точки пути
     */
    private void markPathOnGrid(@NotNull List<List<CellType>> grid, @NotNull List<Point> points) {
        Point start = points.getFirst();
        grid.get(start.y()).set(start.x(), CellType.START);

        Point end = points.getLast();
        grid.get(end.y()).set(end.x(), CellType.END);

        for (int i = 1; i < points.size() - 1; i++) {
            Point point = points.get(i);
            grid.get(point.y()).set(point.x(), CellType.ROUTE);
        }
    }

    /**
     * Копирует сетку лабиринта.
     *
     * @param original оригинальная сетка
     * @return копия сетки
     */
    private List<List<CellType>> copyCells(@NotNull List<List<CellType>> original) {
        List<List<CellType>> copy = new ArrayList<>();
        for (List<CellType> row : original) {
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }
}
