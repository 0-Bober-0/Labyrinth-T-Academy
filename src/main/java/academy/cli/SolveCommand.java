package academy.cli;

import academy.io.MazeIOFactory;
import academy.io.input.MazeReader;
import academy.maze.dto.Maze;
import academy.maze.dto.MazePath;
import academy.maze.dto.Point;
import academy.maze.exception.MazeAlgorithmException;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.exception.MazeIOException;
import academy.maze.exception.MazeSolvingException;
import academy.maze.exception.MazeValidationException;
import academy.maze.service.MazeSolvingService;
import academy.maze.service.ServiceFactory;
import academy.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/** Класс команды для решения лабиринта */
@Slf4j
@Command(name = "solve", description = "Solve a maze with specified algorithm and points.")
public class SolveCommand implements Runnable {

    @Option(
            names = {"-a", "--algorithm"},
            description = "Solving algorithm: astar, dijkstra, bfs, bellman_ford",
            required = true)
    private String algorithm;

    @Option(
            names = {"-f", "--file"},
            description = "Path to maze file",
            required = true)
    private String file;

    @Option(
            names = {"-s", "--start"},
            description = "Start point in format x,y",
            required = true)
    private String start;

    @Option(
            names = {"-e", "--end"},
            description = "End point in format x,y",
            required = true)
    private String end;

    @Option(
            names = {"-o", "--output"},
            description = "Output file path")
    private String output;

    @Option(
            names = {"-u", "--unicode"},
            description = "Use Unicode emoji")
    private boolean useUnicodeSymbols;

    private final MazeSolvingService solvingService;

    /** Конструктор по умолчанию */
    public SolveCommand() {
        this.solvingService = ServiceFactory.createMazeSolvingService();
    }

    /** Запуск решения лабиринта */
    @Override
    public void run() {
        try {
            log.info("Запуск решения лабиринта. Алгоритм: {}, файл: {}, точки: {} -> {}", algorithm, file, start, end);

            Point startPoint = ValidationUtils.parsePoint(start);
            Point endPoint = ValidationUtils.parsePoint(end);
            log.debug("Точки распознаны: start={}, end={}", startPoint, endPoint);

            MazeReader reader = MazeIOFactory.createFileReader();
            Maze maze = reader.readMaze(file);
            log.info("Лабиринт загружен. Размер: {}x{}", maze.getWidth(), maze.getHeight());

            MazePath solutionPath = solvingService.solveMaze(maze, algorithm, startPoint, endPoint);
            solvingService.handleSolution(maze, solutionPath, output, useUnicodeSymbols);

        } catch (MazeAlgorithmException
                | MazeConfigurationException
                | MazeIOException
                | MazeSolvingException
                | MazeValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new MazeSolvingException("Unexpected error during maze solving", e);
        }
    }
}
