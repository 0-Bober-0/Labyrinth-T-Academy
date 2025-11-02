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
 * Реализация алгоритма Беллмана-Форда для поиска пути в лабиринте. Может обрабатывать графы с отрицательными весами.
 */
@Slf4j
public class BellmanFordSolver extends AbstractSolver {

    /**
     * Решает лабиринт с использованием алгоритма Беллмана-Форда.
     *
     * @param maze лабиринт для решения
     * @param start начальная точка пути
     * @param end конечная точка пути
     * @return путь от start до end, если он существует, иначе Optional.empty()
     */
    @Override
    public Optional<MazePath> solve(@NotNull Maze maze, @NotNull Point start, @NotNull Point end) {
        log.info("Начало решения лабиринта алгоритмом Беллмана-Форда");
        log.debug("Начальная точка: {}, конечная точка: {}", start, end);

        BellmanFordData dataOpt = initializeBellmanFordData(maze, start)
                .orElseThrow(() -> new MazeSolvingException("Failed to initialize Bellman-Ford data"));

        performRelaxation(dataOpt);

        return extractPath(end, dataOpt);
    }

    /**
     * Инициализирует структуры данных для алгоритма Беллмана-Форда.
     *
     * @param maze лабиринт
     * @param start начальная точка
     * @return Optional с инициализированными данными
     */
    private Optional<BellmanFordData> initializeBellmanFordData(@NotNull Maze maze, @NotNull Point start) {
        log.debug("Инициализация структур данных");

        try {
            Map<Point, Double> distances = initializeDistances(maze, start);
            Map<Point, Point> predecessors = new HashMap<>();
            List<Edge> edges = getAllEdges(maze);

            return Optional.of(new BellmanFordData(distances, predecessors, edges));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных Беллмана-Форда", e);
            return Optional.empty();
        }
    }

    /**
     * Инициализирует расстояния до всех точек.
     *
     * @param maze лабиринт
     * @param start начальная точка
     * @return карта расстояний
     */
    private Map<Point, Double> initializeDistances(@NotNull Maze maze, @NotNull Point start) {
        Map<Point, Double> distances = new HashMap<>();

        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Point point = new Point(x, y);
                if (maze.isPassable(point)) {
                    distances.put(point, Double.MAX_VALUE);
                }
            }
        }
        distances.put(start, 0.0);

        return distances;
    }

    /**
     * Выполняет релаксацию рёбер.
     *
     * @param data данные алгоритма
     */
    private void performRelaxation(@NotNull BellmanFordData data) {
        log.debug("Релаксация ребер ({} итераций)", data.distances.size() - 1);

        for (int i = 0; i < data.distances.size() - 1; i++) {
            relaxEdges(data);
        }
    }

    /**
     * Релаксирует все рёбра на одной итерации.
     *
     * @param data данные алгоритма
     */
    private void relaxEdges(@NotNull BellmanFordData data) {
        for (Edge edge : data.edges) {
            relaxEdge(edge, data);
        }
    }

    /**
     * Релаксирует одно ребро.
     *
     * @param edge ребро для релаксации
     * @param data данные алгоритма
     */
    private void relaxEdge(@NotNull Edge edge, @NotNull BellmanFordData data) {
        if (data.distances.get(edge.from) != Double.MAX_VALUE
                && data.distances.get(edge.from) + edge.cost < data.distances.get(edge.to)) {
            data.distances.put(edge.to, data.distances.get(edge.from) + edge.cost);
            data.predecessors.put(edge.to, edge.from);
        }
    }

    /**
     * Извлекает путь из данных алгоритма.
     *
     * @param end конечная точка
     * @param data данные алгоритма
     * @return путь, если найден, иначе Optional.empty()
     */
    private Optional<MazePath> extractPath(@NotNull Point end, @NotNull BellmanFordData data) {
        if (data.distances.get(end) != Double.MAX_VALUE) {
            log.info("Путь найден успешно");
            return Optional.ofNullable(reconstructPath(data.predecessors, end));
        }

        log.warn("Путь не найден");
        return Optional.empty();
    }

    /**
     * Получает все рёбра графа лабиринта.
     *
     * @param maze лабиринт
     * @return список всех рёбер
     */
    private List<Edge> getAllEdges(@NotNull Maze maze) {
        List<Edge> edges = new ArrayList<>();

        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Point from = new Point(x, y);
                if (maze.isPassable(from)) {
                    addNeighborEdges(maze, from, edges);
                }
            }
        }

        return edges;
    }

    /**
     * Добавляет рёбра к соседям точки.
     *
     * @param maze лабиринт
     * @param from исходная точка
     * @param edges список рёбер для добавления
     */
    private void addNeighborEdges(@NotNull Maze maze, @NotNull Point from, @NotNull List<Edge> edges) {
        for (Point neighbor : Solver.getNeighbors(maze, from)) {
            double cost = maze.getCost(neighbor);
            edges.add(new Edge(from, neighbor, cost));
        }
    }

    /** Запись, представляющая ребро графа. */
    private record Edge(@NotNull Point from, @NotNull Point to, double cost) {}

    /** Контейнер для данных алгоритма Беллмана-Форда. */
    private record BellmanFordData(
            @NotNull Map<Point, Double> distances,
            @NotNull Map<Point, Point> predecessors,
            @NotNull List<Edge> edges) {}
}
