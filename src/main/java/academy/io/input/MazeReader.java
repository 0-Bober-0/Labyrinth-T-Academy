package academy.io.input;

import academy.maze.dto.Maze;
import academy.maze.exception.MazeIOException;
import academy.maze.exception.MazeValidationException;

/** Интерфейс для чтения лабиринтов из различных источников. */
public interface MazeReader {

    /**
     * Читает лабиринт из указанного источника.
     *
     * @param source путь или идентификатор источника
     * @return объект лабиринта
     * @throws MazeIOException если произошла ошибка ввода-вывода
     * @throws MazeValidationException если данные некорректны
     */
    Maze readMaze(String source) throws MazeIOException, MazeValidationException;
}
