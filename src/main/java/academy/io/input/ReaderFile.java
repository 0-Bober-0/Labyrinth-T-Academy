package academy.io.input;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.exception.MazeIOException;
import academy.maze.exception.MazeValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Реализация MazeReader для чтения лабиринтов из файлов. */
@Slf4j
public class ReaderFile implements MazeReader {

    /**
     * Читает лабиринт из файла по пути.
     *
     * @param filePath путь к файлу
     * @return лабиринт
     * @throws MazeIOException если произошла ошибка чтения файла
     */
    @Override
    public Maze readMaze(String filePath) {
        log.info("Чтение лабиринта из файла: {}", filePath);

        List<String> lines = readAllLines(filePath);
        log.debug("Файл прочитан. Строк: {}", lines.size());

        List<String> mazeLines = filterMazeLines(lines);
        log.debug("После фильтрации строк лабиринта: {}", mazeLines.size());

        validateUniformWidth(mazeLines);
        List<List<CellType>> grid = parseGrid(mazeLines);
        log.info("Лабиринт распознан успешно. Размеры: {}x{}", calculateWidth(mazeLines.getFirst()), mazeLines.size());

        return new Maze(grid);
    }

    /**
     * Читает все строки из файла.
     *
     * @param filePath путь к файлу
     * @return список строк
     * @throws MazeIOException если произошла ошибка чтения файла
     */
    private List<String> readAllLines(String filePath) {
        try {
            return Files.readAllLines(Path.of(filePath));
        } catch (IOException e) {
            throw new MazeIOException("Error file read: " + filePath, e);
        }
    }

    /**
     * Фильтрует строки лабиринта.
     *
     * @param lines список строк
     * @return список строк лабиринта
     * @throws MazeValidationException если лабиринт не содержит данных
     */
    private @NotNull List<String> filterMazeLines(@NotNull List<String> lines) {
        log.debug("Фильтрация строк лабиринта");

        List<String> mazeLines = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()
                    && !trimmed.startsWith("=")
                    && !trimmed.startsWith("-")
                    && !trimmed.startsWith("Лабиринт")
                    && !trimmed.startsWith("Сгенерирован")) {
                mazeLines.add(line);
            }
        }
        if (mazeLines.isEmpty()) {
            throw new MazeValidationException("The file does not contain the labyrinth data after filtering");
        }
        return mazeLines;
    }

    /**
     * Проверяет, что все строки имеют одинаковую ширину.
     *
     * @param mazeLines список строк лабиринта
     * @throws MazeValidationException если ширина строк различается
     */
    private void validateUniformWidth(@NotNull List<String> mazeLines) {
        int expectedWidth = calculateWidth(mazeLines.getFirst());
        for (int i = 1; i < mazeLines.size(); i++) {
            if (calculateWidth(mazeLines.get(i)) != expectedWidth) {
                throw new MazeValidationException("The lines in the file have different lengths.");
            }
        }
    }

    /**
     * Парсит список строк в сетку ячеек.
     *
     * @param mazeLines список строк лабиринта
     * @return сетка ячеек
     * @throws MazeValidationException если ширина строк различается
     */
    private List<List<CellType>> parseGrid(@NotNull List<String> mazeLines) {
        int height = mazeLines.size();
        int width = calculateWidth(mazeLines.getFirst());
        List<List<CellType>> grid = new ArrayList<>();

        for (int y = 0; y < height; y++) {
            List<CellType> row = new ArrayList<>();
            parseLineToRow(mazeLines.get(y), row, width);
            grid.add(row);
        }

        return grid;
    }

    /**
     * Парсит строку в строку ячеек.
     *
     * @param line строка
     * @param row строка ячеек
     * @param width ширина строки
     * @throws MazeValidationException если ширина строки не определена
     */
    private void parseLineToRow(@NotNull String line, @NotNull List<CellType> row, int width) {
        int x = 0;
        int index = 0;

        while (index < line.length() && x < width) {
            int codePoint = line.codePointAt(index);
            int charCount = Character.charCount(codePoint);

            String symbol = line.substring(index, index + charCount);
            row.add(CellType.fromString(symbol));

            x++;
            index += charCount;
        }

        for (int i = x; i < width; i++) {
            row.add(CellType.PATH);
        }
    }

    /**
     * Вычисляет ширину строки.
     *
     * @param line строка лабиринта
     * @return ширина строки
     * @throws MazeValidationException если ширина строки не определена
     */
    private int calculateWidth(@NotNull String line) {
        int width = 0;
        int index = 0;
        while (index < line.length()) {
            index += Character.charCount(line.codePointAt(index));
            width++;
        }
        return width;
    }
}
