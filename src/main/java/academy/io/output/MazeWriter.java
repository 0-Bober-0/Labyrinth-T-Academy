package academy.io.output;

import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.exception.MazeIOException;

/** Интерфейс для записи лабиринтов и решений в различные места назначения. */
public interface MazeWriter {

    /**
     * Записывает лабиринт в указанное место назначения.
     *
     * @param maze лабиринт для записи
     * @param destination путь или идентификатор назначения
     * @throws MazeIOException если произошла ошибка ввода-вывода
     */
    void writeMaze(Maze maze, String destination) throws MazeIOException;

    /**
     * Записывает решение лабиринта в указанное место назначения.
     *
     * @param maze лабиринт
     * @param path путь решения
     * @param destination путь или идентификатор назначения
     * @throws MazeIOException если произошла ошибка ввода-вывода
     */
    void writeSolution(Maze maze, MazePath path, String destination) throws MazeIOException;

    /**
     * Преобразует лабиринт в строковое представление.
     *
     * @param maze лабиринт
     * @return строковое представление лабиринта
     */
    String mazeToString(Maze maze);

    /**
     * Преобразует лабиринт с путем решения в строковое представление.
     *
     * @param maze лабиринт
     * @param path путь решения
     * @return строковое представление лабиринта с путем
     */
    String mazeToStringWithPath(Maze maze, MazePath path);
}
