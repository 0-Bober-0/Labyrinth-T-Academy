package academy.maze.service;

import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeIOException;
import academy.maze.exception.MazeSolvingException;
import academy.maze.exception.MazeValidationException;

/** Интерфейс сервиса для решения лабиринтов. */
public interface MazeSolvingService {

    /** Решает лабиринт с указанными параметрами. */
    MazePath solveMaze(Maze maze, String algorithm, Point startPoint, Point endPoint)
            throws MazeSolvingException, MazeValidationException;

    /** Обрабатывает и выводит найденное решение. */
    void handleSolution(Maze maze, MazePath path, String outputPath, boolean useUnicodeSymbols) throws MazeIOException;
}
