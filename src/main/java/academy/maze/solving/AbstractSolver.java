package academy.maze.solving;

import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Абстрактный базовый класс для решателей лабиринтов, содержащий общую функциональность. */
@Slf4j
public abstract class AbstractSolver implements Solver {

    /**
     * Восстанавливает путь от конечной точки до начальной.
     *
     * @param predecessors карта предшественников (точка -> откуда пришли)
     * @param end конечная точка
     * @return восстановленный путь
     */
    protected MazePath reconstructPath(@NotNull Map<Point, Point> predecessors, @NotNull Point end) {
        LinkedList<Point> path = new LinkedList<>();
        Point current = end;

        while (current != null) {
            path.addFirst(current);
            current = predecessors.get(current);
        }

        return new MazePath(new ArrayList<>(path));
    }

    /**
     * Инициализирует структуры данных для алгоритмов поиска пути.
     *
     * @param start начальная точка
     * @return карта с инициализированными структурами: "distances", "predecessors", "queue"
     */
    protected Map<String, Object> initializeStructures(@NotNull Point start) {
        Map<String, Object> structures = new HashMap<>();

        Map<Point, Double> distances = initializeDistances(start);
        Map<Point, Point> predecessors = initializePredecessors();
        PriorityQueue<Point> queue = initializePriorityQueue(distances, start);

        structures.put("distances", distances);
        structures.put("predecessors", predecessors);
        structures.put("queue", queue);

        return structures;
    }

    /**
     * Инициализирует карту расстояний.
     *
     * @param start начальная точка
     * @return инициализированная карта расстояний
     */
    private @NotNull Map<Point, Double> initializeDistances(@NotNull Point start) {
        Map<Point, Double> distances = new HashMap<>();
        distances.put(start, 0.0);
        return distances;
    }

    /**
     * Инициализирует карту предшественников.
     *
     * @return инициализированная карта предшественников
     */
    private @NotNull Map<Point, Point> initializePredecessors() {
        return new HashMap<>();
    }

    /**
     * Инициализирует приоритетную очередь.
     *
     * @param distances карта расстояний для компаратора
     * @param start начальная точка
     * @return инициализированная приоритетная очередь
     */
    private @NotNull PriorityQueue<Point> initializePriorityQueue(
            @NotNull Map<Point, Double> distances, @NotNull Point start) {
        PriorityQueue<Point> queue = new PriorityQueue<>(
                Comparator.comparingDouble(point -> distances.getOrDefault(point, Double.MAX_VALUE)));
        queue.offer(start);
        return queue;
    }
}
