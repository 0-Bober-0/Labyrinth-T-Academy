package academy.cli;

import static org.junit.jupiter.api.Assertions.*;

import academy.io.MazeIOFactory;
import academy.io.output.MazeWriter;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class CommandLineTest {

    @Test
    @DisplayName("Выполнение команды генерации с валидными параметрами")
    void executeGenerateCommandWithValidParameters() {
        GenerateCommand command = new GenerateCommand();
        CommandLine cmd = new CommandLine(command);

        String[] args = {"-a", "dfs", "-w", "5", "-h", "5"};

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Выполнение команды генерации с выводом в файл")
    void executeGenerateCommandWithOutputFile(@TempDir Path tempDir) {
        GenerateCommand command = new GenerateCommand();
        CommandLine cmd = new CommandLine(command);

        Path outputFile = tempDir.resolve("output_maze.txt");
        String[] args = {"-a", "dfs", "-w", "5", "-h", "5", "-o", outputFile.toString()};

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertEquals(0, exitCode);
            assertTrue(java.nio.file.Files.exists(outputFile));
        });
    }

    @Test
    @DisplayName("Выполнение команды генерации с текстовыми символами")
    void executeGenerateCommandWithTextSymbols() {
        GenerateCommand command = new GenerateCommand();
        CommandLine cmd = new CommandLine(command);

        String[] args = {"-a", "dfs", "-w", "5", "-h", "5", "--unicode"};

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Выполнение команды генерации с невалидными параметрами")
    void executeGenerateCommandWithInvalidParameters() {
        GenerateCommand command = new GenerateCommand();
        CommandLine cmd = new CommandLine(command);

        String[] args = {"-a", "unknown", "-w", "5", "-h", "5"};

        int exitCode = cmd.execute(args);
        assertNotEquals(0, exitCode);
    }

    @Test
    @DisplayName("Выполнение команды решения с валидными параметрами")
    void executeSolveCommandWithValidParameters(@TempDir Path tempDir) {
        final MazeWriter reader = MazeIOFactory.createFileWriter();
        Path mazeFile = tempDir.resolve("solve_test.txt");
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.PATH, CellType.PATH));

        Maze maze = new Maze(grid);
        reader.writeMaze(maze, mazeFile.toString());

        SolveCommand command = new SolveCommand();
        CommandLine cmd = new CommandLine(command);

        String[] args = {
            "--algorithm", "bfs",
            "--file", mazeFile.toString(),
            "--start", "0,0",
            "--end", "2,2"
        };

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertEquals(0, exitCode);
        });
    }

    @Test
    @DisplayName("Вывод помощи для основного приложения")
    void printApplicationHelp() {
        academy.Application app = new academy.Application();
        CommandLine cmd = new CommandLine(app);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        cmd.setOut(new PrintWriter(out));

        String[] args = {"--help"};

        assertDoesNotThrow(() -> {
            int exitCode = cmd.execute(args);
            assertEquals(0, exitCode);
        });

        String helpOutput = out.toString();
        assertTrue(helpOutput.contains("Usage:"));
        assertTrue(helpOutput.contains("generate"));
        assertTrue(helpOutput.contains("solve"));
    }
}
