package academy.maze.solving.algorithm;

import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeSolvingException;
import academy.maze.solving.AbstractSolver;
import academy.maze.solving.Solver;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * Реализация алгоритма поиска в ширину (BFS) для поиска пути в лабиринте. Гарантирует нахождение кратчайшего пути в
 * невзвешенном графе.
 */
@Slf4j
public class BFSSolver extends AbstractSolver {

    /**
     * Решает лабиринт с использованием алгоритма поиска в ширину.
     *
     * @param maze лабиринт для решения
     * @param start начальная точка пути
     * @param end конечная точка пути
     * @return путь от start до end, если он существует, иначе Optional.empty()
     */
    @Override
    public Optional<MazePath> solve(@NotNull Maze maze, @NotNull Point start, @NotNull Point end) {
        log.info("Начало решения лабиринта алгоритмом BFS");
        log.debug("Точки: start={}, end={}", start, end);

        BFSData data =
                initializeBFSData(start).orElseThrow(() -> new MazeSolvingException("Failed to initialize BFS data"));

        return processBFSAlgorithm(maze, end, data);
    }

    /**
     * Инициализирует структуры данных для алгоритма BFS.
     *
     * @param start начальная точка
     * @return Optional с инициализированными данными BFS
     */
    private Optional<BFSData> initializeBFSData(@NotNull Point start) {
        log.debug("Инициализация структур BFS");

        try {
            Queue<Point> queue = new LinkedList<>();
            Map<Point, Point> cameFrom = new HashMap<>();
            Set<Point> visited = new HashSet<>();

            queue.offer(start);
            visited.add(start);
            cameFrom.put(start, null);

            return Optional.of(new BFSData(queue, cameFrom, visited));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных BFS", e);
            return Optional.empty();
        }
    }

    /**
     * Выполняет основной алгоритм BFS.
     *
     * @param maze лабиринт
     * @param end конечная точка
     * @param data данные BFS
     * @return путь, если найден, иначе Optional.empty()
     */
    private Optional<MazePath> processBFSAlgorithm(@NotNull Maze maze, @NotNull Point end, @NotNull BFSData data) {
        while (!data.queue.isEmpty()) {
            Point current = data.queue.poll();
            log.trace("Обработка точки: {}", current);

            if (current.equals(end)) {
                log.info("Конечная точка достигнута");
                return Optional.ofNullable(reconstructPath(data.cameFrom, end));
            }

            processNeighbors(maze, current, data);
        }

        log.warn("Путь не найден");
        return Optional.empty();
    }

    /**
     * Обрабатывает соседей текущей точки.
     *
     * @param maze лабиринт
     * @param current текущая точка
     * @param data данные BFS
     */
    private void processNeighbors(@NotNull Maze maze, @NotNull Point current, @NotNull BFSData data) {
        for (Point neighbor : Solver.getNeighbors(maze, current)) {
            if (!data.visited.contains(neighbor)) {
                visitNeighbor(neighbor, current, data);
            }
        }
    }

    /**
     * Обрабатывает посещение соседней точки.
     *
     * @param neighbor соседняя точка
     * @param current текущая точка
     * @param data данные BFS
     */
    private void visitNeighbor(@NotNull Point neighbor, @NotNull Point current, @NotNull BFSData data) {
        data.visited.add(neighbor);
        data.cameFrom.put(neighbor, current);
        data.queue.offer(neighbor);
    }

    /** Контейнер для данных алгоритма BFS. */
    private record BFSData(
            @NotNull Queue<Point> queue, @NotNull Map<Point, Point> cameFrom, @NotNull Set<Point> visited) {}
}
