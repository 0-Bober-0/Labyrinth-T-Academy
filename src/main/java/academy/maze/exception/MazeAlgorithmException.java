package academy.maze.exception;

/** Исключение для ошибок, связанных с алгоритмами (неподдерживаемые алгоритмы, ошибки выполнения). */
public class MazeAlgorithmException extends RuntimeException {

    public MazeAlgorithmException(String message) {
        super(message);
    }

    public MazeAlgorithmException(String message, Throwable cause) {
        super(message, cause);
    }
}
