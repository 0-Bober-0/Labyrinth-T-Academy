package academy.maze.exception;

/** Исключение для ошибок решения лабиринта. */
public class MazeSolvingException extends RuntimeException {

    public MazeSolvingException(String message) {
        super(message);
    }

    public MazeSolvingException(String message, Throwable cause) {
        super(message, cause);
    }
}
