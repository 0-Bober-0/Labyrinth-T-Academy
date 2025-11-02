package academy.maze.generation.algorithm;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.maze.exception.MazeGenerationException;
import academy.maze.generation.AbstractMazeGenerator;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * Генератор лабиринтов с использованием алгоритма Крускала. Создает лабиринты с равномерным распределением тупиков и
 * коридоров.
 */
@Slf4j
public class MazeGeneratorKruskal extends AbstractMazeGenerator {

    /**
     * Конструктор генератора Крускала.
     *
     * @param random генератор случайных чисел
     */
    public MazeGeneratorKruskal(Random random) {
        super(random);
    }

    /**
     * Генерирует лабиринт указанного размера с использованием алгоритма Крускала.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @return Optional со сгенерированным лабиринтом
     */
    @Override
    public Optional<Maze> generate(int width, int height) {
        return generateCommon(width, height, true, "Kruskal").or(() -> generateKruskal(width, height));
    }

    private Optional<Maze> generateKruskal(int width, int height) {
        List<Integer> dimensions = calculateFullDimensions(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to calculate dimensions"));
        int fullWidth = dimensions.get(0);
        int fullHeight = dimensions.get(1);

        List<List<CellType>> grid = new ArrayList<>();
        initializeGridWithWalls(grid, fullWidth, fullHeight);

        return generateKruskal(grid, width, height, fullWidth, fullHeight);
    }

    /**
     * Выполняет основную логику генерации Крускала.
     *
     * @param grid сетка для генерации
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     * @return Optional со сгенерированным лабиринтом
     */
    private Optional<Maze> generateKruskal(
            @NotNull List<List<CellType>> grid, int width, int height, int fullWidth, int fullHeight) {
        log.debug("Инициализация Union-Find и списка стен");

        KruskalData data = initializeKruskalData(width, height, fullWidth, fullHeight)
                .orElseThrow(() -> new MazeGenerationException("Failed to initialize Kruskal data"));

        processWalls(grid, data);
        initializePathCells(grid, fullWidth, fullHeight);

        log.info("Генерация Крускала завершена");
        return Optional.of(new Maze(grid));
    }

    /**
     * Инициализирует данные для алгоритма Крускала.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     * @return Optional с данными Крускала
     */
    private Optional<KruskalData> initializeKruskalData(int width, int height, int fullWidth, int fullHeight) {
        try {
            UnionFind uf = new UnionFind(width * height);
            List<Wall> walls = new ArrayList<>();

            addHorizontalWalls(walls, width, fullWidth, fullHeight);
            addVerticalWalls(walls, width, fullWidth, fullHeight);

            Collections.shuffle(walls, random);
            log.debug("Создание списка стен: {}", walls.size());

            return Optional.of(new KruskalData(uf, walls));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных Крускала", e);
            return Optional.empty();
        }
    }

    /**
     * Добавляет горизонтальные стены в список.
     *
     * @param walls список стен
     * @param width ширина лабиринта
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     */
    private void addHorizontalWalls(@NotNull List<Wall> walls, int width, int fullWidth, int fullHeight) {
        for (int y = 1; y < fullHeight - 1; y += 2) {
            for (int x = 1; x < fullWidth - 1; x += 2) {
                if (x + 2 < fullWidth - 1) {
                    addKruskalHorizontalWall(walls, x, y, width);
                }
            }
        }
    }

    /**
     * Добавляет вертикальные стены в список.
     *
     * @param walls список стен
     * @param width ширина лабиринта
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     */
    private void addVerticalWalls(@NotNull List<Wall> walls, int width, int fullWidth, int fullHeight) {
        for (int y = 1; y < fullHeight - 1; y += 2) {
            for (int x = 1; x < fullWidth - 1; x += 2) {
                if (y + 2 < fullHeight - 1) {
                    addKruskalVerticalWall(walls, x, y, width);
                }
            }
        }
    }

    /**
     * Добавляет конкретную горизонтальную стену в список (переименовано для избежания конфликта).
     *
     * @param walls список стен
     * @param x координата X
     * @param y координата Y
     * @param width ширина лабиринта
     */
    private void addKruskalHorizontalWall(@NotNull List<Wall> walls, int x, int y, int width) {
        int cell1 = y / 2 * width + x / 2;
        int cell2 = y / 2 * width + x / 2 + 1;
        walls.add(new Wall(new Point(x + 1, y), cell1, cell2));
    }

    /**
     * Добавляет конкретную вертикальную стену в список (переименовано для избежания конфликта).
     *
     * @param walls список стен
     * @param x координата X
     * @param y координата Y
     * @param width ширина лабиринта
     */
    private void addKruskalVerticalWall(@NotNull List<Wall> walls, int x, int y, int width) {
        int cell1 = y / 2 * width + x / 2;
        int cell2 = (y / 2 + 1) * width + x / 2;
        walls.add(new Wall(new Point(x, y + 1), cell1, cell2));
    }

    /**
     * Обрабатывает стены алгоритмом Крускала.
     *
     * @param grid сетка для модификации
     * @param data данные Крускала
     */
    private void processWalls(@NotNull List<List<CellType>> grid, KruskalData data) {
        log.debug("Обработка стен алгоритмом Крускала");

        for (Wall wall : data.walls) {
            if (data.uf.find(wall.cell1) != data.uf.find(wall.cell2)) {
                List<CellType> row = grid.get(wall.position.y());
                row.set(wall.position.x(), CellType.PATH);
                data.uf.union(wall.cell1, wall.cell2);
            }
        }
    }

    /**
     * Инициализирует клетки путей в сетке.
     *
     * @param grid сетка для модификации
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     */
    private void initializePathCells(@NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        for (int y = 1; y < fullHeight - 1; y += 2) {
            List<CellType> row = grid.get(y);
            for (int x = 1; x < fullWidth - 1; x += 2) {
                row.set(x, CellType.PATH);
            }
        }
    }

    /** Запись, представляющая стену между двумя клетками. */
    private record Wall(Point position, int cell1, int cell2) {}

    /** Контейнер для данных алгоритма Крускала. */
    private record KruskalData(@NotNull UnionFind uf, @NotNull List<Wall> walls) {}

    /** Реализация структуры данных Union-Find (Disjoint Set Union). */
    private static class UnionFind {
        private final List<Integer> parent;
        private final List<Integer> rank;

        /**
         * Конструктор Union-Find.
         *
         * @param size количество элементов
         */
        UnionFind(int size) {
            parent = new ArrayList<>(size);
            rank = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                parent.add(i);
                rank.add(0);
            }
        }

        /**
         * Находит корень элемента с path compression.
         *
         * @param x элемент
         * @return корень элемента
         */
        int find(int x) {
            if (parent.get(x) != x) {
                parent.set(x, find(parent.get(x)));
            }
            return parent.get(x);
        }

        /**
         * Объединяет два множества.
         *
         * @param x первый элемент
         * @param y второй элемент
         */
        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);

            if (rootX != rootY) {
                if (rank.get(rootX) < rank.get(rootY)) {
                    parent.set(rootX, rootY);
                } else if (rank.get(rootX) > rank.get(rootY)) {
                    parent.set(rootY, rootX);
                } else {
                    parent.set(rootY, rootX);
                    rank.set(rootX, rank.get(rootX) + 1);
                }
            }
        }
    }
}
