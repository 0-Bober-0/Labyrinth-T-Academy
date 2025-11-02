package academy.maze.exception;

import static org.junit.jupiter.api.Assertions.*;

import academy.io.MazeIOFactory;
import academy.io.input.MazeReader;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import academy.maze.generation.GeneratorFactory;
import academy.maze.solving.SolverFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ErrorHandlingTest {

    private final MazeReader reader = MazeIOFactory.createFileReader();

    @Test
    @DisplayName("Обработка несуществующего файла при решении")
    void handleNonExistentFileInSolve() {
        academy.cli.SolveCommand command = new academy.cli.SolveCommand();
        picocli.CommandLine cmd = new picocli.CommandLine(command);

        String[] args = {
            "--algorithm", "bfs",
            "--file", "non_existent_file.txt",
            "--start", "0,0",
            "--end", "1,1"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertNotEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Обработка некорректных координат")
    void handleInvalidCoordinates() {
        academy.cli.SolveCommand command = new academy.cli.SolveCommand();
        picocli.CommandLine cmd = new picocli.CommandLine(command);

        String[] args = {
            "--algorithm", "bfs",
            "--file", "dummy.txt",
            "--start", "invalid,coordinates",
            "--end", "1,1"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertNotEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Обработка неподдерживаемого алгоритма")
    void handleUnsupportedAlgorithm() {
        assertThrows(MazeAlgorithmException.class, () -> {
            GeneratorFactory.createGenerator("unsupported");
        });

        assertThrows(MazeAlgorithmException.class, () -> {
            SolverFactory.createSolver("unsupported");
        });
    }

    @Test
    @DisplayName("Обработка поврежденного файла лабиринта")
    void handleCorruptedMazeFile(@TempDir Path tempDir) throws IOException {
        Path corruptedFile = tempDir.resolve("corrupted_maze.txt");
        String corruptedContent = "Invalid\nMaze\nContent\nWith\nSpecial\nCharacters\n©";
        java.nio.file.Files.write(corruptedFile, corruptedContent.getBytes());

        assertThrows(Exception.class, () -> {
            reader.readMaze(corruptedFile.toString());
        });
    }

    @Test
    @DisplayName("Обработка файла с разной длиной строк")
    void handleFileWithDifferentLineLengths(@TempDir Path tempDir) throws IOException {
        Path invalidFile = tempDir.resolve("invalid_maze.txt");
        String invalidContent = "###\n##\n###";
        java.nio.file.Files.write(invalidFile, invalidContent.getBytes());

        assertThrows(MazeValidationException.class, () -> {
            reader.readMaze(invalidFile.toString());
        });
    }

    @Test
    @DisplayName("Обработка пустого файла")
    void handleEmptyFile(@TempDir Path tempDir) throws IOException {
        Path emptyFile = tempDir.resolve("empty_maze.txt");
        java.nio.file.Files.write(emptyFile, "".getBytes());

        assertThrows(MazeValidationException.class, () -> {
            reader.readMaze(emptyFile.toString());
        });
    }

    @Test
    @DisplayName("Обработка точек на стенах")
    void handlePointsOnWalls() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.WALL));
        Maze maze = new Maze(grid);

        Point wallPoint = new Point(0, 0);

        assertFalse(maze.isPassable(wallPoint));
        assertEquals(Double.MAX_VALUE, maze.getCost(wallPoint));
    }

    @Test
    @DisplayName("Обработка точек вне границ лабиринта")
    void handlePointsOutsideMazeBounds() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH));
        Maze maze = new Maze(grid);

        Point outsidePoint = new Point(5, 5);

        assertFalse(maze.isPassable(outsidePoint));
        assertEquals(Double.MAX_VALUE, maze.getCost(outsidePoint));
    }

    @Test
    @DisplayName("Обработка некорректных размеров при генерации")
    void handleInvalidDimensionsInGenerate() {
        academy.cli.GenerateCommand command = new academy.cli.GenerateCommand();
        picocli.CommandLine cmd = new picocli.CommandLine(command);

        String[] args = {
            "-a", "dfs",
            "-w", "0",
            "-h", "5"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertNotEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Обработка слишком больших размеров при генерации")
    void handleTooLargeDimensionsInGenerate() {
        academy.cli.GenerateCommand command = new academy.cli.GenerateCommand();
        picocli.CommandLine cmd = new picocli.CommandLine(command);

        String[] args = {
            "-a", "dfs",
            "-w", "1001",
            "-h", "1001"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertNotEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Обработка одинаковых начальной и конечной точек")
    void handleSameStartAndEndPoints(@TempDir Path tempDir) throws IOException {
        Path mazeFile = tempDir.resolve("test_maze.txt");

        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH));
        Maze maze = new Maze(grid);

        academy.io.MazeIOFactory.createFileWriter().writeMaze(maze, mazeFile.toString());

        academy.cli.SolveCommand command = new academy.cli.SolveCommand();
        picocli.CommandLine cmd = new picocli.CommandLine(command);

        String[] args = {
            "--algorithm", "bfs",
            "--file", mazeFile.toString(),
            "--start", "0,0",
            "--end", "0,0"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertNotEquals(0, exitCode);
        });
    }
}
