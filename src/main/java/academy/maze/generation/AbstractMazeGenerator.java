package academy.maze.generation;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.maze.exception.MazeGenerationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Абстрактный базовый класс для генераторов лабиринтов. Содержит общую логику для всех алгоритмов генерации. */
@Slf4j
@AllArgsConstructor
public abstract class AbstractMazeGenerator implements Generator {

    protected final Random random;

    /**
     * Вычисляет полные размеры лабиринта с учетом стен. Для лабиринта размером width x height возвращает размеры с
     * учетом стеновых клеток.
     *
     * @param width запрошенная ширина лабиринта
     * @param height запрошенная высота лабиринта
     * @return Optional с массивом [полная_ширина, полная_высота]
     */
    protected Optional<List<Integer>> calculateFullDimensions(int width, int height) {
        log.debug("Вычисление полных размеров для {}x{}", width, height);

        try {
            int fullWidth = 2 * width + 1;
            int fullHeight = 2 * height + 1;

            if (width != 1 && height != 1) {
                fullWidth = fullWidth / 2 + 2;
                fullHeight = fullHeight / 2 + 2;
                if (width % 2 == 0) fullWidth++;
                if (height % 2 == 0) fullHeight++;
            }

            log.debug("Получены размеры: {}x{}", fullWidth, fullHeight);
            List<Integer> dimensions = new ArrayList<>();
            dimensions.add(fullWidth);
            dimensions.add(fullHeight);
            return Optional.of(dimensions);
        } catch (Exception e) {
            log.error("Ошибка вычисления размеров", e);
            return Optional.empty();
        }
    }

    /**
     * Инициализирует сетку стенками.
     *
     * @param grid сетка для инициализации
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional с true если инициализация успешна
     */
    protected Optional<Boolean> initializeGridWithWalls(@NotNull List<List<CellType>> grid, int width, int height) {
        log.debug("Инициализация сетки стенами размером {}x{}", width, height);

        try {
            for (int y = 0; y < height; y++) {
                List<CellType> row = new ArrayList<>();
                for (int x = 0; x < width; x++) {
                    row.add(CellType.WALL);
                }
                grid.add(row);
            }
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка инициализации сетки стенами", e);
            return Optional.empty();
        }
    }

    /**
     * Инициализирует сетку проходами.
     *
     * @param grid сетка для инициализации
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional с true если инициализация успешна
     */
    protected Optional<Boolean> initializeGridWithPaths(@NotNull List<List<CellType>> grid, int width, int height) {
        log.debug("Инициализация сетки проходами размером {}x{}", width, height);

        try {
            for (int y = 0; y < height; y++) {
                List<CellType> row = new ArrayList<>();
                for (int x = 0; x < width; x++) {
                    row.add(CellType.PATH);
                }
                grid.add(row);
            }
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка инициализации сетки проходами", e);
            return Optional.empty();
        }
    }

    /**
     * Добавляет внешние стены по периметру сетки.
     *
     * @param grid сетка для добавления стен
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional с true если операция успешна
     */
    protected Optional<Boolean> addExternalWalls(@NotNull List<List<CellType>> grid, int width, int height) {
        log.debug("Добавление внешних стен для размеров {}x{}", width, height);

        try {
            for (int x = 0; x < width; x++) {
                grid.getFirst().set(x, CellType.WALL);
                grid.get(height - 1).set(x, CellType.WALL);
            }
            for (int y = 0; y < height; y++) {
                grid.get(y).set(0, CellType.WALL);
                grid.get(y).set(width - 1, CellType.WALL);
            }
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка добавления внешних стен", e);
            return Optional.empty();
        }
    }

    /**
     * Генерирует маленький лабиринт для крайних случаев (1x1).
     *
     * @param grid сетка для генерации
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional со сгенерированным лабиринтом
     */
    protected Optional<Maze> generateTinyMaze(@NotNull List<List<CellType>> grid, int width, int height) {
        try {
            if (height > 1 && width > 1) {
                grid.get(1).set(1, CellType.PATH);
            }
            if (width > 2 && height > 2) {
                grid.get(height - 2).set(width - 2, CellType.PATH);
            }
            return Optional.of(new Maze(grid));
        } catch (Exception e) {
            log.error("Ошибка генерации маленького лабиринта", e);
            return Optional.empty();
        }
    }

    /**
     * Проверяет валидность позиции для генерации.
     *
     * @param x координата X
     * @param y координата Y
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional с true если позиция валидна
     */
    protected Optional<Boolean> isValidPosition(int x, int y, int width, int height) {
        boolean valid = x >= 1 && x <= width - 2 && y >= 1 && y <= height - 2;
        return Optional.of(valid);
    }

