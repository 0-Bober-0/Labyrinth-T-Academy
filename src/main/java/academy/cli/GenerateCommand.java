package academy.cli;

import academy.maze.dto.Maze;
import academy.maze.exception.MazeAlgorithmException;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.exception.MazeGenerationException;
import academy.maze.exception.MazeIOException;
import academy.maze.service.MazeGenerationService;
import academy.maze.service.ServiceFactory;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/** Класс для генерации лабиринта. */
@Slf4j
@Command(name = "generate", description = "Generate a maze with specified algorithm and dimensions.")
public class GenerateCommand implements Runnable {

    @Option(
            names = {"-a", "--algorithm"},
            description = "Generation algorithm: dfs, prim, kruskal, recursive",
            required = true)
    private String algorithm;

    @Option(
            names = {"-w", "--width"},
            description = "Maze width",
            required = true)
    private int width;

    @Option(
            names = {"-h", "--height"},
            description = "Maze height",
            required = true)
    private int height;

    @Option(
            names = {"-o", "--output"},
            description = "Output file path")
    private String output;

    @Option(
            names = {"-u", "--unicode"},
            description = "Use Unicode emoji")
    private boolean useUnicodeSymbols;

    @Option(
            names = {"-t", "--terrain"},
            description = "Generate maze with different terrain types")
    private boolean useTerrain;

    private final MazeGenerationService generationService;

    /** Конструктор по умолчанию. */
    public GenerateCommand() {
        this.generationService = ServiceFactory.createMazeGenerationService();
    }

    /** Запуск генерации лабиринта. */
    @Override
    public void run() {
        try {
            log.info("Запуск генерации лабиринта. Алгоритм: {}, размер: {}x{}", algorithm, width, height);

            Maze maze = generationService.generateMaze(algorithm, width, height, useTerrain);
            generationService.outputMaze(maze, output, useUnicodeSymbols);

        } catch (MazeAlgorithmException | MazeConfigurationException | MazeGenerationException | MazeIOException e) {
            throw e;
        } catch (Exception e) {
            throw new MazeGenerationException("Unexpected error during maze generation", e);
        }
    }
}
