package academy.maze.exception;

/** Исключение для ошибок ввода-вывода (чтение/запись файлов). */
public class MazeIOException extends RuntimeException {

    public MazeIOException(String message, Throwable cause) {
        super(message, cause);
    }
}
