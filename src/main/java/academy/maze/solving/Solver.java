package academy.maze.solving;

import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Интерфейс решателя лабиринтов. Определяет контракт для всех реализаций алгоритмов поиска пути. */
public interface Solver {

    /**
     * Находит путь от начальной до конечной точки в лабиринте.
     *
     * @param maze лабиринт для решения
     * @param start начальная точка пути
     * @param end конечная точка пути
     * @return путь в лабиринте, если он существует
     */
    Optional<MazePath> solve(Maze maze, Point start, Point end);

    /**
     * Возвращает список проходимых соседей точки.
     *
     * @param maze лабиринт
     * @param point точка для поиска соседей
     * @return список проходимых соседних точек
     */
    static List<Point> getNeighbors(Maze maze, Point point) {
        List<Point> neighbors = new ArrayList<>();
        int[][] directions = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

        for (int[] dir : directions) {
            Point neighbor = new Point(point.x() + dir[0], point.y() + dir[1]);
            if (maze.isPassable(neighbor)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }
}
