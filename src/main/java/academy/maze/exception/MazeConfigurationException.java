package academy.maze.exception;

/** Исключение для ошибок конфигурации приложения. */
public class MazeConfigurationException extends RuntimeException {

    public MazeConfigurationException(String message) {
        super(message);
    }
}
