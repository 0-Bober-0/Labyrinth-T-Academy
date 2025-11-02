package academy.maze.generation.algorithm;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.exception.MazeGenerationException;
import academy.maze.generation.AbstractMazeGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * Генератор лабиринтов с использованием алгоритма рекурсивного деления. Создает лабиринты с регулярной структурой и
 * длинными прямыми стенами.
 */
@Slf4j
public class MazeGeneratorRecursiveDivision extends AbstractMazeGenerator {

    /**
     * Конструктор генератора рекурсивного деления.
     *
     * @param random генератор случайных чисел
     */
    public MazeGeneratorRecursiveDivision(Random random) {
        super(random);
    }

    /**
     * Генерирует лабиринт указанного размера с использованием рекурсивного деления.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @return Optional со сгенерированным лабиринтом
     */
    @Override
    public Optional<Maze> generate(int width, int height) {
        Optional<Maze> commonResult = generateCommon(width, height, false, "RecursiveDivision");
        if (commonResult.isPresent()) {
            return commonResult;
        }

        List<Integer> dimensions = calculateFullDimensions(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to calculate dimensions"));
        int fullWidth = dimensions.get(0);
        int fullHeight = dimensions.get(1);

        List<List<CellType>> grid = new ArrayList<>();
        initializeGridWithPaths(grid, fullWidth, fullHeight);

        Optional<Boolean> wallsOpt = addExternalWalls(grid, fullWidth, fullHeight);
        if (wallsOpt.isEmpty()) {
            return Optional.empty();
        }

        Optional<Boolean> divisionOpt = performRecursiveDivision(grid, fullWidth, fullHeight);
        if (divisionOpt.isEmpty()) {
            return Optional.empty();
        }

        log.info("Генерация рекурсивным делением завершена");
        return Optional.of(new Maze(grid));
    }

    /**
     * Выполняет рекурсивное деление всей сетки.
     *
     * @param grid сетка для модификации
     * @param fullWidth полная ширина сетки
     * @param fullHeight полная высота сетки
     * @return Optional с true если операция успешна
     */
    private Optional<Boolean> performRecursiveDivision(
            @NotNull List<List<CellType>> grid, int fullWidth, int fullHeight) {
        log.debug("Начало рекурсивного деления");

        try {
            divide(grid, 1, 1, fullWidth - 2, fullHeight - 2);
            return Optional.of(true);
        } catch (Exception e) {
            log.error("Ошибка рекурсивного деления", e);
            return Optional.empty();
        }
    }

    /**
     * Рекурсивно делит область на подобласти.
     *
     * @param grid сетка для модификации
     * @param x координата X начала области
     * @param y координата Y начала области
     * @param width ширина области
     * @param height высота области
     */
    private void divide(@NotNull List<List<CellType>> grid, int x, int y, int width, int height) {
        log.trace("Рекурсивное деление: x={}, y={}, width={}, height={}", x, y, width, height);

        if (shouldStopDivision(width, height)) {
            return;
        }

        boolean horizontal = determineDivisionOrientation(width, height);

        if (horizontal) {
            performHorizontalDivision(grid, x, y, width, height);
        } else {
            performVerticalDivision(grid, x, y, width, height);
        }
    }

    /**
     * Определяет, следует ли остановить деление.
     *
     * @param width ширина области
     * @param height высота области
     * @return true если деление следует остановить, иначе false
     */
    private boolean shouldStopDivision(int width, int height) {
        return width < 2 || height < 2;
    }

    /**
     * Определяет ориентацию деления (горизонтальная или вертикальная).
     *
     * @param width ширина области
     * @param height высота области
     * @return true для горизонтального деления, false для вертикального
     */
    private boolean determineDivisionOrientation(int width, int height) {
        boolean horizontal = random.nextBoolean();

        if (width > height) {
            horizontal = false;
        } else if (height > width) {
            horizontal = true;
        }

        return horizontal;
    }

    /**
     * Выполняет горизонтальное деление области.
     *
     * @param grid сетка для модификации
     * @param x координата X начала области
     * @param y координата Y начала области
     * @param width ширина области
     * @param height высота области
     */
    private void performHorizontalDivision(@NotNull List<List<CellType>> grid, int x, int y, int width, int height) {
        int wallY = calculateWallPosition(y, height / 2);
        Optional<Boolean> wallOpt = addHorizontalWall(grid, x, wallY, width);
        if (wallOpt.isEmpty()) {
            log.warn("Не удалось добавить горизонтальную стену");
            return;
        }

        int passageX = calculatePassagePosition(x, width / 2);
        createPassage(grid, wallY, passageX);

        divide(grid, x, y, width, wallY - y);
        divide(grid, x, wallY + 1, width, y + height - wallY - 1);
    }

    /**
     * Выполняет вертикальное деление области.
     *
     * @param grid сетка для модификации
     * @param x координата X начала области
     * @param y координата Y начала области
     * @param width ширина области
     * @param height высота области
     */
    private void performVerticalDivision(@NotNull List<List<CellType>> grid, int x, int y, int width, int height) {
        int wallX = calculateWallPosition(x, width / 2);
        Optional<Boolean> wallOpt = addVerticalWall(grid, wallX, y, height);
        if (wallOpt.isEmpty()) {
            log.warn("Не удалось добавить вертикальную стену");
            return;
        }

        int passageY = calculatePassagePosition(y, height / 2);
        createPassage(grid, passageY, wallX);

        divide(grid, x, y, wallX - x, height);
        divide(grid, wallX + 1, y, x + width - wallX - 1, height);
    }

    /**
     * Вычисляет позицию стены.
     *
     * @param start начальная позиция
     * @param maxShift максимальный сдвиг
     * @return позиция стены
     */
    private int calculateWallPosition(int start, int maxShift) {
        return start + random.nextInt(maxShift) * 2;
    }

    /**
     * Вычисляет позицию прохода в стене.
     *
     * @param start начальная позиция
     * @param maxShift максимальный сдвиг
     * @return позиция прохода
     */
    private int calculatePassagePosition(int start, int maxShift) {
        return start + random.nextInt(maxShift) * 2;
    }

    /**
     * Создает проход в стене.
     *
     * @param grid сетка для модификации
     * @param y координата Y прохода
     * @param x координата X прохода
     */
    private void createPassage(@NotNull List<List<CellType>> grid, int y, int x) {
        grid.get(y).set(x, CellType.PATH);
    }
}
