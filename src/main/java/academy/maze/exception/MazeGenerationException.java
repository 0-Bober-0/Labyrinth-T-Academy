package academy.maze.exception;

/** Исключение для ошибок генерации лабиринта. */
public class MazeGenerationException extends RuntimeException {

    public MazeGenerationException(String message) {
        super(message);
    }

    public MazeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
