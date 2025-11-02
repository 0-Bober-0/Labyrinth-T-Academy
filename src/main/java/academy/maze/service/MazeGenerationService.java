package academy.maze.service;

import academy.maze.dto.Maze;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.exception.MazeGenerationException;
import academy.maze.exception.MazeIOException;

/** Сервис генерации лабиринтов. */
public interface MazeGenerationService {

    /** Генерирует лабиринт с указанными параметрами. */
    Maze generateMaze(String algorithm, int width, int height, boolean useTerrain)
            throws MazeConfigurationException, MazeGenerationException;

    /** Выводит лабиринт в консоль или файл. */
    void outputMaze(Maze maze, String outputPath, boolean useUnicodeSymbols) throws MazeIOException;
}
