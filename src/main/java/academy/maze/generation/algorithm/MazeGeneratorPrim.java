package academy.maze.generation.algorithm;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.maze.exception.MazeGenerationException;
import academy.maze.generation.AbstractMazeGenerator;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Генератор лабиринтов с использованием алгоритма Прима. Создает лабиринты с большим количеством коротких тупиков. */
@Slf4j
public class MazeGeneratorPrim extends AbstractMazeGenerator {

    /**
     * Конструктор генератора Прима.
     *
     * @param random генератор случайных чисел
     */
    public MazeGeneratorPrim(Random random) {
        super(random);
    }

    /**
     * Генерирует лабиринт указанного размера с использованием алгоритма Прима.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @return Optional со сгенерированным лабиринтом
     */
    @Override
    public Optional<Maze> generate(int width, int height) {
        return generateCommon(width, height, true, "Prim").or(() -> generatePrim(width, height));
    }

    private Optional<Maze> generatePrim(int width, int height) {
        List<Integer> dimensions = calculateFullDimensions(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to calculate dimensions"));
        int fullWidth = dimensions.get(0);
        int fullHeight = dimensions.get(1);

        List<List<CellType>> grid = new ArrayList<>();
        initializeGridWithWalls(grid, fullWidth, fullHeight);

        return generatePrim(grid, fullWidth, fullHeight);
    }

    /**
     * Выполняет основную логику генерации Прима.
     *
     * @param grid сетка для генерации
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     * @return Optional со сгенерированным лабиринтом
     */
    private Optional<Maze> generatePrim(@NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        log.debug("Обработка frontier клеток");

        PrimData data = initializePrimData(grid, fullWidth, fullHeight)
                .orElseThrow(() -> new MazeGenerationException("Failed to initialize Prim data"));

        processPrim(grid, data, fullWidth, fullHeight);

        log.info("Генерация Прима завершена");
        return Optional.of(new Maze(grid));
    }

    /**
     * Инициализирует данные для алгоритма Прима.
     *
     * @param grid сетка для генерации
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     * @return Optional с данными Прима
     */
    private Optional<PrimData> initializePrimData(@NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        try {
            Set<Point> frontier = new HashSet<>();
            Point start = new Point(1, 1);
            grid.get(start.y()).set(start.x(), CellType.PATH);

            Optional<Boolean> frontierOpt = addFrontierCells(start, grid, frontier, fullWidth, fullHeight);
            if (frontierOpt.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(new PrimData(frontier));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных Прима", e);
            return Optional.empty();
        }
    }

    /**
     * Выполняет основной алгоритм Прима.
     *
     * @param grid сетка для модификации
     * @param data данные Прима
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     */
    private void processPrim(
            @NotNull List<List<CellType>> grid, @NotNull PrimData data, int fullWidth, int fullHeight) {
        while (!data.frontier.isEmpty()) {
            Point current = selectRandomFrontierPoint(data.frontier);
            data.frontier.remove(current);

            processFrontierPoint(current, grid, data, fullWidth, fullHeight);
        }
    }

    /**
     * Выбирает случайную точку из frontier.
     *
     * @param frontier множество frontier-клеток
     * @return случайно выбранная точка
     */
    private Point selectRandomFrontierPoint(@NotNull Set<Point> frontier) {
        List<Point> frontierList = new ArrayList<>(frontier);
        return frontierList.get(random.nextInt(frontierList.size()));
    }

    /**
     * Обрабатывает frontier-точку в алгоритме Прима.
     *
     * @param current текущая точка
     * @param grid сетка для модификации
     * @param data данные Прима
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     */
    private void processFrontierPoint(
            @NotNull Point current,
            @NotNull List<List<CellType>> grid,
            @NotNull PrimData data,
            int fullWidth,
            int fullHeight) {
        Optional<List<Point>> pathNeighborsOpt = getPathNeighbors(current, grid, fullWidth, fullHeight);

        List<Point> pathNeighbors =
                pathNeighborsOpt.orElseThrow(() -> new MazeGenerationException("Failed to get path neighbors"));
        if (!pathNeighbors.isEmpty()) {
            connectToPath(current, grid, pathNeighbors);
            addFrontierCells(current, grid, data.frontier, fullWidth, fullHeight)
                    .orElseThrow(() -> new MazeGenerationException("Failed to add frontier cells"));
        }
    }

    /**
     * Добавляет ограничивающих-клетки для указанной позиции.
     *
     * @param position исходная позиция
     * @param grid сетка
     * @param frontier множество ограничивающих-клеток
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional с true если операция успешна
     */
    private Optional<Boolean> addFrontierCells(
            @NotNull Point position,
            @NotNull List<List<CellType>> grid,
            @NotNull Set<Point> frontier,
            int width,
            int height) {
        Optional<List<Point>> neighborsOpt = getNeighbors(position, width, height, 2);

        List<Point> neighbors = neighborsOpt.orElseThrow(() -> new MazeGenerationException("Failed to get neighbors"));

        for (Point neighbor : neighbors) {
            if (grid.get(neighbor.y()).get(neighbor.x()) == CellType.WALL) {
                frontier.add(neighbor);
            }
        }

        return Optional.of(true);
    }

    /**
     * Получает соседей, которые уже являются путями.
     *
     * @param point исходная точка
     * @param grid сетка
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional со списком соседей-путей
     */
    private Optional<List<Point>> getPathNeighbors(
            @NotNull Point point, @NotNull List<List<CellType>> grid, int width, int height) {
        Optional<List<Point>> neighborsOpt = getNeighbors(point, width, height, 2);

        List<Point> neighbors = neighborsOpt.orElseThrow(() -> new MazeGenerationException("Failed to get neighbors"));
        neighbors.removeIf(p -> grid.get(p.y()).get(p.x()) != CellType.PATH);
        return Optional.of(neighbors);
    }

    /**
     * Соединяет frontier-точку с существующим путем.
     *
     * @param current frontier-точка
     * @param grid сетка для модификации
     * @param pathNeighbors список соседей-путей
     */
    private void connectToPath(
            @NotNull Point current, @NotNull List<List<CellType>> grid, @NotNull List<Point> pathNeighbors) {
        Point pathNeighbor = selectRandomPathNeighbor(pathNeighbors);
        grid.get(current.y()).set(current.x(), CellType.PATH);

        Optional<Point> wallBetweenOpt = getWallBetween(current, pathNeighbor);

        if (wallBetweenOpt.isPresent()) {
            Point wallBetween =
                    wallBetweenOpt.orElseThrow(() -> new MazeGenerationException("Failed to get wall between points"));
            grid.get(wallBetween.y()).set(wallBetween.x(), CellType.PATH);
        } else {
            log.warn("Не удалось найти стену между {} и {}", current, pathNeighbor);
        }
    }

    /**
     * Выбирает случайного соседа-путь из списка.
     *
     * @param pathNeighbors список соседей-путей
     * @return случайно выбранный сосед
     */
    private Point selectRandomPathNeighbor(@NotNull List<Point> pathNeighbors) {
        return pathNeighbors.get(random.nextInt(pathNeighbors.size()));
    }

    /** Контейнер для данных алгоритма Прима. */
    private record PrimData(@NotNull Set<Point> frontier) {}
}
