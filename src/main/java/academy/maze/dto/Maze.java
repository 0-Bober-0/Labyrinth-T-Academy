package academy.maze.dto;

import academy.maze.exception.MazeAlgorithmException;
import java.util.List;

/** Лабиринт с поддержкой различных типов поверхностей. */
public record Maze(List<List<CellType>> cells) {

    /**
     * Находит начальную точку в лабиринте.
     *
     * @return начальная точка
     */
    public Point getStart() {
        return findCell(CellType.START);
    }

    /**
     * Находит конечную точку в лабиринте.
     *
     * @return конечная точка
     */
    public Point getEnd() {
        return findCell(CellType.END);
    }

    /**
     * Проверяет, является ли указанная точка проходимой.
     *
     * @param point точка для проверки
     * @return true если точка проходима, false в противном случае
     */
    public boolean isPassable(Point point) {
        if (point.x() < 0 || point.x() >= getWidth() || point.y() < 0 || point.y() >= getHeight()) {
            return false;
        }
        CellType cellType = cells.get(point.y()).get(point.x());
        return cellType != CellType.WALL;
    }

    /**
     * Возвращает стоимость прохождения указанной точки.
     *
     * @param point точка для получения стоимости
     * @return стоимость прохождения
     */
    public double getCost(Point point) {
        if (point.x() < 0 || point.x() >= getWidth() || point.y() < 0 || point.y() >= getHeight()) {
            return Double.MAX_VALUE;
        }
        return cells.get(point.y()).get(point.x()).getCost();
    }

    /**
     * Возвращает ширину лабиринта.
     *
     * @return ширина лабиринта
     */
    public int getWidth() {
        return cells.isEmpty() ? 0 : cells.getFirst().size();
    }

    /**
     * Возвращает высоту лабиринта.
     *
     * @return высота лабиринта
     */
    public int getHeight() {
        return cells.size();
    }

    /**
     * Находит указанный тип ячейки в лабиринте.
     *
     * @param type тип ячейки
     * @return точка с указанным типом
     * @throws MazeAlgorithmException если ячейка не найдена
     */
    private Point findCell(CellType type) {
        for (int y = 0; y < cells.size(); y++) {
            List<CellType> row = cells.get(y);
            for (int x = 0; x < row.size(); x++) {
                if (row.get(x) == type) {
                    return new Point(x, y);
                }
            }
        }
        throw new MazeAlgorithmException(type + " cell not found in maze");
    }
}
