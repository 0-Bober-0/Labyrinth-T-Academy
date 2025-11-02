package academy.maze.solving.algorithm;

import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeSolvingException;
import academy.maze.solving.AbstractSolver;
import academy.maze.solving.Solver;
import java.util.*;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Реализация алгоритма A* для поиска пути в лабиринте с учетом стоимости поверхностей. */
@Slf4j
public class AStarSolver extends AbstractSolver {

    /**
     * Решает лабиринт, находя путь от начальной до конечной точки с использованием алгоритма A*.
     *
     * @param maze лабиринт для решения
     * @param start начальная точка пути
     * @param end конечная точка пути
     * @return путь от start до end, если он существует, иначе Optional.empty()
     */
    @Override
    public Optional<MazePath> solve(@NotNull Maze maze, @NotNull Point start, @NotNull Point end) {
        log.info("Начало решения лабиринта алгоритмом A*");
        log.debug("Точки: start={}, end={}", start, end);

        AStarData dataOpt = initializeAStarData(start, end)
                .orElseThrow(() -> new MazeSolvingException("Failed to initialize A* data"));

        return processAStarAlgorithm(maze, end, dataOpt);
    }

    /**
     * Инициализирует структуры данных для алгоритма A*.
     *
     * @param start начальная точка
     * @param end конечная точка
     * @return Optional с инициализированными данными A*
     */
    private Optional<AStarData> initializeAStarData(@NotNull Point start, @NotNull Point end) {
        log.debug("Инициализация структур A*");

        try {
            PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(Node::getTotalCost));
            Map<Point, Double> gScore = new HashMap<>();
            Map<Point, Point> cameFrom = new HashMap<>();

            gScore.put(start, 0.0);
            double startHeuristic = calculateHeuristic(start, end);
            openSet.offer(new Node(start, 0.0, startHeuristic));

            return Optional.of(new AStarData(openSet, gScore, cameFrom));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных A*", e);
            return Optional.empty();
        }
    }

    /**
     * Выполняет основной алгоритм A*.
     *
     * @param maze лабиринт
     * @param end конечная точка
     * @param data данные A*
     * @return путь, если найден, иначе Optional.empty()
     */
    private Optional<MazePath> processAStarAlgorithm(@NotNull Maze maze, @NotNull Point end, @NotNull AStarData data) {
        while (!data.openSet.isEmpty()) {
            Node current = data.openSet.poll();
            Point currentPoint = current.getPoint();

            if (currentPoint.equals(end)) {
                log.info("Конечная точка достигнута алгоритмом A*");
                return Optional.ofNullable(reconstructPath(data.cameFrom, currentPoint));
            }

            processCurrentNode(maze, end, current, data);
        }

        log.warn("Путь не найден алгоритмом A*");
        return Optional.empty();
    }

    /**
     * Обрабатывает текущий узел в алгоритме A*.
     *
     * @param maze лабиринт
     * @param end конечная точка
     * @param current текущий узел
     * @param data данные A*
     */
    private void processCurrentNode(
            @NotNull Maze maze, @NotNull Point end, @NotNull Node current, @NotNull AStarData data) {
        Point currentPoint = current.getPoint();

        for (Point neighbor : Solver.getNeighbors(maze, currentPoint)) {
            processNeighbor(maze, end, currentPoint, neighbor, data);
        }
    }

    /**
     * Обрабатывает соседа текущего узла.
     *
     * @param maze лабиринт
     * @param end конечная точка
     * @param current текущая точка
     * @param neighbor соседняя точка
     * @param data данные A*
     */
    private void processNeighbor(
            @NotNull Maze maze,
            @NotNull Point end,
            @NotNull Point current,
            @NotNull Point neighbor,
            @NotNull AStarData data) {
        double tentativeGScore = data.gScore.get(current) + maze.getCost(neighbor);

        if (tentativeGScore < data.gScore.getOrDefault(neighbor, Double.MAX_VALUE)) {
            updateNeighborData(current, neighbor, tentativeGScore, end, data);
        }
    }

    /**
     * Обновляет данные соседа.
     *
     * @param current текущая точка
     * @param neighbor соседняя точка
     * @param tentativeGScore предполагаемая оценка G
     * @param end конечная точка
     * @param data данные A*
     */
    private void updateNeighborData(
            @NotNull Point current,
            @NotNull Point neighbor,
            double tentativeGScore,
            @NotNull Point end,
            @NotNull AStarData data) {
        data.cameFrom.put(neighbor, current);
        data.gScore.put(neighbor, tentativeGScore);
        double heuristic = calculateHeuristic(neighbor, end);

        Node neighborNode = new Node(neighbor, tentativeGScore, heuristic);
        updateOpenSet(neighborNode, data.openSet);
    }

    /**
     * Обновляет открытое множество.
     *
     * @param neighborNode узел соседа
     * @param openSet открытое множество
     */
    private void updateOpenSet(@NotNull Node neighborNode, @NotNull PriorityQueue<Node> openSet) {
        openSet.remove(neighborNode);
        openSet.offer(neighborNode);
    }

    /**
     * Вычисляет эвристическую оценку (манхэттенское расстояние) между двумя точками.
     *
     * @param a первая точка
     * @param b вторая точка
     * @return манхэттенское расстояние между точками
     */
    private double calculateHeuristic(@NotNull Point a, @NotNull Point b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }

    /** Вспомогательный класс для хранения информации об узле в алгоритме A*. */
    private record Node(@Getter Point point, double pathCost, double heuristic) {
        public double getTotalCost() {
            return pathCost + heuristic;
        }
    }

    /** Контейнер для данных алгоритма A*. */
    private record AStarData(
            @NotNull PriorityQueue<Node> openSet,
            @NotNull Map<Point, Double> gScore,
            @NotNull Map<Point, Point> cameFrom) {}
}