    /**
     * Удаляет стену между двумя соседними клетками.
     *
     * @param grid сетка для модификации
     * @param a первая точка
     * @param b вторая точка
     * @return Optional с true если операция успешна
     */
    protected Optional<Boolean> removeWallBetween(@NotNull List<List<CellType>> grid, Point a, Point b) {
        try {
            int wallX = (a.x() + b.x()) / 2;
            int wallY = (a.y() + b.y()) / 2;
            grid.get(wallY).set(wallX, CellType.PATH);
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка удаления стены между", e);
            return Optional.empty();
        }
    }

    /**
     * Возвращает позицию стены между двумя точками.
     *
     * @param a первая точка
     * @param b вторая точка
     * @return Optional с точкой стены между a и b
     */
    protected Optional<Point> getWallBetween(@NotNull Point a, @NotNull Point b) {
        try {
            int wallX = (a.x() + b.x()) / 2;
            int wallY = (a.y() + b.y()) / 2;
            return Optional.of(new Point(wallX, wallY));
        } catch (Exception e) {
            log.error("Ошибка вычисления стены между", e);
            return Optional.empty();
        }
    }

    /**
     * Получает соседей с заданным шагом.
     *
     * @param point исходная точка
     * @param width ширина сетки
     * @param height высота сетки
     * @param step шаг для поиска соседей
     * @return Optional со списком соседних точек
     */
    protected Optional<List<Point>> getNeighbors(@NotNull Point point, int width, int height, int step) {
        try {
            List<Point> neighbors = new ArrayList<>();
            int[][] directions = {{0, -step}, {step, 0}, {0, step}, {-step, 0}};

            for (int[] dir : directions) {
                int newX = point.x() + dir[0];
                int newY = point.y() + dir[1];

                Optional<Boolean> validOpt = isValidPosition(newX, newY, width, height);
                if (validOpt.orElse(false)) {
                    neighbors.add(new Point(newX, newY));
                }
            }

            return Optional.of(neighbors);
        } catch (Exception e) {
            log.error("Ошибка получения соседей для точки", e);
            return Optional.empty();
        }
    }

    /**
     * Добавляет горизонтальную стену.
     *
     * @param grid сетка для модификации
     * @param x начальная координата X
     * @param y координата Y
     * @param width длина стены
     * @return Optional с true если операция успешна
     */
    protected Optional<Boolean> addHorizontalWall(@NotNull List<List<CellType>> grid, int x, int y, int width) {
        try {
            List<CellType> row = grid.get(y);
            for (int i = x; i < x + width; i++) {
                if (row.get(i) == CellType.PATH) {
                    row.set(i, CellType.WALL);
                }
            }
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка добавления горизонтальной стены", e);
            return Optional.empty();
        }
    }

    /**
     * Добавляет вертикальную стену.
     *
     * @param grid сетка для модификации
     * @param x координата X
     * @param y начальная координата Y
     * @param height высота стены
     * @return Optional с true если операция успешна
     */
    protected Optional<Boolean> addVerticalWall(@NotNull List<List<CellType>> grid, int x, int y, int height) {
        try {
            for (int i = y; i < y + height; i++) {
                List<CellType> row = grid.get(i);
                if (row.get(x) == CellType.PATH) {
                    row.set(x, CellType.WALL);
                }
            }
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка добавления вертикальной стены", e);
            return Optional.empty();
        }
    }

    /**
     * Общий метод для генерации лабиринта с базовой логикой.
     *
     * @param width запрошенная ширина лабиринта
     * @param height запрошенная высота лабиринта
     * @param initializeWithWalls true - инициализировать стенами, false - путями
     * @param algorithmName название алгоритма для логирования
     * @return Optional со сгенерированным лабиринтом
     */
    protected Optional<Maze> generateCommon(int width, int height, boolean initializeWithWalls, String algorithmName) {
        log.info("Генерация лабиринта {}. Запрошенный размер: {}x{}", algorithmName, width, height);

        List<Integer> dimensions = calculateFullDimensions(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to calculate dimensions"));
        int fullWidth = dimensions.get(0);
        int fullHeight = dimensions.get(1);

        List<List<CellType>> grid = new ArrayList<>();

        Optional<Boolean> initOpt;
        if (initializeWithWalls) {
            initOpt = initializeGridWithWalls(grid, fullWidth, fullHeight);
        } else {
            initOpt = initializeGridWithPaths(grid, fullWidth, fullHeight);
        }

        if (initOpt.isEmpty()) {
            return Optional.empty();
        }

        if (isTinyMaze(width, height)) {
            return generateTinyMaze(grid, fullWidth, fullHeight);
        }

        return Optional.empty();
    }

    /**
     * Проверяет, является ли лабиринт маленьким (1x1).
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @return true если лабиринт 1x1, иначе false
     */
    protected boolean isTinyMaze(int width, int height) {
        return width == 1 && height == 1;
    }
}
