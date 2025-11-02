package academy.maze.service.impl;

import academy.io.MazeIOFactory;
import academy.io.output.MazeWriter;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeSolvingException;
import academy.maze.exception.MazeValidationException;
import academy.maze.service.MazeSolvingService;
import academy.maze.solving.Solver;
import academy.maze.solving.SolverFactory;
import academy.util.ValidationUtils;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Реализация сервиса для решения лабиринта */
@Slf4j
@Builder
public class DefaultMazeSolvingService implements MazeSolvingService {

    /**
     * Решает лабиринт
     *
     * @param maze лабиринт
     * @param algorithm алгоритм
     * @param startPoint начальная точка
     * @param endPoint конечная точка
     * @return решенный лабиринт
     */
    @Override
    public MazePath solveMaze(Maze maze, String algorithm, Point startPoint, Point endPoint) {
        log.info("Решение лабиринта. Алгоритм: {}, точки: {} -> {}", algorithm, startPoint, endPoint);

        validatePoints(maze, startPoint, endPoint);
        log.debug("Точки валидированы успешно");

        Solver solver = SolverFactory.createSolver(algorithm);
        log.debug("Создан решатель: {}", solver.getClass().getSimpleName());

        log.info("Поиск пути...");
        return solver.solve(maze, startPoint, endPoint)
                .orElseThrow(() ->
                        new MazeSolvingException(String.format("No path found from %s to %s", startPoint, endPoint)));
    }

    /**
     * Записывает решение в файл или консоль
     *
     * @param maze лабиринт
     * @param path путь
     * @param outputPath путь к файлу
     * @param useUnicodeSymbols использовать ли юникодные символы
     */
    @Override
    public void handleSolution(Maze maze, MazePath path, String outputPath, boolean useUnicodeSymbols) {
        log.info("Путь найден! Длина: {}", path.points().size());

        CellType.setUseUnicode(useUnicodeSymbols);
        log.debug("Режим символов: {}", useUnicodeSymbols ? "Unicode" : "текстовый");

        MazeWriter writer = MazeIOFactory.createFileWriter();

        if (outputPath != null && !outputPath.isEmpty()) {
            log.info("Запись решения в файл: {}", outputPath);
            writer.writeSolution(maze, path, outputPath);
            log.info("Решение записано в файл: {}", outputPath);
        } else {
            log.debug("Вывод решения в консоль");
            String solution = writer.mazeToStringWithPath(maze, path);
            System.out.println(solution);
        }
    }

    /**
     * Валидирует точки
     *
     * @param maze лабиринт
     * @param startPoint начальная точка
     * @param endPoint конечная точка
     * @throws MazeValidationException если точки не валидны
     */
    private void validatePoints(@NotNull Maze maze, @NotNull Point startPoint, @NotNull Point endPoint) {
        ValidationUtils.validatePointInMaze(maze, startPoint, "start");
        ValidationUtils.validatePointInMaze(maze, endPoint, "end");
        ValidationUtils.validatePointIsPassable(maze, startPoint, "start");
        ValidationUtils.validatePointIsPassable(maze, endPoint, "end");

        if (startPoint.equals(endPoint)) {
            throw new MazeValidationException("Start and end points are the same");
        }
    }
}
