package academy.maze.exception;

/** Исключение для ошибок валидации данных (точки, размеры, параметры). */
public class MazeValidationException extends RuntimeException {

    public MazeValidationException(String message) {
        super(message);
    }

    public MazeValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
