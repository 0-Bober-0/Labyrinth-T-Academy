package academy.util;

import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.maze.exception.MazeValidationException;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Утилитарный класс для валидации данных лабиринта. */
@Slf4j
@UtilityClass
public final class ValidationUtils {

    /**
     * Проверяет, что точка находится в пределах лабиринта.
     *
     * @param maze лабиринт
     * @param point точка для проверки
     * @param pointName название точки (для сообщения об ошибке)
     * @throws MazeValidationException если точка выходит за пределы лабиринта
     */
    public static void validatePointInMaze(@NotNull Maze maze, @NotNull Point point, String pointName) {
        log.debug("Валидация точки {}: {}", pointName, point);

        int x = point.x();
        int y = point.y();
        int width = maze.getWidth();
        int height = maze.getHeight();

        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new MazeValidationException(String.format(
                    "%s point (%d,%d) is out of maze bounds. Maze size: %dx%d", pointName, x, y, width, height));
        }
        log.debug("Точка {} валидна", pointName);
    }

    /**
     * Проверяет, что точка проходима.
     *
     * @param maze лабиринт
     * @param point точка для проверки
     * @param pointName название точки (для сообщения об ошибке)
     * @throws MazeValidationException если точка непроходима
     */
    public static void validatePointIsPassable(@NotNull Maze maze, @NotNull Point point, String pointName) {
        if (!maze.isPassable(point)) {
            throw new MazeValidationException(
                    String.format("%s point (%d,%d) is not passable (wall cell)", pointName, point.x(), point.y()));
        }
    }

    /**
     * Парсит строку в точку.
     *
     * @param pointStr строка в формате "x,y"
     * @return точка
     * @throws MazeValidationException если формат строки некорректен
     */
    public static Point parsePoint(String pointStr) throws MazeValidationException {
        log.debug("Парсинг точки: {}", pointStr);
        try {
            String cleanedStr = pointStr.replaceAll("\\s+", "");
            String[] coordinates = cleanedStr.split(",");

            if (coordinates.length != 2) {
                throw new MazeValidationException(
                        String.format("Invalid point format: %s, expected format: x,y", pointStr));
            }

            int x = Integer.parseInt(coordinates[0]);
            int y = Integer.parseInt(coordinates[1]);

            return new Point(x, y);

        } catch (NumberFormatException e) {
            throw new MazeValidationException(
                    String.format("Invalid coordinate format in point: '%s'. Coordinates must be integers.", pointStr));
        }
    }
}
