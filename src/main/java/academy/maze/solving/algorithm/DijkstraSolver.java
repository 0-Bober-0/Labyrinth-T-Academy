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

/** Реализация алгоритма Дейкстры для поиска пути в лабиринте с учетом стоимости поверхностей. */
@Slf4j
public class DijkstraSolver extends AbstractSolver {

    /**
     * Решает лабиринт, находя путь от начальной до конечной точки с использованием алгоритма Дейкстры.
     *
     * @param maze лабиринт для решения
     * @param start начальная точка пути
     * @param end конечная точка пути
     * @return путь от start до end, если он существует, иначе Optional.empty()
     */
    @Override
    public Optional<MazePath> solve(@NotNull Maze maze, @NotNull Point start, @NotNull Point end) {
        log.info("Начало решения лабиринта алгоритмом Дейкстры");
        log.debug("Точки: start={}, end={}", start, end);

        DijkstraData dataOpt = initializeDijkstraData(start)
                .orElseThrow(() -> new MazeSolvingException("Failed to initialize Dijkstra data"));

        return processDijkstraAlgorithm(maze, end, dataOpt);
    }

    /**
     * Инициализирует структуры данных для алгоритма Дейкстры.
     *
     * @param start начальная точка
     * @return Optional с инициализированными данными Дейкстры
     */
    private Optional<DijkstraData> initializeDijkstraData(@NotNull Point start) {
        Map<String, Object> structures = initializeStructures(start);

        try {
            @SuppressWarnings("unchecked")
            Map<Point, Double> distances = (Map<Point, Double>) structures.get("distances");
            @SuppressWarnings("unchecked")
            Map<Point, Point> predecessors = (Map<Point, Point>) structures.get("predecessors");
            @SuppressWarnings("unchecked")
            PriorityQueue<Point> queue = (PriorityQueue<Point>) structures.get("queue");

            return Optional.of(new DijkstraData(distances, predecessors, queue));
        } catch (ClassCastException e) {
            log.error("Ошибка приведения типов при инициализации данных Дейкстры", e);
            return Optional.empty();
        }
    }

    /**
     * Выполняет основной алгоритм Дейкстры.
     *
     * @param maze лабиринт
     * @param end конечная точка
     * @param data данные Дейкстры
     * @return путь, если найден, иначе Optional.empty()
     */
    private Optional<MazePath> processDijkstraAlgorithm(
            @NotNull Maze maze, @NotNull Point end, @NotNull DijkstraData data) {
        while (!data.queue.isEmpty()) {
            Point current = data.queue.poll();
            log.trace("Обработка точки: {}", current);

            if (current.equals(end)) {
                log.info("Конечная точка достигнута алгоритмом Дейкстры");
                return Optional.ofNullable(reconstructPath(data.predecessors, current));
            }

            processCurrentNode(maze, current, data);
        }

        log.warn("Путь не найден алгоритмом Дейкстры");
        return Optional.empty();
    }

    /**
     * Обрабатывает текущий узел в алгоритме Дейкстры.
     *
     * @param maze лабиринт
     * @param current текущая точка
     * @param data данные Дейкстры
     */
    private void processCurrentNode(@NotNull Maze maze, @NotNull Point current, @NotNull DijkstraData data) {
        double currentDistance = data.distances.get(current);

        for (Point neighbor : Solver.getNeighbors(maze, current)) {
            processNeighbor(maze, current, currentDistance, neighbor, data);
        }
    }

    /**
     * Обрабатывает соседа текущего узла.
     *
     * @param maze лабиринт
     * @param current текущая точка
     * @param currentDistance расстояние до текущей точки
     * @param neighbor соседняя точка
     * @param data данные Дейкстры
     */
    private void processNeighbor(
            @NotNull Maze maze,
            @NotNull Point current,
            double currentDistance,
            @NotNull Point neighbor,
            @NotNull DijkstraData data) {
        double newDistance = currentDistance + maze.getCost(neighbor);

        if (newDistance < data.distances.getOrDefault(neighbor, Double.MAX_VALUE)) {
            updateNeighborData(current, neighbor, newDistance, data);
        }
    }

    /**
     * Обновляет данные соседа.
     *
     * @param current текущая точка
     * @param neighbor соседняя точка
     * @param newDistance новое расстояние
     * @param data данные Дейкстры
     */
    private void updateNeighborData(
            @NotNull Point current, @NotNull Point neighbor, double newDistance, @NotNull DijkstraData data) {
        data.distances.put(neighbor, newDistance);
        data.predecessors.put(neighbor, current);
        updateQueue(neighbor, data.queue);
    }

    /**
     * Обновляет очередь приоритетов.
     *
     * @param neighbor соседняя точка
     * @param queue очередь приоритетов
     */
    private void updateQueue(@NotNull Point neighbor, @NotNull PriorityQueue<Point> queue) {
        queue.remove(neighbor);
        queue.offer(neighbor);
    }

    /** Контейнер для данных алгоритма Дейкстры. */
    private record DijkstraData(
            @NotNull Map<Point, Double> distances,
            @NotNull Map<Point, Point> predecessors,
            @NotNull PriorityQueue<Point> queue) {}
}
