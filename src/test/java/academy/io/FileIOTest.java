package academy.io;

import static org.junit.jupiter.api.Assertions.*;

import academy.io.input.MazeReader;
import academy.io.input.ReaderFile;
import academy.io.output.MazeWriter;
import academy.io.output.WriterFile;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileIOTest {

    private final MazeReader reader = new ReaderFile();
    private final MazeWriter writer = new WriterFile();

    @Test
    @DisplayName("Чтение и запись лабиринта в файл")
    void readAndWriteMazeToFile(@TempDir Path tempDir) {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));
        grid.add(List.of(CellType.WALL, CellType.PATH, CellType.WALL));
        grid.add(List.of(CellType.WALL, CellType.WALL, CellType.WALL));
        Maze originalMaze = new Maze(grid);

        Path tempFile = tempDir.resolve("test_maze.txt");
        writer.writeMaze(originalMaze, tempFile.toString());

        Maze readMaze = reader.readMaze(tempFile.toString());

        assertNotNull(readMaze);
        assertEquals(originalMaze.getWidth(), readMaze.getWidth());
        assertEquals(originalMaze.getHeight(), readMaze.getHeight());
    }

    @Test
    @DisplayName("Чтение несуществующего файла вызывает исключение")
    void readNonExistentFileThrowsException() {
        assertThrows(Exception.class, () -> {
            reader.readMaze("non_existent_file.txt");
        });
    }

    @Test
    @DisplayName("Чтение файла с разной длиной строк вызывает исключение")
    void readFileWithDifferentLineLengthsThrowsException(@TempDir Path tempDir) throws IOException {
        Path tempFile = tempDir.resolve("invalid_maze.txt");
        String invalidContent = "###\n##\n###";
        java.nio.file.Files.write(tempFile, invalidContent.getBytes());

        assertThrows(Exception.class, () -> {
            reader.readMaze(tempFile.toString());
        });
    }

    @Test
    @DisplayName("Чтение пустого файла вызывает исключение")
    void readEmptyFileThrowsException(@TempDir Path tempDir) throws IOException {
        Path tempFile = tempDir.resolve("empty_maze.txt");
        java.nio.file.Files.write(tempFile, "".getBytes());

        assertThrows(Exception.class, () -> {
            reader.readMaze(tempFile.toString());
        });
    }

    @Test
    @DisplayName("Чтение файла с комментариями и служебными строками")
    void readFileWithCommentsAndHeaders(@TempDir Path tempDir) throws IOException {
        Path tempFile = tempDir.resolve("commented_maze.txt");
        String content =
                "Лабиринт 3x3\n" + "===========\n" + "###\n" + "# #\n" + "###\n" + "Сгенерирован алгоритмом DFS";
        java.nio.file.Files.write(tempFile, content.getBytes());

        Maze maze = reader.readMaze(tempFile.toString());

        assertNotNull(maze);
        assertEquals(3, maze.getWidth());
        assertEquals(3, maze.getHeight());
    }

    @Test
    @DisplayName("Тестирование методов toString")
    void testToStringMethods() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.PATH));
        grid.add(List.of(CellType.PATH, CellType.WALL));
        Maze maze = new Maze(grid);

        String mazeString = writer.mazeToString(maze);
        assertNotNull(mazeString);
        assertTrue(mazeString.contains(CellType.WALL.getSymbol()));
        assertTrue(mazeString.contains(CellType.PATH.getSymbol()));
    }

    @Test
    @DisplayName("Запись в невалидный путь вызывает исключение")
    void writeToInvalidPathThrowsException() {
        List<List<CellType>> grid = new ArrayList<>();
        grid.add(List.of(CellType.WALL, CellType.PATH));
        Maze maze = new Maze(grid);

        assertThrows(Exception.class, () -> {
            writer.writeMaze(maze, "/invalid/path/maze.txt");
        });
    }
}
