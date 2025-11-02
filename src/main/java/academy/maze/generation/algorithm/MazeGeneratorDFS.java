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
 * Генератор лабиринтов с использованием алгоритма поиска в глубину (DFS). Создает лабиринты с длинными извилистыми
 * коридорами.
 */
@Slf4j
public class MazeGeneratorDFS extends AbstractMazeGenerator {

    /**
     * Конструктор генератора DFS.
     *
     * @param random генератор случайных чисел
     */
    public MazeGeneratorDFS(Random random) {
        super(random);
    }

    /**
     * Генерирует лабиринт указанного размера с использованием алгоритма DFS.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @return Optional со сгенерированным лабиринтом
     */
    @Override
    public Optional<Maze> generate(int width, int height) {
        return generateCommon(width, height, true, "DFS").or(() -> generateDFS(width, height));
    }

    /**
     * Генерирует лабиринт с использованием алгоритма DFS.
     *
     * @param width ширина
     * @param height высота
     * @return Optional с лабиринтом
     * @throws MazeGenerationException если генерация не удалась
     */
    private Optional<Maze> generateDFS(int width, int height) {
        List<Integer> dimensions = calculateFullDimensions(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to calculate dimensions"));
        int fullWidth = dimensions.get(0);
        int fullHeight = dimensions.get(1);

        List<List<CellType>> grid = new ArrayList<>();
        initializeGridWithWalls(grid, fullWidth, fullHeight);

        return generateDFS(grid, fullWidth, fullHeight);
    }

    /**
     * Выполняет основную логику генерации DFS.
     *
     * @param grid сетка для генерации
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     * @return Optional со сгенерированным лабиринтом
     * @throws MazeGenerationException если генерация не удалась
     */
    private Optional<Maze> generateDFS(@NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        log.debug("Инициализация стека и visited матрицы");

        DFSData data = initializeDFSData(grid, fullWidth, fullHeight)
                .orElseThrow(() -> new MazeGenerationException("Failed to initialize DFS data"));

        processDFS(grid, data, fullWidth, fullHeight);

        log.info("Генерация DFS завершена");
        return Optional.of(new Maze(grid));
    }

    /**
     * Инициализирует данные для алгоритма DFS.
     *
     * @param grid сетка для генерации
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     * @return Optional с данными DFS
     * @throws MazeGenerationException если инициализация не удалась
     */
    private Optional<DFSData> initializeDFSData(@NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        try {
            Deque<Point> stack = new ArrayDeque<>();
            List<List<Boolean>> visited = new ArrayList<>();

            for (int i = 0; i < fullHeight; i++) {
                List<Boolean> row = new ArrayList<>();
                for (int j = 0; j < fullWidth; j++) {
                    row.add(false);
                }
                visited.add(row);
            }

            Point start = new Point(1, 1);
            grid.get(start.y()).set(start.x(), CellType.PATH);
            visited.get(start.y()).set(start.x(), true);
            stack.push(start);

            return Optional.of(new DFSData(stack, visited));
        } catch (Exception e) {
            log.error("Ошибка инициализации данных DFS", e);
            return Optional.empty();
        }
    }

    /**
     * Выполняет основной алгоритм DFS.
     *
     * @param grid сетка для модификации
     * @param data данные DFS
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     * @throws MazeGenerationException если процесс не удался
     */
    private void processDFS(@NotNull List<List<CellType>> grid, DFSData data, int fullWidth, int fullHeight) {
        log.debug("Начало алгоритма DFS");

        while (!data.stack.isEmpty()) {
            Point current = data.stack.pop();
            processCurrentPoint(current, grid, data, fullWidth, fullHeight);
        }
    }

    /**
     * Обрабатывает текущую точку в алгоритме DFS.
     *
     * @param current текущая точка
     * @param grid сетка для модификации
     * @param data данные DFS
     * @param fullWidth полная ширина
     * @param fullHeight полная высота
     * @throws MazeGenerationException если процесс не удался
     */
    private void processCurrentPoint(
            @NotNull Point current,
            @NotNull List<List<CellType>> grid,
            @NotNull DFSData data,
            int fullWidth,
            int fullHeight) {
        List<Point> unvisitedNeighbors = getUnvisitedNeighbors(current, data.visited, fullWidth, fullHeight)
                .orElseThrow(() -> new MazeGenerationException("Failed to get unvisited neighbors"));

        if (!unvisitedNeighbors.isEmpty()) {
            data.stack.push(current);
            Point next = selectRandomNeighbor(unvisitedNeighbors);
            connectPoints(grid, current, next);
            markPointAsVisited(grid, data.visited, next);
            data.stack.push(next);
        }
    }

    /**
     * Получает список непосещенных соседей.
     *
     * @param point исходная точка
     * @param visited матрица посещений
     * @param width ширина сетки
     * @param height высота сетки
     * @return Optional со списком непосещенных соседей
     * @throws MazeGenerationException если список не удалось получить
     */
    private Optional<List<Point>> getUnvisitedNeighbors(
            @NotNull Point point, @NotNull List<List<Boolean>> visited, int width, int height) {

        List<Point> neighbors = getNeighbors(point, width, height, 2)
                .orElseThrow(() -> new MazeGenerationException("Failed to get unvisited neighbors"));

        neighbors.removeIf(p -> visited.get(p.y()).get(p.x()));
        return Optional.of(neighbors);
    }

    /**
     * Выбирает случайного соседа из списка.
     *
     * @param neighbors список соседей
     * @return случайно выбранный сосед
     * @throws MazeGenerationException если сосед не выбран
     */
    private Point selectRandomNeighbor(@NotNull List<Point> neighbors) {
        return neighbors.get(random.nextInt(neighbors.size()));
    }

    /**
     * Соединяет две точки, убирая стену между ними.
     *
     * @param grid сетка для модификации
     * @param from исходная точка
     * @param to целевая точка
     * @throws MazeGenerationException если соединение не удалось
     */
    private void connectPoints(@NotNull List<List<CellType>> grid, @NotNull Point from, Point to) {
        Optional<Boolean> result = removeWallBetween(grid, from, to);
        if (result.isEmpty()) {
            log.warn("Не удалось соединить точки {} и {}", from, to);
        }
    }

    /**
     * Отмечает точку как посещенную и проходимую.
     *
     * @param grid сетка для модификации
     * @param visited матрица посещений
     * @param point точка для отметки
     * @throws MazeGenerationException если отметка не удалась
     */
    private void markPointAsVisited(
            @NotNull List<List<CellType>> grid, @NotNull List<List<Boolean>> visited, @NotNull Point point) {
        grid.get(point.y()).set(point.x(), CellType.PATH);
        visited.get(point.y()).set(point.x(), true);
    }

    /** Контейнер для данных алгоритма DFS. */
    private record DFSData(@NotNull Deque<Point> stack, @NotNull List<List<Boolean>> visited) {}
}
