package academy.maze.dto;

import java.util.List;

/**
 * Путь в лабиринте. Точки в лабиринте находятся в порядке следования. Первой точкой является стартовая, последней —
 * финишная.
 *
 * @param points координаты точек пути.
 */
public record MazePath(List<Point> points) {}
